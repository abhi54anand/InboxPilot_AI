import { useState } from 'react'
import { FileText, RefreshCw, CheckSquare, Clock, Zap } from 'lucide-react'
import { aiService } from '../../services/aiService'
import toast from 'react-hot-toast'

export default function AISummaryPanel({ emailId, initialData }) {
  const [data, setData] = useState(initialData || null)
  const [loading, setLoading] = useState(false)

  const generate = async () => {
    setLoading(true)
    try {
      const res = await aiService.summarizeEmail(emailId)
      setData(res.data)
      toast.success(res.data.cached ? 'Loaded cached summary' : 'Summary generated!')
    } catch (e) {
      toast.error('Failed to summarize email')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 bg-purple-500/20 rounded-lg flex items-center justify-center">
            <FileText className="w-3.5 h-3.5 text-purple-400" />
          </div>
          <h3 className="font-semibold text-gray-200">AI Summary</h3>
          {data?.cached && <span className="text-xs bg-green-500/20 text-green-400 px-2 py-0.5 rounded-full border border-green-500/30">Cached</span>}
        </div>
        <button onClick={generate} disabled={loading} className="btn-secondary text-xs flex items-center gap-1.5 py-1.5 px-3">
          {loading ? <RefreshCw className="w-3.5 h-3.5 animate-spin" /> : <Zap className="w-3.5 h-3.5" />}
          {loading ? 'Summarizing...' : data ? 'Refresh' : 'Summarize'}
        </button>
      </div>

      {loading && (
        <div className="card p-5 space-y-3 animate-pulse">
          {[1,2,3].map(i => <div key={i} className="shimmer-line h-3 rounded" style={{ width: `${90 - i*15}%` }} />)}
        </div>
      )}

      {!loading && data && (
        <div className="space-y-3 animate-fade-in">
          {/* Summary Points */}
          {data.summaryPoints?.length > 0 && (
            <div className="card p-4 bg-gradient-to-br from-purple-500/10 to-purple-600/5 border-purple-500/20">
              <p className="text-xs font-semibold text-purple-400 uppercase tracking-wider mb-3 flex items-center gap-1.5">
                <FileText className="w-3.5 h-3.5" /> Key Points
              </p>
              <ul className="space-y-2">
                {data.summaryPoints.map((point, i) => (
                  <li key={i} className="flex items-start gap-2 text-sm text-gray-300">
                    <span className="w-4 h-4 bg-purple-500/30 rounded-full flex items-center justify-center text-purple-300 text-xs flex-shrink-0 mt-0.5">{i + 1}</span>
                    {point}
                  </li>
                ))}
              </ul>
            </div>
          )}
          {/* Action Items */}
          {data.actionItems?.length > 0 && (
            <div className="card p-4 bg-gradient-to-br from-blue-500/10 to-blue-600/5 border-blue-500/20">
              <p className="text-xs font-semibold text-blue-400 uppercase tracking-wider mb-3 flex items-center gap-1.5">
                <CheckSquare className="w-3.5 h-3.5" /> Action Items
              </p>
              <ul className="space-y-2">
                {data.actionItems.map((item, i) => (
                  <li key={i} className="flex items-start gap-2 text-sm text-gray-300">
                    <span className="text-blue-400 mt-0.5">→</span> {item}
                  </li>
                ))}
              </ul>
            </div>
          )}
          {/* Deadlines */}
          {data.deadlines?.length > 0 && (
            <div className="card p-4 bg-gradient-to-br from-red-500/10 to-red-600/5 border-red-500/20">
              <p className="text-xs font-semibold text-red-400 uppercase tracking-wider mb-3 flex items-center gap-1.5">
                <Clock className="w-3.5 h-3.5" /> Deadlines
              </p>
              <ul className="space-y-2">
                {data.deadlines.map((d, i) => (
                  <li key={i} className="flex items-start gap-2 text-sm text-gray-300">
                    <span className="text-red-400 mt-0.5">⏰</span> {d}
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      )}

      {!loading && !data && (
        <div className="card p-8 text-center border-dashed border-dark-border">
          <FileText className="w-8 h-8 text-purple-400 mx-auto mb-3 opacity-50" />
          <p className="text-gray-400 text-sm mb-1">No summary yet</p>
          <p className="text-gray-500 text-xs">Click Summarize to extract key points and action items</p>
        </div>
      )}
    </div>
  )
}
