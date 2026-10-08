import { BrowserRouter, Route, Routes } from "react-router"
import { Layout } from "@/components/layout/Layout"
import { HomePage } from "@/pages/HomePage"
import { ManageKnowledgePage } from "./pages/ManageKnowledgePage"
import { AskAiPage } from "./pages/AskAiPage"

function App() {
  return (
    <BrowserRouter>
      <Layout>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/manage-knowledge" element={<ManageKnowledgePage />} />
          <Route path="/ask-ai" element={<AskAiPage />} />
        </Routes>
      </Layout>
    </BrowserRouter>
  )
}

export default App