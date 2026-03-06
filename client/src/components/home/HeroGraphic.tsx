import { BrainIcon, SparklesIcon } from "lucide-react"

export function HeroGraphic() {
  return (
    <div
      aria-hidden="true"
      className="relative flex h-[420px] w-full items-center justify-center select-none"
    >
      {/* Outer rotating dashed ring */}
      <div
        className="absolute h-[380px] w-[380px] rounded-full border-2 border-dashed border-[#0052FF]/20"
        style={{ animation: "spin 30s linear infinite" }}
      />

      {/* Middle rotating ring (reverse) */}
      <div
        className="absolute h-[300px] w-[300px] rounded-full border border-[#4D7CFF]/15"
        style={{ animation: "spin 20s linear infinite reverse" }}
      />

      {/* Center gradient circle */}
      <div
        className="absolute flex h-[140px] w-[140px] items-center justify-center rounded-full shadow-xl"
        style={{
          background: "linear-gradient(135deg, #0052FF, #4D7CFF)",
          boxShadow: "0 8px 32px rgba(0, 82, 255, 0.4)",
        }}
      >
        <BrainIcon className="size-14 text-white" strokeWidth={1.5} />
      </div>

      {/* Floating stat card 1 — top right */}
      <div
        className="absolute right-4 top-10 flex items-center gap-2.5 rounded-xl border border-border bg-white px-4 py-3 shadow-lg"
        style={{ animation: "float 4s ease-in-out infinite" }}
      >
        <span
          className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-white"
          style={{ background: "linear-gradient(135deg, #0052FF, #4D7CFF)" }}
        >
          <SparklesIcon className="size-4" />
        </span>
        <div className="flex flex-col">
          <span className="font-sans text-xs font-semibold text-foreground">AI Ready</span>
          <span className="font-mono text-[10px] text-muted-foreground">Embeddings stored</span>
        </div>
      </div>

      {/* Floating stat card 2 — bottom left */}
      <div
        className="absolute bottom-10 left-4 flex items-center gap-2.5 rounded-xl border border-border bg-white px-4 py-3 shadow-lg"
        style={{ animation: "float 4s ease-in-out 2s infinite" }}
      >
        <div className="flex flex-col">
          <span className="font-sans text-xs font-semibold text-foreground">Knowledge Base</span>
          <span className="font-mono text-[10px] text-[#0052FF]">● Active &amp; indexing</span>
        </div>
      </div>

      {/* Dot grid decoration (3×3) */}
      <div className="absolute bottom-6 right-10 grid grid-cols-3 gap-2 opacity-40">
        {Array.from({ length: 9 }).map((_, i) => (
          <div key={i} className="h-1.5 w-1.5 rounded-full bg-[#0052FF]/50" />
        ))}
      </div>

      {/* Ambient glow */}
      <div
        className="absolute h-[200px] w-[200px] rounded-full blur-[80px]"
        style={{ background: "radial-gradient(circle, rgba(0,82,255,0.12), transparent)" }}
      />
    </div>
  )
}
