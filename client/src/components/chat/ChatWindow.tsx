import { useEffect, useRef, useState, type KeyboardEvent } from "react"
import { BrainIcon } from "lucide-react"
import { Spinner } from "@/components/ui/spinner"
import { Textarea } from "@/components/ui/textarea"
import { MessageAnalytics } from "@/components/chat/MessageAnalytics"
import { cn } from "@/lib/utils"
import type { ConversationMessage } from "@/lib/chat-api"

interface ChatWindowProps {
  messages: ConversationMessage[]
  conversationId: string | null
  loading: boolean
  sending: boolean
  error: string | null
  onSend: (query: string) => void
}

export function ChatWindow({ messages, conversationId, loading, sending, error, onSend }: ChatWindowProps) {
  const [draft, setDraft] = useState("")
  const bottomRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" })
  }, [messages, sending])

  // Enter sends, Shift+Enter inserts a newline. isComposing skips Enter that confirms an IME composition.
  const handleKeyDown = (event: KeyboardEvent<HTMLTextAreaElement>) => {
    if (event.key !== "Enter" || event.shiftKey || event.nativeEvent.isComposing) return
    event.preventDefault()
    const query = draft.trim()
    if (!query || sending) return
    setDraft("")
    onSend(query)
  }

  return (
    <section className="flex min-w-0 flex-1 flex-col">
      <div className="flex-1 overflow-y-auto">
        <div className="mx-auto flex max-w-3xl flex-col gap-4 px-4 py-6">
          {loading ? (
            <div className="flex justify-center py-10">
              <Spinner className="size-6 text-muted-foreground" />
            </div>
          ) : messages.length === 0 ? (
            <div className="flex flex-col items-center gap-3 py-20 text-center">
              <span
                className="flex h-10 w-10 items-center justify-center rounded-xl"
                style={{ background: "linear-gradient(135deg, #0052FF, #4D7CFF)" }}
              >
                <BrainIcon className="size-5 text-white" />
              </span>
              <h2 className="text-lg font-semibold text-foreground">Ask your knowledge base</h2>
              <p className="text-sm text-muted-foreground">Type a question below and press Enter.</p>
            </div>
          ) : (
            messages.map((message, index) => (
              <div
                key={index}
                className={cn("flex max-w-[85%] flex-col gap-1", message.role === "USER" ? "self-end" : "self-start")}
              >
                <div
                  className={cn(
                    "whitespace-pre-wrap rounded-2xl px-4 py-2.5 text-sm",
                    message.role === "USER" ? "bg-primary text-primary-foreground" : "bg-muted text-foreground"
                  )}
                >
                  {message.content}
                </div>
                {message.role === "ASSISTANT" && message.id !== undefined && conversationId !== null && (
                  <MessageAnalytics conversationId={conversationId} conversationMessageId={message.id} />
                )}
              </div>
            ))
          )}

          {/* Once the first token arrives the streaming answer bubble replaces the indicator. */}
          {sending && messages[messages.length - 1]?.role === "USER" && (
            <div className="flex items-center gap-2 self-start rounded-2xl bg-muted px-4 py-2.5 text-sm text-muted-foreground">
              <Spinner className="size-4" />
              Thinking…
            </div>
          )}

          {error && <p className="self-center text-sm text-destructive">{error}</p>}

          <div ref={bottomRef} />
        </div>
      </div>

      <div className="border-t border-border bg-background">
        <div className="mx-auto max-w-3xl px-4 py-3">
          <Textarea
            value={draft}
            onChange={(event) => setDraft(event.target.value)}
            onKeyDown={handleKeyDown}
            placeholder="Ask a question… (Enter to send, Shift+Enter for a new line)"
            className="max-h-40 min-h-12 resize-none"
            disabled={loading}
            autoFocus
          />
        </div>
      </div>
    </section>
  )
}
