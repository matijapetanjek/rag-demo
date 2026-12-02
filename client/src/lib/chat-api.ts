export type MessageRole = "USER" | "ASSISTANT"

export interface Conversation {
  id: string
  title: string | null
  createdAt: string
  lastActivityAt: string
}

export interface ConversationMessage {
  id?: number
  role: MessageRole
  content: string
  createdAt: string
}

export type Grounding = "PRETRAINED" | "WEAK" | "STRONG"

export interface RAGHit {
  id: string
  fileName: string | null
  pageNumber: number | null
  score: number | null
}

export interface RAGTurn {
  conversationMessageId: number | null
  grounding: Grounding
  similarityThreshold: number
  ragHits: RAGHit[]
}

interface ConversationPage {
  content: Conversation[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

interface ConversationDetail {
  conversation: Conversation
  messages: ConversationMessage[]
}

async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, init)
  if (!response.ok) {
    throw new Error(`Request to ${url} failed (${response.status})`)
  }
  return response.json()
}

export async function listConversations(): Promise<Conversation[]> {
  const page = await request<ConversationPage>("/api/conversations?size=50")
  return page.content
}

export function createConversation(): Promise<Conversation> {
  return request<Conversation>("/api/conversations", { method: "POST" })
}

/**
 * Uses resume rather than GET /messages: resume also loads the conversation into the LLM's chat memory.
 */
export function resumeConversation(id: string): Promise<ConversationDetail> {
  return request<ConversationDetail>(`/api/conversations/${id}/resume`, { method: "POST" })
}

export function getConversationMessages(id: string): Promise<ConversationMessage[]> {
  return request<ConversationMessage[]>(`/api/conversations/${id}/messages`)
}

export function getRAGTurns(conversationId: string): Promise<RAGTurn[]> {
  return request<RAGTurn[]>(`/api/rag-analytics/conversations/${conversationId}/turns`)
}

export async function deleteConversation(id: string): Promise<void> {
  const url = `/api/conversations/${id}`
  const response = await fetch(url, { method: "DELETE" })
  if (!response.ok) {
    throw new Error(`Request to ${url} failed (${response.status})`)
  }
}

interface ServerSentEvent {
  event: string
  data: string
}

function parseServerSentEvent(block: string): ServerSentEvent {
  let event = "message"
  const data: string[] = []
  for (const line of block.split("\n")) {
    const separator = line.indexOf(":")
    const field = separator === -1 ? line : line.slice(0, separator)
    const value = separator === -1 ? "" : line.slice(separator + 1).replace(/^ /, "")
    if (field === "event") event = value
    else if (field === "data") data.push(value)
  }
  return { event, data: data.join("\n") }
}

/**
 * Streams the answer, calling onToken for each chunk as it arrives. Resolves once the server sends "done".
 * Uses fetch rather than EventSource, which only supports GET.
 */
export async function streamChatMessage(
  conversationId: string,
  query: string,
  similarityThreshold: number,
  onToken: (text: string) => void
): Promise<void> {
  const url = `/api/ai-chat/${conversationId}`
  const response = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json", Accept: "text/event-stream" },
    body: JSON.stringify({ query, similarityThreshold }),
  })
  if (!response.ok || !response.body) {
    throw new Error(`Request to ${url} failed (${response.status})`)
  }

  const reader = response.body.pipeThrough(new TextDecoderStream()).getReader()
  let buffer = ""
  try {
    for (;;) {
      const { value, done } = await reader.read()
      if (done) break
      buffer += value.replace(/\r\n?/g, "\n")

      // Events are separated by a blank line; a trailing partial event stays in the buffer.
      let boundary
      while ((boundary = buffer.indexOf("\n\n")) !== -1) {
        const { event, data } = parseServerSentEvent(buffer.slice(0, boundary))
        buffer = buffer.slice(boundary + 2)
        if (event === "token") onToken(JSON.parse(data).text)
        else if (event === "error") throw new Error(JSON.parse(data).message)
        else if (event === "done") return
      }
    }
  } finally {
    reader.cancel().catch(() => {})
  }
  // Without "done" the connection dropped mid-answer, so the answer is incomplete and was not saved.
  throw new Error("The answer was interrupted")
}
