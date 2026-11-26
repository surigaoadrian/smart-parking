import { useCallback, useEffect, useRef, useState } from 'react'
import { api } from '../api'

const POLL_MS = 10_000

// Older versions kept receipts and voids in this browser. Everything now comes from the
// server, so drop those copies (they held other users' plates and staff names).
for (const key of ['smart-parking.payments', 'smart-parking.voids']) {
  try {
    localStorage.removeItem(key)
  } catch {
    // storage blocked (private window): nothing to clean up
  }
}

export function useParkingData() {
  const [slots, setSlots] = useState([])
  const [tickets, setTickets] = useState([])
  // undefined = not loaded yet (or the server is unreachable); null = no lot set up yet.
  const [lot, setLot] = useState(undefined)
  const [online, setOnline] = useState(null)
  // null = the last request for that list failed; the page shows a note instead.
  const [payments, setPayments] = useState(null)
  const [voids, setVoids] = useState(null)

  // Each refresh gets a number; a slow response from an older refresh is ignored so it
  // can't overwrite newer data (e.g. show a just-paid slot as occupied again).
  const latestRequest = useRef(0)

  const refresh = useCallback(async () => {
    const requestId = ++latestRequest.current
    const isLatest = () => requestId === latestRequest.current
    try {
      const [slotList, ticketList] = await Promise.all([api.getSlots(), api.getActiveTickets()])
      if (!isLatest()) return
      setSlots(slotList)
      setTickets(ticketList)
      setOnline(true)

      const lotId = slotList[0]?.parkingLot?.id
      const [lotResult, paymentsResult, voidsResult] = await Promise.allSettled([
        lotId != null ? api.getLot(lotId) : api.getLots().then((lots) => lots[0] ?? null),
        api.getPayments(),
        api.getVoidsToday(),
      ])
      if (!isLatest()) return
      if (lotResult.status === 'fulfilled') setLot(lotResult.value)
      setPayments(paymentsResult.status === 'fulfilled' ? paymentsResult.value : null)
      setVoids(voidsResult.status === 'fulfilled' ? voidsResult.value : null)
    } catch {
      if (isLatest()) setOnline(false)
    }
  }, [])

  useEffect(() => {
    refresh()
    const id = setInterval(refresh, POLL_MS)
    window.addEventListener('focus', refresh)
    return () => {
      clearInterval(id)
      window.removeEventListener('focus', refresh)
    }
  }, [refresh])

  return {
    slots,
    tickets,
    lot,
    setLot,
    online,
    payments: payments ?? [],
    paymentsLoaded: payments != null,
    voids: voids ?? [],
    voidsLoaded: voids != null,
    refresh,
  }
}
