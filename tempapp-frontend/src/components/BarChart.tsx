export interface Bar {
    key: string
    label: string
    value: number
    display: string
    dimmed?: boolean
  }
  
  export function BarChart({ bars }: { bars: Bar[] }) {
    const max = Math.max(...bars.map((b) => b.value), 1)
  
    return (
      <div className="bar-chart">
        {bars.map((b) => (
          <div key={b.key} className="bar-col">
            <div className="bar-value">{b.display}</div>
            <div className="bar-track">
              <div
                className={b.dimmed ? 'bar-fill dimmed' : 'bar-fill'}
                style={{ height: `${(b.value / max) * 100}%` }}
              />
            </div>
            <div className="bar-label">{b.label}</div>
          </div>
        ))}
      </div>
    )
  }