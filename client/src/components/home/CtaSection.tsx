import { ArrowRightIcon, LockIcon } from "lucide-react"
import { Button } from "@/components/ui/button"

export function CtaSection() {
  return (
    <section
      className="relative py-28 text-center"
      style={{ backgroundColor: "var(--brand-dark)" }}
    >
      {/* Dot pattern texture */}
      <div
        className="pointer-events-none absolute inset-0 opacity-[0.03]"
        style={{
          backgroundImage: "radial-gradient(circle, white 1px, transparent 1px)",
          backgroundSize: "32px 32px",
        }}
      />

      {/* Radial glow behind content */}
      <div
        className="pointer-events-none absolute left-1/2 top-1/2 h-[500px] w-[500px] -translate-x-1/2 -translate-y-1/2 rounded-full blur-[120px]"
        style={{ background: "radial-gradient(circle, rgba(0,82,255,0.08), transparent)" }}
      />

      <div className="relative mx-auto flex max-w-2xl flex-col items-center gap-8 px-4 sm:px-6">
        {/* Section badge */}
        <div className="inline-flex items-center gap-2.5 rounded-full border border-[#0052FF]/30 bg-[#0052FF]/10 px-4 py-2">
          <span className="h-2 w-2 animate-pulse rounded-full bg-[#4D7CFF]" />
          <span className="font-mono text-[11px] uppercase tracking-[0.15em] text-[#4D7CFF]">
            Ready to start?
          </span>
        </div>

        {/* Headline */}
        <div className="flex flex-col gap-4">
          <h2 className="font-display text-3xl leading-tight text-white sm:text-[2.75rem]">
            Turn your documents into a{" "}
            <span
              className="bg-clip-text text-transparent"
              style={{ backgroundImage: "linear-gradient(to right, #0052FF, #4D7CFF)" }}
            >
              knowledge engine
            </span>
          </h2>
          <p className="font-sans text-base text-white/50">
            Start for free. No credit card required. Your data never leaves your control.
          </p>
        </div>

        {/* CTA button + privacy note */}
        <div className="flex flex-col items-center gap-3">
          <Button
            className="group h-14 rounded-xl px-10 text-base font-semibold text-white transition-all duration-200 hover:-translate-y-0.5 active:scale-[0.98]"
            style={{
              background: "linear-gradient(135deg, #0052FF, #4D7CFF)",
              boxShadow: "0 8px 24px rgba(0, 82, 255, 0.35)",
            }}
          >
            Get started for free
            <ArrowRightIcon className="size-4 transition-transform duration-200 group-hover:translate-x-1" />
          </Button>

          <p className="flex items-center gap-1.5 font-sans text-xs text-white/35">
            <LockIcon className="size-3.5" />
            Private by default. Your documents are never shared.
          </p>
        </div>
      </div>
    </section>
  )
}
