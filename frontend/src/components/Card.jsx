export default function Card({ title, actions, children, className = '' }) {
  return (
    <div className={`rounded-xl border border-white/10 bg-white/5 backdrop-blur-sm p-5 ${className}`}>
      {(title || actions) && (
        <div className="flex items-center justify-between mb-4">
          {title && <h2 className="text-sm font-semibold text-white/80 uppercase tracking-wide">{title}</h2>}
          {actions}
        </div>
      )}
      {children}
    </div>
  )
}
