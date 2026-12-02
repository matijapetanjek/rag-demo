import { useCallback, useEffect, useRef, useState } from "react"
import { ChatSettingsPanel, DEFAULT_SIMILARITY_THRESHOLD } from "@/components/chat/ChatSettingsPanel"
import { ChatWindow } from "@/components/chat/ChatWindow"
import { ConversationList } from "@/components/chat/ConversationList"
import {
  createConversation,
  deleteConversation,
  getConversationMessages,
  listConversations,
  resumeConversation,
  streamChatMessage,
  type Conversation,
  type ConversationMessage,
} from "@/lib/chat-api"

function errorMessage(error: unknown, fallback: string) {
  return error instanceof Error ? error.message : fallback
}

export function AskAiPage() {
  const [conversations, setConversations] = useState<Conversation[]>([])
  const [listLoading, setListLoading] = useState(true)
  // null means a new, not-yet-persisted conversation: it is only created when the first message is sent.
  const [activeId, setActiveId] = useState<string | null>(null)
  const [messages, setMessages] = useState<ConversationMessage[]>([])
  const [messagesLoading, setMessagesLoading] = useState(false)
  const [sending, setSending] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [settingsOpen, setSettingsOpen] = useState(true)
  const [similarityThreshold, setSimilarityThreshold] = useState(DEFAULT_SIMILARITY_THRESHOLD)

  // Async responses compare against this to drop results for a conversation the user has since left.
  const activeIdRef = useRef<string | null>(null)
  const selectConversation = (id: string | null) => {
    activeIdRef.current = id
    setActiveId(id)
  }

  const refreshConversations = useCallback(async () => {
    try {
      setConversations(await listConversations())
    } catch (e) {
      setError(errorMessage(e, "Failed to load conversations"))
    } finally {
      setListLoading(false)
    }
  }, [])

  useEffect(() => {
    refreshConversations()
  }, [refreshConversations])

  const reloadMessages = async (conversationId: string) => {
    const conversationMessages = await getConversationMessages(conversationId)
    if (activeIdRef.current === conversationId) setMessages(conversationMessages)
  }

  const handleNew = () => {
    selectConversation(null)
    setMessages([])
    setSending(false)
    setError(null)
  }

  const handleSelect = async (id: string) => {
    if (id === activeIdRef.current) return
    selectConversation(id)
    setMessages([])
    setSending(false)
    setError(null)
    setMessagesLoading(true)
    try {
      const detail = await resumeConversation(id)
      if (activeIdRef.current === id) setMessages(detail.messages)
    } catch (e) {
      if (activeIdRef.current === id) setError(errorMessage(e, "Failed to load conversation"))
    } finally {
      if (activeIdRef.current === id) setMessagesLoading(false)
    }
  }

  const handleDelete = async (id: string) => {
    try {
      await deleteConversation(id)
      if (activeIdRef.current === id) handleNew()
      setConversations((current) => current.filter((conversation) => conversation.id !== id))
    } catch (e) {
      setError(errorMessage(e, "Failed to delete conversation"))
    }
  }

  const handleSend = async (query: string) => {
    const startedIn = activeIdRef.current
    setError(null)
    setSending(true)
    setMessages((current) => [...current, { role: "USER", content: query, createdAt: new Date().toISOString() }])

    let conversationId = startedIn
    try {
      if (conversationId === null) {
        conversationId = (await createConversation()).id
        // The user may have switched away while the conversation was being created.
        if (activeIdRef.current !== startedIn) return
        selectConversation(conversationId)
      }

      const streamingIn = conversationId
      let answerStarted = false
      // Once the user leaves, stop rendering tokens for good: on return the history is reloaded from the server.
      let detached = false
      await streamChatMessage(streamingIn, query, similarityThreshold, (text) => {
        if (detached || activeIdRef.current !== streamingIn) {
          detached = true
          return
        }
        // Captured outside the updater so the updater stays pure (StrictMode runs it twice).
        const appendToAnswer = answerStarted
        answerStarted = true
        setMessages((current) => {
          if (!appendToAnswer) {
            return [...current, { role: "ASSISTANT", content: text, createdAt: new Date().toISOString() }]
          }
          const answer = current[current.length - 1]
          return [...current.slice(0, -1), { ...answer, content: answer.content + text }]
        })
      })
      if (!detached) await reloadMessages(streamingIn)
    } catch (e) {
      if (activeIdRef.current === conversationId) setError(errorMessage(e, "Failed to send message"))
    } finally {
      if (activeIdRef.current === conversationId) setSending(false)
      // The first exchange titles the conversation and every exchange bumps its lastActivityAt.
      refreshConversations()
    }
  }

  return (
    <div className="flex h-[calc(100dvh-4rem)]">
      <ConversationList
        conversations={conversations}
        activeId={activeId}
        loading={listLoading}
        onSelect={handleSelect}
        onNew={handleNew}
        onDelete={handleDelete}
      />
      <ChatWindow
        key={activeId ?? "new"}
        messages={messages}
        conversationId={activeId}
        loading={messagesLoading}
        sending={sending}
        error={error}
        onSend={handleSend}
      />
      <ChatSettingsPanel
        open={settingsOpen}
        onOpenChange={setSettingsOpen}
        similarityThreshold={similarityThreshold}
        onSimilarityThresholdChange={setSimilarityThreshold}
      />
    </div>
  )
}
