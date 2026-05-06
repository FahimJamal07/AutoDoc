import { useEffect, useRef, useState } from 'react'
import { generationEventsUrl } from '../api/readme'

type ProgressEventData = {
  stage?: string
  progress?: number
  timestamp?: string
}

export type GenerationEvent =
  | { type: 'status'; data: string }
  | { type: 'progress'; data: ProgressEventData }
  | { type: 'result'; data: any }
  | { type: 'finished'; data: string }
  | { type: 'error'; data: string }
  | { type: 'cancelled'; data: boolean }

export function useGenerationSSE(taskId: string | null) {
  const [events, setEvents] = useState<GenerationEvent[]>([])
  const esRef = useRef<EventSource | null>(null)

  useEffect(() => {
    if (!taskId) return

    const url = generationEventsUrl(taskId)
    const es = new EventSource(url)
    esRef.current = es

    const push = (evt: GenerationEvent) => setEvents((s) => [...s, evt])

    es.addEventListener('status', (e: MessageEvent) => push({ type: 'status', data: e.data }))
    es.addEventListener('progress', (e: MessageEvent) => {
      try {
        push({ type: 'progress', data: JSON.parse(e.data) })
      } catch {
        push({ type: 'progress', data: { stage: e.data } })
      }
    })
    es.addEventListener('result', (e: MessageEvent) => {
      try {
        push({ type: 'result', data: JSON.parse(e.data) })
      } catch {
        push({ type: 'result', data: e.data })
      }
    })
    es.addEventListener('finished', (e: MessageEvent) => push({ type: 'finished', data: e.data }))
    es.addEventListener('error', (e: MessageEvent) => push({ type: 'error', data: e.data }))
    es.addEventListener('cancelled', (e: MessageEvent) => push({ type: 'cancelled', data: e.data === 'true' }))

    es.onerror = (err) => {
      push({ type: 'error', data: 'EventSource error' })
      // attempt reconnect is handled by browser
    }

    return () => {
      es.close()
      esRef.current = null
    }
  }, [taskId])

  return { events, eventSource: esRef.current }
}

export default useGenerationSSE
