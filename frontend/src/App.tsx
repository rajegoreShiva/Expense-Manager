import { Route, Routes } from 'react-router'

function HomePlaceholder() {
  return (
    <main className="flex min-h-screen items-center justify-center p-6">
      <h1 className="text-2xl font-semibold">Welcome to the Expense Manager App</h1>
    </main>
  )
}

function App() {
  return (
    <Routes>
      <Route path="/" element={<HomePlaceholder />} />
    </Routes>
  )
}

export default App
