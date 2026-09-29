import { useState } from "react"
import { BrainIcon, MenuIcon } from "lucide-react"
import { NavLink } from "react-router"
import { Button } from "@/components/ui/button"
import { Sheet, SheetContent, SheetTrigger } from "@/components/ui/sheet"
import { SheetTitle } from "@/components/ui/sheet"
import { cn } from "@/lib/utils"
import { NAV_LINKS } from "@/config/navigation"

export function Navbar() {
  const [mobileOpen, setMobileOpen] = useState(false)

  return (
    <header className="sticky top-0 z-50 w-full border-b border-border bg-background/80 backdrop-blur-md">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4 sm:px-6">
        {/* Logo */}
        <NavLink to="/" className="flex items-center gap-2.5 rounded-md focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring">
          <span
            className="flex h-8 w-8 items-center justify-center rounded-lg"
            style={{ background: "linear-gradient(135deg, #0052FF, #4D7CFF)" }}
          >
            <BrainIcon className="size-4 text-white" />
          </span>
          <span className="font-sans text-[15px] font-semibold tracking-tight text-foreground">
            KnowledgeAI
          </span>
        </NavLink>

        {/* Desktop nav */}
        <nav className="hidden items-center gap-1 md:flex" aria-label="Primary">
          {NAV_LINKS.map((link) =>
            link.href.startsWith("/") ? (
              <NavLink
                key={link.label}
                to={link.href}
                end={link.href === "/"}
                className={({ isActive }) =>
                  cn(
                    "rounded-md px-3.5 py-2 text-sm font-medium text-muted-foreground transition-colors hover:text-foreground",
                    isActive && "text-foreground"
                  )
                }
              >
                {link.label}
              </NavLink>
            ) : (
              <a
                key={link.label}
                href={link.href}
                className="rounded-md px-3.5 py-2 text-sm font-medium text-muted-foreground transition-colors hover:text-foreground"
              >
                {link.label}
              </a>
            )
          )}
        </nav>

        {/* Desktop CTA */}
        <div className="hidden items-center gap-3 md:flex">
          <Button
            className="h-9 rounded-xl px-5 text-sm font-semibold text-white shadow-sm transition-all duration-200 hover:-translate-y-0.5"
            style={{ background: "linear-gradient(135deg, #0052FF, #4D7CFF)" }}
          >
            Get Started
          </Button>
        </div>

        {/* Mobile hamburger */}
        <Sheet open={mobileOpen} onOpenChange={setMobileOpen}>
          <SheetTrigger asChild>
            <Button variant="ghost" size="icon" className="md:hidden" aria-label="Open menu">
              <MenuIcon className="size-5" />
            </Button>
          </SheetTrigger>
          <SheetContent side="right" className="w-72">
            <SheetTitle className="sr-only">Navigation menu</SheetTitle>
            <div className="flex flex-col gap-6 pt-6">
              <NavLink to="/" className="flex items-center gap-2.5" onClick={() => setMobileOpen(false)}>
                <span
                  className="flex h-8 w-8 items-center justify-center rounded-lg"
                  style={{ background: "linear-gradient(135deg, #0052FF, #4D7CFF)" }}
                >
                  <BrainIcon className="size-4 text-white" />
                </span>
                <span className="font-sans text-[15px] font-semibold tracking-tight">KnowledgeAI</span>
              </NavLink>
              <nav className="flex flex-col gap-1" aria-label="Mobile primary">
                {NAV_LINKS.map((link) =>
                  link.href.startsWith("/") ? (
                    <NavLink
                      key={link.label}
                      to={link.href}
                      end={link.href === "/"}
                      onClick={() => setMobileOpen(false)}
                      className={({ isActive }) =>
                        cn(
                          "rounded-md px-3 py-2.5 text-sm font-medium text-muted-foreground transition-colors hover:bg-muted hover:text-foreground",
                          isActive && "bg-muted text-foreground"
                        )
                      }
                    >
                      {link.label}
                    </NavLink>
                  ) : (
                    <a
                      key={link.label}
                      href={link.href}
                      onClick={() => setMobileOpen(false)}
                      className="rounded-md px-3 py-2.5 text-sm font-medium text-muted-foreground transition-colors hover:bg-muted hover:text-foreground"
                    >
                      {link.label}
                    </a>
                  )
                )}
              </nav>
              <Button
                className="h-11 w-full rounded-xl text-sm font-semibold text-white"
                style={{ background: "linear-gradient(135deg, #0052FF, #4D7CFF)" }}
              >
                Get Started
              </Button>
            </div>
          </SheetContent>
        </Sheet>
      </div>
    </header>
  )
}
