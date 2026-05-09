export default function StatCard({ title, value, icon: Icon, color, subtitle, trend }) {
  const colorMap = {
    purple: { bg: 'bg-brand-500/10', icon: 'text-brand-400', border: 'border-brand-500/20', glow: 'hover:shadow-glow' },
    red: { bg: 'bg-red-500/10', icon: 'text-red-400', border: 'border-red-500/20', glow: 'hover:shadow-[0_0_20px_rgba(239,68,68,0.2)]' },
    amber: { bg: 'bg-amber-500/10', icon: 'text-amber-400', border: 'border-amber-500/20', glow: 'hover:shadow-[0_0_20px_rgba(245,158,11,0.2)]' },
    blue: { bg: 'bg-blue-500/10', icon: 'text-blue-400', border: 'border-blue-500/20', glow: 'hover:shadow-[0_0_20px_rgba(59,130,246,0.2)]' },
    green: { bg: 'bg-emerald-500/10', icon: 'text-emerald-400', border: 'border-emerald-500/20', glow: 'hover:shadow-[0_0_20px_rgba(16,185,129,0.2)]' },
  }
  const c = colorMap[color] || colorMap.purple

  return (
    <div className={`card p-5 border ${c.border} ${c.glow} transition-all duration-300 hover:-translate-y-0.5 cursor-default animate-slide-up`}>
      <div className="flex items-start justify-between mb-4">
        <p className="text-sm text-gray-400 font-medium">{title}</p>
        <div className={`w-9 h-9 rounded-lg ${c.bg} flex items-center justify-center`}>
          <Icon className={`w-4.5 h-4.5 ${c.icon}`} style={{ width: '18px', height: '18px' }} />
        </div>
      </div>
      <p className="text-3xl font-bold text-gray-100 mb-1">{value?.toLocaleString() ?? '—'}</p>
      {subtitle && <p className="text-xs text-gray-500">{subtitle}</p>}
      {trend && (
        <p className={`text-xs mt-1 font-medium ${trend > 0 ? 'text-emerald-400' : 'text-red-400'}`}>
          {trend > 0 ? '↑' : '↓'} {Math.abs(trend)}% from last week
        </p>
      )}
    </div>
  )
}
