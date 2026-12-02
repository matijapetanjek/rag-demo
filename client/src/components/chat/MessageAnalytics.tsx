import { useState } from "react"
import { ChevronRight, RotateCw } from "lucide-react"
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "@/components/ui/collapsible"
import { Spinner } from "@/components/ui/spinner"
import { getRAGTurns, type RAGTurn } from "@/lib/chat-api"

interface MessageAnalyticsProps {
  conversationId: string
  conversationMessageId: number
}

const formatScore = (score: number | null) => (score === null ? "–" : score.toFixed(3))

export function MessageAnalytics({ conversationId, conversationMessageId }: MessageAnalyticsProps) {
  const [ragTurn, setRagTurn] = useState<RAGTurn | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const loadRAGTurn = async () => {
    setLoading(true)
    setError(null)
    try {
      const ragTurns = await getRAGTurns(conversationId)
      setRagTurn(ragTurns.find((candidate) => candidate.conversationMessageId === conversationMessageId) ?? null)
    } catch {
      setError("Failed to load analytics.")
    } finally {
      setLoading(false)
    }
  }

  const handleOpenChange = (open: boolean) => {
    if (open && ragTurn === null) loadRAGTurn()
  }

  return (
    <Collapsible onOpenChange={handleOpenChange} className="px-2 text-xs text-muted-foreground">
      <CollapsibleTrigger className="group flex items-center gap-1 rounded hover:text-foreground focus-visible:outline-2 focus-visible:outline-ring">
        <ChevronRight className="size-3.5 transition-transform group-data-[state=open]:rotate-90" aria-hidden />
        Analytics
      </CollapsibleTrigger>
      <CollapsibleContent className="mt-1 border-l border-border pl-4">
        {loading ? (
          <Spinner className="size-3.5" />
        ) : ragTurn ? (
          <RAGSection ragTurn={ragTurn} />
        ) : (
          <div className="flex items-center gap-1">
            {error ?? "Still calculating…"}
            <button
              type="button"
              onClick={loadRAGTurn}
              aria-label="Reload analytics"
              title="Reload analytics"
              className="rounded p-0.5 hover:text-foreground focus-visible:outline-2 focus-visible:outline-ring"
            >
              <RotateCw className="size-3.5" aria-hidden />
            </button>
          </div>
        )}
      </CollapsibleContent>
    </Collapsible>
  )
}

function RAGSection({ ragTurn }: { ragTurn: RAGTurn }) {
  const hitCount = ragTurn.ragHits.length

  return (
    <section className="flex flex-col gap-1">
      <h3 className="font-medium text-foreground">RAG</h3>
      <p>
        {hitCount} {hitCount === 1 ? "hit" : "hits"} · {ragTurn.grounding.toLowerCase()} grounding · threshold{" "}
        {ragTurn.similarityThreshold.toFixed(2)}
      </p>
      {hitCount === 0 ? (
        <p>No documents matched; the answer came from the model's own knowledge.</p>
      ) : (
        <ul className="flex flex-col gap-0.5">
          {ragTurn.ragHits.map((ragHit) => (
            <li key={ragHit.id} className="flex justify-between gap-4">
              <span className="truncate">
                {ragHit.fileName ?? "Unknown file"}
                {ragHit.pageNumber !== null && `, p. ${ragHit.pageNumber}`}
              </span>
              <span className="tabular-nums">{formatScore(ragHit.score)}</span>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
