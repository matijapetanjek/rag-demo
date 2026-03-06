import { Hero } from "@/components/home/Hero"
import { Features } from "@/components/home/Features"
import { HowItWorks } from "@/components/home/HowItWorks"
import { CtaSection } from "@/components/home/CtaSection"

export function HomePage() {
  return (
    <>
      <Hero />
      <Features />
      <HowItWorks />
      <CtaSection />
    </>
  )
}
