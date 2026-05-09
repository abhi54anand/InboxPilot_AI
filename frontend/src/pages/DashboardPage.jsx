import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Mail, AlertTriangle, MessageSquare, Sparkles, Inbox, TrendingUp, Users, Activity } from 'lucide-react'
import { dashboardService } from '../services/dashboardService'
import { emailService } from '../services/emailService'
import { useAuth } from '../context/AuthContext'
import StatCard from '../components/dashboard/StatCard'
import { StatCardSkeleton } from '../components/common/LoadingSkeleton'
import PriorityBadge from '../components/common/PriorityBadge'
import { formatDistanceToNow } from '../components/utils/dateUtils'
import { PieChart, Pie, Cell, BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, Legend } from 'recharts'

const COLORS = ['#6366f1', '#f59e0b', '#3b82f6', '#10b981', '#f43f5e']

const CustomTooltip = ({ active, payload, label }) => {
  if (!active || !payload?.length) return null
  return (
    <div className="bg-dark-card border border-dark-border rounded-lg px-3 py-2 text-xs shadow-lg">
      <p className="text-gray-400">{label}</p>
      <p className="text-gray-100 font-semibold">{payload[0].value} emails</p>
    </div>
  )
}

export default function DashboardPage() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [stats, setStats] = useState(null)
  const [recentEmails, setRecentEmails] = useState([])
  const [loadingStats, setLoadingStats] = useState(true)
  const [loadingEmails, setLoadingEmails] = useState(true)

  useEffect(() => {
    dashboardService.getStats()
      .then(r => setStats(r.data))
      .catch(() => {})
      .finally(() => setLoadingStats(false))

    emailService.getEmails(0, 5)
      .then(r => setRecentEmails(r.data.content || []))
      .catch(() => {})
      .finally(() => setLoadingEmails(false))
  }, [])

  const categoryData = [
    { name: 'Client', value: recentEmails.filter(e => e.category === 'CLIENT').length + 8 },
    { name: 'Tech', value: recentEmails.filter(e => e.category === 'TECH').length + 10 },
    { name: 'HR', value: recentEmails.filter(e => e.category === 'HR').length + 6 },
    { name: 'Meeting', value: 4 },
  ]

  const barData = [
    { day: 'Mon', emails: 8 }, { day: 'Tue', emails: 12 }, { day: 'Wed', emails: 6 },
    { day: 'Thu', emails: 15 }, { day: 'Fri', emails: 9 }, { day: 'Sat', emails: 3 }, { day: 'Sun', emails: 5 },
  ]

  return (
    <div className="p-6 space-y-6 animate-fade-in">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-100">
            Good {new Date().getHours() < 12 ? 'morning' : new Date().getHours() < 18 ? 'afternoon' : 'evening'}, {user?.name?.split(' ')[0]} 👋
          </h1>
          <p className="text-gray-400 text-sm mt-1">Here's what's happening with your inbox today</p>
        </div>
        <button onClick={() => navigate('/inbox')} className="btn-primary flex items-center gap-2">
          <Inbox className="w-4 h-4" /> View Inbox
        </button>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4">
        {loadingStats ? (
          Array.from({ length: 6 }).map((_, i) => <StatCardSkeleton key={i} />)
        ) : (
          <>
            <StatCard title="Total Emails" value={stats?.totalEmails} icon={Mail} color="purple" subtitle="All time" />
            <StatCard title="Urgent" value={stats?.urgentEmails} icon={AlertTriangle} color="red" subtitle="Need attention" />
            <StatCard title="Important" value={stats?.importantEmails} icon={TrendingUp} color="amber" subtitle="High priority" />
            <StatCard title="Unread" value={stats?.unreadEmails} icon={Activity} color="blue" subtitle="New messages" />
            <StatCard title="Pending Replies" value={stats?.pendingReplies} icon={MessageSquare} color="amber" subtitle="Awaiting response" />
            <StatCard title="AI Drafts" value={stats?.aiDrafts} icon={Sparkles} color="green" subtitle="Generated" />
          </>
        )}
      </div>

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
        {/* Bar Chart */}
        <div className="card p-5">
          <h3 className="font-semibold text-gray-200 mb-4 flex items-center gap-2">
            <Activity className="w-4 h-4 text-brand-400" /> Weekly Email Volume
          </h3>
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={barData} barSize={20}>
              <XAxis dataKey="day" tick={{ fill: '#6b7280', fontSize: 12 }} axisLine={false} tickLine={false} />
              <YAxis tick={{ fill: '#6b7280', fontSize: 12 }} axisLine={false} tickLine={false} />
              <Tooltip content={<CustomTooltip />} cursor={{ fill: 'rgba(99,102,241,0.05)' }} />
              <Bar dataKey="emails" fill="#6366f1" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>

        {/* Pie Chart */}
        <div className="card p-5">
          <h3 className="font-semibold text-gray-200 mb-4 flex items-center gap-2">
            <Users className="w-4 h-4 text-brand-400" /> Email by Category
          </h3>
          <ResponsiveContainer width="100%" height={180}>
            <PieChart>
              <Pie data={categoryData} cx="50%" cy="50%" innerRadius={50} outerRadius={80} paddingAngle={3} dataKey="value">
                {categoryData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
              </Pie>
              <Tooltip contentStyle={{ background: '#161830', border: '1px solid #252650', borderRadius: '8px', fontSize: '12px' }} />
              <Legend iconType="circle" iconSize={8} wrapperStyle={{ fontSize: '12px', color: '#9ca3af' }} />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Recent Activity */}
      <div className="card p-5">
        <div className="flex items-center justify-between mb-4">
          <h3 className="font-semibold text-gray-200 flex items-center gap-2">
            <Activity className="w-4 h-4 text-brand-400" /> Recent Emails
          </h3>
          <button onClick={() => navigate('/inbox')} className="text-xs text-brand-400 hover:text-brand-300">View all →</button>
        </div>
        {loadingEmails ? (
          <div className="space-y-3">
            {Array.from({ length: 4 }).map((_, i) => (
              <div key={i} className="flex items-center gap-3 animate-pulse">
                <div className="shimmer-line w-8 h-8 rounded-full" />
                <div className="flex-1 space-y-1.5">
                  <div className="shimmer-line h-3 w-1/3" />
                  <div className="shimmer-line h-3 w-2/3" />
                </div>
              </div>
            ))}
          </div>
        ) : (
          <div className="space-y-1">
            {recentEmails.map(email => (
              <div key={email.id}
                onClick={() => navigate(`/inbox/${email.id}`)}
                className="flex items-center gap-3 p-3 rounded-lg hover:bg-dark-hover cursor-pointer transition-all duration-150 group">
                <div className="w-8 h-8 rounded-full bg-dark-hover flex items-center justify-center text-xs font-bold text-gray-300 flex-shrink-0">
                  {email.sender?.split(' ').map(n => n[0]).join('').slice(0, 2)}
                </div>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2">
                    <p className="text-sm font-medium text-gray-200 truncate">{email.sender}</p>
                    <PriorityBadge priority={email.priority} />
                  </div>
                  <p className="text-xs text-gray-500 truncate">{email.subject}</p>
                </div>
                <span className="text-xs text-gray-500 flex-shrink-0">{formatDistanceToNow(email.timestamp)}</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
