import Badge from './Badge'

export default function ScoreBreakdown({ score }) {
  if (!score) {
    return <div className="text-sm text-white/50">Scoring not yet complete.</div>
  }
  const rows = [
    ['Credit History', score.creditHistoryPoints, 35],
    ['DTI', score.dtiPoints, 25],
    ['Income Stability', score.incomeStabilityPoints, 25],
    ['Relationship / Collateral', score.relationshipPoints, 15],
  ]
  return (
    <div>
      <div className="space-y-1.5 mb-3">
        {rows.map(([label, val, max]) => (
          <div key={label} className="flex items-center justify-between text-sm">
            <span className="text-white/60">{label}</span>
            <span className="text-white/90 font-mono">{val} / {max}</span>
          </div>
        ))}
      </div>
      <div className="flex items-center justify-between border-t border-white/10 pt-2">
        <span className="text-white font-semibold">Total</span>
        <span className="text-white font-mono font-semibold">{score.totalScore} / 100</span>
      </div>
      <div className="flex items-center justify-between mt-2">
        <Badge value={score.decisionBand} />
        <span className="text-xs text-white/40">DTI {score.dtiPercent}%</span>
      </div>
      <p className="text-xs text-white/50 mt-3">{score.decisionReason}</p>
    </div>
  )
}
