import { useState } from 'react'
import { Sparkles, Copy, Edit3, Send, Check, RefreshCw } from 'lucide-react'
import { aiService } from '../../services/aiService'
import toast from 'react-hot-toast'

const tones = [
  { key: 'professionalReply', label: 'Professional', icon: '💼', desc: 'Formal and business-oriented', color: 'from-blue-500/10 to-blue-600/5 border-blue-500/20' },
  { key: 'conciseReply', label: 'Concise', icon: '⚡', desc: 'Brief and to the point', color: 'from-amber-500/10 to-amber-600/5 border-amber-500/20' },
  { key: 'friendlyReply', label: 'Friendly', icon: '😊', desc: 'Warm and approachable', color: 'from-emerald-500/10 to-emerald-600/5 border-emerald-500/20' },
]

export default function AISuggestionsPanel({ emailId, initialData }) {
  const [data, setData] = useState(initialData || null)
  const [loading, setLoading] = useState(false)
  const [editingKey, setEditingKey] = useState(null)
  const [editText, setEditText] = useState('')
  const [copiedKey, setCopiedKey] = useState(null)

  const generate = async () => {
    setLoading(true)
    try {
      const res = await aiService.generateReplies(emailId)
      setData(res.data)
      toast.success(res.data.cached ? 'Loaded cached suggestions' : 'AI replies generated!')
    } catch (e) {
      toast.error('Failed to generate replies')
    } finally {
      setLoading(false)
    }
  }

  const copy = async (text, key) => {
    await navigator.clipboard.writeText(text)
    setCopiedKey(key)
    toast.success('Copied to clipboard!')
    setTimeout(() => setCopiedKey(null), 2000)
  }

  const startEdit = (key, text) => { setEditingKey(key); setEditText(text) }
  const saveEdit = (key) => {
    setData(prev => ({ ...prev, [key]: editText }))
    setEditingKey(null)
    toast.success('Reply updated')
  }

  const mockSend = (tone) => {
    toast.success(`✉️ Mock ${tone} reply sent!`)
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 bg-brand-500/20 rounded-lg flex items-center justify-center">
            <Sparkles className="w-3.5 h-3.5 text-brand-400" />
          </div>
          <h3 className="font-semibold text-gray-200">AI Reply Suggestions</h3>
          {data?.cached && <span className="text-xs bg-green-500/20 text-green-400 px-2 py-0.5 rounded-full border border-green-500/30">Cached</span>}
        </div>
        <button
          onClick={generate}
          disabled={loading}
          className="btn-primary text-xs flex items-center gap-1.5 py-1.5 px-3"
        >
          {loading ? <RefreshCw className="w-3.5 h-3.5 animate-spin" /> : <Sparkles className="w-3.5 h-3.5" />}
          {loading ? 'Generating...' : data ? 'Regenerate' : 'Generate'}
        </button>
      </div>

      {loading && (
        <div className="space-y-3">
          {[1,2,3].map(i => (
            <div key={i} className="card p-4 space-y-2 animate-pulse">
              <div className="shimmer-line h-3 w-1/4 rounded" />
              <div className="shimmer-line h-3 w-full rounded" />
              <div className="shimmer-line h-3 w-3/4 rounded" />
            </div>
          ))}
        </div>
      )}

      {!loading && data && (
        <div className="space-y-3 animate-fade-in">
          {tones.map(({ key, label, icon, desc, color }) => (
            <div key={key} className={`card p-4 bg-gradient-to-br border ${color}`}>
              <div className="flex items-center justify-between mb-2">
                <div className="flex items-center gap-2">
                  <span>{icon}</span>
                  <span className="font-medium text-sm text-gray-200">{label}</span>
                  <span className="text-xs text-gray-500">{desc}</span>
                </div>
                <div className="flex items-center gap-1">
                  <button onClick={() => copy(data[key], key)} className="btn-ghost py-1 px-2 text-xs flex items-center gap-1">
                    {copiedKey === key ? <Check className="w-3 h-3 text-green-400" /> : <Copy className="w-3 h-3" />}
                  </button>
                  <button onClick={() => editingKey === key ? saveEdit(key) : startEdit(key, data[key])} className="btn-ghost py-1 px-2 text-xs flex items-center gap-1">
                    <Edit3 className="w-3 h-3" />
                  </button>
                  <button onClick={() => mockSend(label)} className="btn-ghost py-1 px-2 text-xs flex items-center gap-1 text-brand-400">
                    <Send className="w-3 h-3" />
                  </button>
                </div>
              </div>
              {editingKey === key ? (
                <div className="space-y-2">
                  <textarea
                    value={editText}
                    onChange={e => setEditText(e.target.value)}
                    rows={4}
                    className="input text-sm resize-none"
                  />
                  <div className="flex gap-2">
                    <button onClick={() => saveEdit(key)} className="btn-primary text-xs py-1 px-3">Save</button>
                    <button onClick={() => setEditingKey(null)} className="btn-secondary text-xs py-1 px-3">Cancel</button>
                  </div>
                </div>
              ) : (
                <p className="text-sm text-gray-300 leading-relaxed whitespace-pre-wrap">{data[key]}</p>
              )}
            </div>
          ))}
        </div>
      )}

      {!loading && !data && (
        <div className="card p-8 text-center border-dashed border-dark-border">
          <Sparkles className="w-8 h-8 text-brand-400 mx-auto mb-3 opacity-50" />
          <p className="text-gray-400 text-sm mb-1">No reply suggestions yet</p>
          <p className="text-gray-500 text-xs">Click Generate to create AI-powered reply suggestions</p>
        </div>
      )}
    </div>
  )
}
