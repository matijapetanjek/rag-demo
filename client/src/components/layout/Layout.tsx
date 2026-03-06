import { type ReactNode } from "react"
import { Navbar } from "@/components/layout/Navbar"

interface LayoutProps {
  children: ReactNode
}

export function Layout({ children }: LayoutProps) {
  return (
    <div className="flex min-h-screen flex-col bg-background">
      <Navbar />
      <main className="flex-1">{children}</main>
      {/* Footer placeholder — added in Task 4 */}
    </div>
  )
}
