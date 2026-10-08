export type MessageRole = "USER" | "ASSISTANT"

export interface Conversation {
  id: string
  title: string | null
  createdAt: string
  lastActivityAt: string
}

export interface ConversationMessage {
  role: MessageRole
  content: string
  createdAt: string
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

export async function deleteConversation(id: string): Promise<void> {
  const url = `/api/conversations/${id}`
  const response = await fetch(url, { method: "DELETE" })
  if (!response.ok) {
    throw new Error(`Request to ${url} failed (${response.status})`)
  }
}

export async function sendChatMessage(conversationId: string, query: string): Promise<string> {
  const reply = await request<{ answer: string }>(`/api/ai-chat/${conversationId}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ query }),
  })
  return reply.answer
}
