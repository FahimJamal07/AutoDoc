import React from 'react'
import { useMutation } from '@tanstack/react-query'
import useGenerationSSE from '../lib/hooks/useGenerationSSE'
import { startGenerationTask, cancelGenerationTask } from '../lib/api/readme'

type Props = {
  initiallyVisible?: boolean
  onClose?: () => void
}

export function GenerationProgressModal({ initiallyVisible = false, onClose }: Props) {
  const [visible, setVisible] = React.useState(initiallyVisible)
  const [taskId, setTaskId] = React.useState<string | null>(null)

  const startMutation = useMutation({
    mutationFn: startGenerationTask,
    onSuccess: (id) => setTaskId(id as unknown as string),
  })

  const cancelMutation = useMutation({
    mutationFn: cancelGenerationTask,
  })

  const { events } = useGenerationSSE(taskId)

  const latestProgress = events.filter((e) => e.type === 'progress').slice(-1)[0]
  const finished = events.some((e) => e.type === 'finished')
  const error = events.find((e) => e.type === 'error')

  function openAndStart(vars: any) {
    setVisible(true)
    startMutation.mutate(vars)
  }

  function handleCancel() {
    if (!taskId) return
    cancelMutation.mutate(taskId)
  }

  return (
    <div style={{ display: visible ? 'block' : 'none' }} className="generation-modal">
      <div className="modal-body">
        <h3>README Generation</h3>
        {latestProgress ? (
          <div>
            <p>Stage: {(latestProgress as any).data.stage}</p>
            <p>Progress: {(latestProgress as any).data.progress}%</p>
          </div>
        ) : (
          <p>Waiting for progress...</p>
        )}

        {error && <div className="text-red-600">Error: {error.data}</div>}

        <div className="modal-actions">
          {!finished && <button onClick={handleCancel}>Cancel</button>}
          <button
            onClick={() => {
              setVisible(false)
              onClose?.()
            }}
          >
            Close
          </button>
        </div>
      </div>
    </div>
  )
}

export default GenerationProgressModal
