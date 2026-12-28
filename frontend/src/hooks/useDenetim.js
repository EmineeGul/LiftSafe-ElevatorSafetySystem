import { useEffect, useState } from 'react'
import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'

export function useDenetim(token,cikisYap,yol,surum) {
  const [yanit,ata] = useState(null)
  useEffect(()=>{
    if (!yol) return
    const iptal = new AbortController()
    async function oku() {
      try {
        const res = await fetch(apiAdresi+'/api/super-admin/islem-gecmisi'+yol,{
          headers:{Authorization:'Bearer '+token},cache:'no-store',
          signal:AbortSignal.any([iptal.signal,AbortSignal.timeout(25000)])
        })
        if (iptal.signal.aborted) return
        if ([401,403].includes(res.status)) return cikisYap()
        if (!res.ok) throw new Error()
        const veri = await res.json()
        if (!iptal.signal.aborted) ata({yol,surum,veri,token})
      } catch {
        if (!iptal.signal.aborted) ata({yol,surum,token,hata:'Denetim kaydı alınamadı. Filtreleri kontrol edip tekrar deneyin.'})
      }
    }
    oku()
    return ()=>iptal.abort()
  },[token,cikisYap,yol,surum])
  if (!yol) return {}
  if (yanit?.yol!==yol || yanit.surum!==surum || yanit.token!==token) return {hata:'Yükleniyor…'}
  return yanit
}
