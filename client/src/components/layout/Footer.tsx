import { BrainIcon } from "lucide-react"
import { Separator } from "@/components/ui/separator"

const NAV_LINKS = [
  { label: "Home", href: "#" },
  { label: "Add Knowledge", href: "#add-knowledge" },
  { label: "Ask AI", href: "#ask-ai" },
]

export function Footer() {
  return (
    <footer className="border-t border-border bg-background">
      <div className="mx-auto max-w-6xl px-4 sm:px-6">
        {/* Main footer row */}
        <div className="flex flex-col gap-6 py-10 sm:flex-row sm:items-center sm:justify-between">
          {/* Logo + tagline */}
          <div className="flex flex-col gap-2">
            <a href="#" className="flex items-center gap-2.5">
              <span
                className="flex h-7 w-7 items-center justify-center rounded-lg"
                style={{ background: "linear-gradient(135deg, #0052FF, #4D7CFF)" }}
              >
                <BrainIcon className="size-4 text-white" />
              </span>
              <span className="font-sans text-sm font-semibold tracking-tight text-foreground">
                KnowledgeAI
              </span>
            </a>
            <p className="text-xs text-muted-foreground">
              Ask your documents anything, privately.
            </p>
          </div>

          {/* Nav links */}
          <nav className="flex items-center gap-5" aria-label="Footer">
            {NAV_LINKS.map((link) => (
              <a
                key={link.label}
                href={link.href}
                className="text-sm text-muted-foreground transition-colors hover:text-foreground"
              >
                {link.label}
              </a>
            ))}
          </nav>
        </div>

        <Separator />

        {/* Copyright bar */}
        <div className="py-5 text-center text-xs text-muted-foreground">
          © {new Date().getFullYear()} KnowledgeAI. All rights reserved.
        </div>
      </div>
    </footer>
  )
}
