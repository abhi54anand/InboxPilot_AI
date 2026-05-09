import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { ArrowLeft, Trash2, Tag, Clock, User, Mail } from 'lucide-react'
import { emailService } from '../services/emailService'
import { aiService } from '../services/aiService'
import AISuggestionsPanel from '../components/email/AISuggestionsPanel'
import AISummaryPanel from '../components/email/AISummaryPanel'
import PriorityBadge from '../components/common/PriorityBadge'
import { CardSkeleton } from '../components/common/LoadingSkeleton'
import { formatDate } from '../components/utils/dateUtils'
import toast from 'react-hot-toast'

export default function EmailDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [email, setEmail] = useState(null)
  const [loading, setLoading] = useState(true)
  const [classifying, setClassifying] = useState(false)
  const [activeTab, setActiveTab] = useState('replies')

  useEffect(() => {
    emailService.getEmail(id)
      .then(r => setEmail(r.data))
      .catch(() => toast.error('Failed to load email'))
      .finally(() => setLoading(false))
  }, [id])

  const handleDelete = async () => {
    if (!confirm('Delete this email?')) return
    try {
      await emailService.deleteEmail(id)
      toast.success('Email deleted')
      navigate('/inbox')
    } catch { toast.error('Failed to delete email') }
  }

  const handleClassify = async () => {
    setClassifying(true)
    try {
      const res = await aiService.classifyPriority(id)
      setEmail(prev => ({ ...prev, priority: res.data.priority }))
      toast.success(`Priority updated: ${res.data.priority}`)
    } catch { toast.error('Classification failed') }
    finally { setClassifying(false) }
  }

  if (loading) return (
    <div className="p-6 space-y-4">
      <CardSkeleton />
      <CardSkeleton />
    </div>
  )
  if (!email) return (
    <div className="flex items-center justify-center h-full text-gray-400">Email not found</div>
  )

  const initials = email.sender?.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase()

  return (
    <div className="h-full flex flex-col animate-fade-in">
      {/* Header */}
      <div className="flex-shrink-0 px-5 py-4 border-b border-dark-border bg-dark-surface flex items-center gap-3">
        <button onClick={() => navigate('/inbox')} className="btn-ghost p-2">
          <ArrowLeft className="w-4 h-4" />
        </button>
        <div className="flex-1">
          <h2 className="font-semibold text-gray-100 truncate">{email.subject}</h2>
          <div className="flex items-center gap-2 mt-0.5">
            <PriorityBadge priority={email.priority} />
            <span className="text-xs text-gray-500 bg-dark-hover px-2 py-0.5 rounded-full">{email.category}</span>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <button onClick={handleClassify} disabled={classifying}
            className="btn-secondary text-xs flex items-center gap-1.5 py-1.5 px-3">
            <Tag className={`w-3.5 h-3.5 ${classifying ? 'animate-spin' : ''}`} />
            {classifying ? 'Classifying...' : 'AI Classify'}
          </button>
          <button onClick={handleDelete} className="btn-ghost p-2 text-gray-500 hover:text-red-400">
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      </div>

      <div className="flex-1 overflow-auto">
        <div className="max-w-5xl mx-auto p-5 space-y-5">
          {/* Email Card */}
          <div className="card p-6">
            <div className="flex items-start gap-4 mb-5 pb-5 border-b border-dark-border">
              <div className="w-11 h-11 rounded-full bg-gradient-to-br from-brand-500 to-purple-600 flex items-center justify-center text-sm font-bold text-white flex-shrink-0">
                {initials}
              </div>
              <div className="flex-1">
                <div className="flex items-start justify-between gap-4">
                  <div>
                    <p className="font-semibold text-gray-100">{email.sender}</p>
                    <p className="text-sm text-gray-400 flex items-center gap-1 mt-0.5">
                      <Mail className="w-3.5 h-3.5" /> {email.senderEmail}
                    </p>
                  </div>
                  <p className="text-xs text-gray-500 flex items-center gap-1 flex-shrink-0">
                    <Clock className="w-3.5 h-3.5" /> {formatDate(email.timestamp)}
                  </p>
                </div>
              </div>
            </div>
            <div className="prose prose-invert max-w-none">
              <p className="text-gray-300 leading-relaxed whitespace-pre-wrap text-sm">{email.body}</p>
            </div>
          </div>

          {/* AI Tabs */}
          <div className="card overflow-hidden">
            <div className="flex border-b border-dark-border">
              {[
                { key: 'replies', label: '✨ Reply Suggestions' },
                { key: 'summary', label: '📋 Summary' },
              ].map(tab => (
                <button key={tab.key} onClick={() => setActiveTab(tab.key)}
                  className={`px-5 py-3.5 text-sm font-medium transition-all duration-200 border-b-2 -mb-px
                    ${activeTab === tab.key
                      ? 'border-brand-500 text-brand-400 bg-brand-500/5'
                      : 'border-transparent text-gray-400 hover:text-gray-200 hover:bg-dark-hover'}`}>
                  {tab.label}
                </button>
              ))}
            </div>
            <div className="p-5">
              {activeTab === 'replies' && <AISuggestionsPanel emailId={email.id} />}
              {activeTab === 'summary' && <AISummaryPanel emailId={email.id} />}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
