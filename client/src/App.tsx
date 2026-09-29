import { BrowserRouter, Route, Routes } from "react-router"
import { Layout } from "@/components/layout/Layout"
import { HomePage } from "@/pages/HomePage"
import { AddKnowledgePage } from "@/pages/AddKnowledgePage"

function App() {
  return (
    <BrowserRouter>
      <Layout>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/add-knowledge" element={<AddKnowledgePage />} />
        </Routes>
      </Layout>
    </BrowserRouter>
  )
}

export default App
