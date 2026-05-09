import { useState, useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { Search, Filter, RefreshCw, Inbox } from 'lucide-react'
import { emailService } from '../services/emailService'
import { useDebounce } from '../hooks/useDebounce'
import EmailListItem from '../components/email/EmailListItem'
import Pagination from '../components/common/Pagination'
import { EmailListSkeleton } from '../components/common/LoadingSkeleton'
import toast from 'react-hot-toast'

const PRIORITIES = ['ALL', 'URGENT', 'IMPORTANT', 'INFORMATIONAL']

export default function InboxPage() {
  const navigate = useNavigate()
  const { id: selectedId } = useParams()
  const [emails, setEmails] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [priority, setPriority] = useState('ALL')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [total, setTotal] = useState(0)
  const debouncedSearch = useDebounce(search, 400)

  const fetchEmails = async () => {
    setLoading(true)
    try {
      const res = await emailService.getEmails(page, 15, debouncedSearch, priority)
      setEmails(res.data.content || [])
      setTotalPages(res.data.totalPages || 0)
      setTotal(res.data.totalElements || 0)
    } catch {
      toast.error('Failed to load emails')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { setPage(0) }, [debouncedSearch, priority])
  useEffect(() => { fetchEmails() }, [page, debouncedSearch, priority])

  return (
    <div className="h-full flex flex-col animate-fade-in">
      {/* Toolbar */}
      <div className="flex-shrink-0 px-5 py-4 border-b border-dark-border bg-dark-surface">
        <div className="flex items-center gap-3">
          <div className="flex items-center gap-2">
            <Inbox className="w-5 h-5 text-brand-400" />
            <h1 className="text-lg font-bold text-gray-100">Inbox</h1>
            <span className="text-xs bg-dark-hover text-gray-400 px-2 py-0.5 rounded-full">{total}</span>
          </div>
          <div className="flex-1 relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-500" />
            <input
              value={search}
              onChange={e => setSearch(e.target.value)}
              placeholder="Search emails..."
              className="input pl-9 py-2 text-sm"
            />
          </div>
          <div className="flex items-center gap-1 bg-dark-card border border-dark-border rounded-lg p-1">
            <Filter className="w-3.5 h-3.5 text-gray-500 ml-1 mr-0.5" />
            {PRIORITIES.map(p => (
              <button key={p} onClick={() => setPriority(p)}
                className={`text-xs px-2.5 py-1 rounded-md transition-all duration-150 font-medium
                  ${priority === p ? 'bg-brand-500 text-white' : 'text-gray-400 hover:text-gray-200 hover:bg-dark-hover'}`}>
                {p === 'ALL' ? 'All' : p.charAt(0) + p.slice(1).toLowerCase()}
              </button>
            ))}
          </div>
          <button onClick={fetchEmails} className="btn-ghost p-2" title="Refresh">
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
          </button>
        </div>
      </div>

      {/* Email List */}
      <div className="flex-1 overflow-auto bg-dark-surface">
        {loading ? (
          <EmailListSkeleton />
        ) : emails.length === 0 ? (
          <div className="flex flex-col items-center justify-center h-64 gap-3">
            <Inbox className="w-12 h-12 text-gray-600" />
            <p className="text-gray-400 font-medium">No emails found</p>
            <p className="text-gray-500 text-sm">Try adjusting your search or filters</p>
          </div>
        ) : (
          <>
            {emails.map(email => (
              <EmailListItem
                key={email.id}
                email={email}
                isSelected={String(email.id) === String(selectedId)}
                onClick={() => navigate(`/inbox/${email.id}`)}
              />
            ))}
            <Pagination currentPage={page} totalPages={totalPages} onPageChange={setPage} />
          </>
        )}
      </div>
    </div>
  )
}
