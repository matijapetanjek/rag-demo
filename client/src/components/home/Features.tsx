import { CpuIcon, MessageSquareIcon, UploadIcon } from "lucide-react"
import { Card, CardContent } from "@/components/ui/card"
import { type LucideIcon } from "lucide-react"

interface FeatureCardProps {
  icon: LucideIcon
  title: string
  description: string
}

function FeatureCard({ icon: Icon, title, description }: FeatureCardProps) {
  return (
    <Card className="group border-white/10 bg-white/5 transition-all duration-300 hover:bg-white/[0.08] hover:shadow-xl">
      <CardContent className="flex flex-col gap-4 p-6">
        <span
          className="flex h-12 w-12 items-center justify-center rounded-xl transition-transform duration-200 group-hover:scale-110"
          style={{ background: "linear-gradient(135deg, #0052FF, #4D7CFF)" }}
        >
          <Icon className="size-6 text-white" strokeWidth={1.75} />
        </span>
        <div className="flex flex-col gap-1.5">
          <h3 className="font-sans text-base font-semibold text-white">{title}</h3>
          <p className="font-sans text-sm leading-relaxed text-white/60">{description}</p>
        </div>
      </CardContent>
    </Card>
  )
}

const FEATURES = [
  {
    icon: UploadIcon,
    title: "Upload Knowledge",
    description:
      "Drop in PDFs, docs, or paste text. We chunk and prepare your content automatically.",
  },
  {
    icon: CpuIcon,
    title: "AI Embeds & Indexes",
    description:
      "Your content is transformed into vector embeddings and stored in a private pgvector database.",
  },
  {
    icon: MessageSquareIcon,
    title: "Ask Anything",
    description:
      "Ask questions in natural language. The AI retrieves the most relevant chunks and crafts a precise answer.",
  },
]

export function Features() {
  return (
    <section
      className="relative py-28"
      style={{ backgroundColor: "var(--brand-dark)" }}
    >
      {/* Dot pattern texture overlay */}
      <div
        className="pointer-events-none absolute inset-0 opacity-[0.03]"
        style={{
          backgroundImage: "radial-gradient(circle, white 1px, transparent 1px)",
          backgroundSize: "32px 32px",
        }}
      />

      {/* Ambient glow */}
      <div
        className="pointer-events-none absolute right-0 top-0 h-[400px] w-[400px] rounded-full blur-[150px]"
        style={{ background: "radial-gradient(circle, rgba(0,82,255,0.06), transparent)" }}
      />

      <div className="relative mx-auto max-w-6xl px-4 sm:px-6">
        {/* Section header */}
        <div className="mb-14 flex flex-col items-center gap-4 text-center">
          <div className="inline-flex items-center gap-2.5 rounded-full border border-[#0052FF]/30 bg-[#0052FF]/10 px-4 py-2">
            <span className="h-2 w-2 rounded-full bg-[#0052FF]" />
            <span className="font-mono text-[11px] uppercase tracking-[0.15em] text-[#4D7CFF]">
                      Features
            </span>
          </div>

          <h2 className="font-display text-3xl leading-tight text-white sm:text-[2.5rem]">
            From documents to{" "}
            <span
              className="bg-clip-text text-transparent"
              style={{ backgroundImage: "linear-gradient(to right, #0052FF, #4D7CFF)" }}
            >
              instant answers
            </span>
          </h2>

          <p className="max-w-lg font-sans text-base text-white/50">
            Three steps turn your static documents into a living, queryable knowledge base.
          </p>
        </div>

        {/* Feature cards */}
        <div className="grid grid-cols-1 gap-5 md:grid-cols-3">
          {FEATURES.map((feature) => (
            <FeatureCard key={feature.title} {...feature} />
          ))}
        </div>
      </div>
    </section>
  )
}
