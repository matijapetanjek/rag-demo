import { SlidersHorizontal, X } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Label } from "@/components/ui/label"
import { Slider } from "@/components/ui/slider"

export const DEFAULT_SIMILARITY_THRESHOLD = 0.7

interface ChatSettingsPanelProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  similarityThreshold: number
  onSimilarityThresholdChange: (similarityThreshold: number) => void
}

export function ChatSettingsPanel({
  open,
  onOpenChange,
  similarityThreshold,
  onSimilarityThresholdChange,
}: ChatSettingsPanelProps) {
  if (!open) {
    return (
      <div className="border-l border-border p-2">
        <Button variant="ghost" size="icon-sm" onClick={() => onOpenChange(true)} aria-label="Open settings">
          <SlidersHorizontal />
        </Button>
      </div>
    )
  }

  return (
    <aside className="flex w-72 shrink-0 flex-col border-l border-border bg-muted/30" aria-label="Chat settings">
      <div className="flex items-center justify-between p-3">
        <h2 className="text-sm font-semibold text-foreground">Settings</h2>
        <Button variant="ghost" size="icon-sm" onClick={() => onOpenChange(false)} aria-label="Close settings">
          <X />
        </Button>
      </div>

      <div className="flex flex-col gap-3 px-3 pb-3">
        <div className="flex items-center justify-between">
          <Label htmlFor="similarity-threshold">Similarity threshold</Label>
          <span className="text-sm tabular-nums text-muted-foreground">{similarityThreshold.toFixed(2)}</span>
        </div>
        <Slider
          id="similarity-threshold"
          min={0}
          max={1}
          step={0.05}
          value={[similarityThreshold]}
          onValueChange={([value]) => onSimilarityThresholdChange(value)}
        />
      </div>
    </aside>
  )
}
