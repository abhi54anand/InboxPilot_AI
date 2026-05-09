export default function PriorityBadge({ priority }) {
  const map = {
    URGENT: 'badge-urgent',
    IMPORTANT: 'badge-important',
    INFORMATIONAL: 'badge-informational',
  }
  const labels = {
    URGENT: '🔴 Urgent',
    IMPORTANT: '🟡 Important',
    INFORMATIONAL: '🔵 Info',
  }
  return (
    <span className={map[priority] || 'badge-informational'}>
      {labels[priority] || priority}
    </span>
  )
}
