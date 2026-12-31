import type { EventSummary } from '../types/event'

export async function getEvents(): Promise<EventSummary[]> {
  const response = await fetch('/api/events')

  if (!response.ok) {
    throw new Error(`Server returned ${response.status}`)
  }

  return response.json()
}