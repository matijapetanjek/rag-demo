const STEPS = [
  {
    number: "01",
    title: "Upload a Document",
    description:
      "Add any PDF, text file, or paste content directly. KnowledgeAI handles splitting it into optimal chunks.",
  },
  {
    number: "02",
    title: "AI Processes It",
    description:
      "Each chunk is embedded into a high-dimensional vector and stored in your private pgvector database.",
  },
  {
    number: "03",
    title: "Ask Questions",
    description:
      "Type your question. The AI finds the most relevant chunks and returns a precise, grounded answer.",
  },
]

export function HowItWorks() {
  return (
    <section className="py-28">
      <div className="mx-auto max-w-6xl px-4 sm:px-6">
        {/* Section header */}
        <div className="mb-16 flex flex-col items-center gap-4 text-center">
          <div className="inline-flex items-center gap-2.5 rounded-full border border-[#0052FF]/25 bg-[#0052FF]/5 px-4 py-2">
            <span className="h-2 w-2 animate-pulse rounded-full bg-[#0052FF]" />
            <span className="font-mono text-[11px] uppercase tracking-[0.15em] text-[#0052FF]">
              The Process
            </span>
          </div>

          <h2 className="font-display text-3xl leading-tight text-foreground sm:text-[2.5rem]">
            Three steps to{" "}
            <span
              className="bg-clip-text text-transparent"
              style={{ backgroundImage: "linear-gradient(to right, #0052FF, #4D7CFF)" }}
            >
              smarter answers
            </span>
          </h2>
        </div>

        {/* Steps grid */}
        <div className="relative grid grid-cols-1 gap-8 md:grid-cols-3">
          {/* Connecting line (desktop only) */}
          <div
            className="absolute left-0 right-0 top-5 hidden h-px md:block"
            style={{ background: "linear-gradient(to right, transparent, rgba(0,82,255,0.2), transparent)" }}
            aria-hidden="true"
          />

          {STEPS.map((step, index) => (
            <div key={step.number} className="relative flex flex-col gap-4">
              {/* Step number circle + large ghost number */}
              <div className="flex items-center gap-3 md:flex-col md:items-start md:gap-4">
                <div
                  className="relative z-10 flex h-10 w-10 shrink-0 items-center justify-center rounded-full border-2 border-[#0052FF]/20 bg-background font-mono text-xs font-semibold text-[#0052FF]"
                  style={{ boxShadow: "0 0 0 4px rgba(0,82,255,0.06)" }}
                >
                  {index + 1}
                </div>

                <span
                  className="font-display text-5xl leading-none md:text-6xl"
                  style={{
                    backgroundImage: "linear-gradient(135deg, #0052FF, #4D7CFF)",
                    WebkitBackgroundClip: "text",
                    backgroundClip: "text",
                    color: "transparent",
                    opacity: 0.15,
                  }}
                >
                  {step.number}
                </span>
              </div>

              <div className="flex flex-col gap-1.5">
                <h3 className="font-sans text-base font-semibold text-foreground">{step.title}</h3>
                <p className="font-sans text-sm leading-relaxed text-muted-foreground">
                  {step.description}
                </p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>
  )
}
