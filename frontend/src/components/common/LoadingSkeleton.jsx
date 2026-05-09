export function SkeletonLine({ width = 'w-full', height = 'h-4' }) {
  return <div className={`shimmer-line ${width} ${height}`} />
}

export function EmailListSkeleton() {
  return (
    <div className="space-y-px">
      {Array.from({ length: 8 }).map((_, i) => (
        <div key={i} className="flex items-start gap-4 p-4 border-b border-dark-border animate-fade-in">
          <div className="shimmer-line w-10 h-10 rounded-full flex-shrink-0" />
          <div className="flex-1 space-y-2">
            <div className="flex justify-between">
              <SkeletonLine width="w-32" height="h-3.5" />
              <SkeletonLine width="w-16" height="h-3" />
            </div>
            <SkeletonLine width="w-3/4" height="h-3" />
            <SkeletonLine width="w-1/2" height="h-3" />
          </div>
        </div>
      ))}
    </div>
  )
}

export function CardSkeleton() {
  return (
    <div className="card p-5 space-y-3 animate-fade-in">
      <SkeletonLine width="w-1/3" height="h-4" />
      <SkeletonLine width="w-full" height="h-3" />
      <SkeletonLine width="w-2/3" height="h-3" />
    </div>
  )
}

export function StatCardSkeleton() {
  return (
    <div className="card p-5 space-y-3">
      <div className="flex justify-between">
        <SkeletonLine width="w-24" height="h-3" />
        <div className="shimmer-line w-8 h-8 rounded-lg" />
      </div>
      <SkeletonLine width="w-16" height="h-8" />
      <SkeletonLine width="w-28" height="h-3" />
    </div>
  )
}
