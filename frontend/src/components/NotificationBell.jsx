import { useEffect, useRef, useState } from 'react'
import client from '../api/client'

export default function NotificationBell() {
  const [notifications, setNotifications] = useState([])
  const [open, setOpen] = useState(false)
  const ref = useRef(null)

  const load = async () => {
    try {
      const { data } = await client.get('/notifications')
      setNotifications(data)
    } catch {
      // non-critical
    }
  }

  useEffect(() => {
    load()
    const interval = setInterval(load, 6000)
    return () => clearInterval(interval)
  }, [])

  useEffect(() => {
    const onClick = (e) => { if (ref.current && !ref.current.contains(e.target)) setOpen(false) }
    document.addEventListener('mousedown', onClick)
    return () => document.removeEventListener('mousedown', onClick)
  }, [])

  const unread = notifications.filter((n) => !n.read).length

  const markRead = async (id) => {
    await client.post(`/notifications/${id}/read`)
    load()
  }

  return (
    <div className="relative" ref={ref}>
      <button onClick={() => setOpen((o) => !o)} className="relative text-white/70 hover:text-white">
        🔔
        {unread > 0 && (
          <span className="absolute -top-1 -right-1 bg-rose-500 text-white text-[10px] rounded-full w-4 h-4 flex items-center justify-center">
            {unread}
          </span>
        )}
      </button>
      {open && (
        <div className="absolute right-0 mt-2 w-80 max-h-96 overflow-y-auto rounded-lg border border-white/10 bg-[#16181f] shadow-xl z-50">
          {unread > 0 && (
            <div className="sticky top-0 bg-[#16181f] border-b border-white/10 px-3 py-2 flex justify-end">
              <button onClick={async () => { await client.post('/notifications/read-all'); load() }}
                className="text-[10px] text-sky-400 hover:text-sky-300">
                Mark all read
              </button>
            </div>
          )}
          {notifications.length === 0 && (
            <div className="p-3 text-xs text-white/50">No notifications yet.</div>
          )}
          {notifications.map((n) => (
            <button key={n.id} onClick={() => markRead(n.id)}
              className={`block w-full text-left p-3 text-xs border-b border-white/5 hover:bg-white/5 ${n.read ? 'text-white/40' : 'text-white/90'}`}>
              {n.message}
              <div className="text-[10px] text-white/30 mt-1">{new Date(n.createdAt).toLocaleString()}</div>
            </button>
          ))}
        </div>
      )}
    </div>
  )
}
