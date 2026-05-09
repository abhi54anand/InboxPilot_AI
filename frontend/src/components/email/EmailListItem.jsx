import { formatDistanceToNow } from '../utils/dateUtils'
import PriorityBadge from '../common/PriorityBadge'

const categoryIcon = { CLIENT: '🤝', TECH: '⚙️', HR: '👥', MEETING: '📅', DEFAULT: '📧' }

export default function EmailListItem({ email, isSelected, onClick }) {
  const initials = email.sender?.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2)
  const icon = categoryIcon[email.category] || categoryIcon.DEFAULT

  return (
    <div
      onClick={onClick}
      className={`flex items-start gap-3 p-4 cursor-pointer border-b border-dark-border transition-all duration-150 group
        ${isSelected ? 'bg-brand-500/10 border-l-2 border-l-brand-500' : 'hover:bg-dark-hover'}
        ${!email.isRead ? 'border-l-2 border-l-brand-400' : ''}
      `}
    >
      {/* Avatar */}
      <div className={`w-9 h-9 rounded-full flex items-center justify-center text-xs font-bold flex-shrink-0 mt-0.5
        ${isSelected ? 'bg-brand-500 text-white' : 'bg-dark-hover text-gray-300 group-hover:bg-dark-border'}`}>
        {initials}
      </div>

      {/* Content */}
      <div className="flex-1 min-w-0">
        <div className="flex items-center justify-between gap-2 mb-0.5">
          <span className={`text-sm truncate ${!email.isRead ? 'font-semibold text-gray-100' : 'font-medium text-gray-300'}`}>
            {email.sender}
          </span>
          <span className="text-xs text-gray-500 flex-shrink-0">
            {formatDistanceToNow(email.timestamp)}
          </span>
        </div>
        <div className="flex items-center gap-2 mb-1">
          <span className={`text-xs truncate ${!email.isRead ? 'text-gray-200 font-medium' : 'text-gray-400'}`}>
            {icon} {email.subject}
          </span>
        </div>
        <div className="flex items-center justify-between gap-2">
          <p className="text-xs text-gray-500 truncate flex-1">{email.body?.slice(0, 60)}...</p>
          <PriorityBadge priority={email.priority} />
        </div>
      </div>
    </div>
  )
}
