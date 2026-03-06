import { ArrowRightIcon, LockIcon } from "lucide-react"
import { Button } from "@/components/ui/button"
import { HeroGraphic } from "@/components/home/HeroGraphic"

export function Hero() {
  return (
    <section className="mx-auto max-w-6xl px-4 pb-24 pt-20 sm:px-6">
      <div className="grid grid-cols-1 items-center gap-12 lg:grid-cols-[1.1fr_0.9fr]">
        {/* Left column — content */}
        <div className="flex flex-col gap-8">
          {/* Section label badge */}
          <div className="inline-flex w-fit items-center gap-2.5 rounded-full border border-[#0052FF]/25 bg-[#0052FF]/5 px-4 py-2">
            <span className="h-2 w-2 animate-pulse rounded-full bg-[#0052FF]" />
            <span className="font-mono text-[11px] uppercase tracking-[0.15em] text-[#0052FF]">
              Powered by AI
            </span>
          </div>

          {/* Headline */}
          <div className="flex flex-col gap-4">
            <h1 className="font-display text-[2.75rem] leading-[1.05] tracking-[-0.02em] text-foreground sm:text-5xl lg:text-[5.25rem]">
              Your knowledge,{" "}
              <span className="relative inline-block">
                <span
                  className="bg-clip-text text-transparent"
                  style={{ backgroundImage: "linear-gradient(to right, #0052FF, #4D7CFF)" }}
                >
                  amplified
                </span>
                {/* Gradient underline bar */}
                <span
                  className="absolute -bottom-1 left-0 h-2.5 w-full rounded-sm opacity-20 md:-bottom-2 md:h-3"
                  style={{ backgroundImage: "linear-gradient(to right, #0052FF, #4D7CFF)" }}
                />
              </span>
            </h1>

            <p className="max-w-md font-sans text-base leading-relaxed text-muted-foreground sm:text-lg">
              Upload your documents, let AI index every word, then ask questions
              and get precise answers — all from your private knowledge base.
            </p>
          </div>

          {/* Privacy notice */}
          <div className="flex items-center gap-2 text-sm text-muted-foreground">
            <LockIcon className="size-4 shrink-0 text-[#0052FF]" />
            <span>Your data stays private. No sharing, ever.</span>
          </div>

          {/* CTA buttons */}
          <div className="flex flex-col gap-3 sm:flex-row">
            <Button
              className="group h-12 rounded-xl px-7 text-sm font-semibold text-white shadow-sm transition-all duration-200 hover:-translate-y-0.5 active:scale-[0.98]"
              style={{
                background: "linear-gradient(135deg, #0052FF, #4D7CFF)",
                boxShadow: "0 4px 14px rgba(0, 82, 255, 0.25)",
              }}
            >
              Get Started
              <ArrowRightIcon className="size-4 transition-transform duration-200 group-hover:translate-x-1" />
            </Button>

            <Button
              variant="ghost"
              className="h-12 rounded-xl px-7 text-sm font-medium text-muted-foreground hover:text-foreground"
            >
              See how it works
            </Button>
          </div>
        </div>

        {/* Right column — graphic (hidden on mobile) */}
        <div className="hidden lg:block">
          <HeroGraphic />
        </div>
      </div>
    </section>
  )
}
