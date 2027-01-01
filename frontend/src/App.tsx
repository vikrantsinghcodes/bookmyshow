import { BrowserRouter, Route, Routes } from 'react-router'
import { EventsPage } from './pages/EventsPage'
import { SeatsPage } from './pages/SeatsPage'

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<EventsPage />} />
        <Route path="/events/:eventId/seats" element={<SeatsPage />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
