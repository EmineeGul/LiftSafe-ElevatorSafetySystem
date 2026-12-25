import { useEffect, useRef, useState } from 'react'

export default function DisaAktar({ api, model, dosyaAdi }) {
  const [mesaj, bildir] = useState('')
  const [bekle, beklet] = useState(false)
  const istek = useRef(null)
  useEffect(() => {
    bildir('')
    beklet(false)
    return () => istek.current?.abort()
  }, [api, model.yollar])

  async function indir(bicim) {
    if (!bicim || bekle) return
    const kontrol = new AbortController()
    istek.current = kontrol
    beklet(true)
    bildir('')
    try {
      const dosya = await api('/disa-aktar' + model.yollar + '&bicim=' + bicim, kontrol.signal)
      if (kontrol.signal.aborted) return
      const a = document.createElement('a')
      a.href = URL.createObjectURL(dosya)
      a.download = dosyaAdi + '.' + bicim
      a.click()
      setTimeout(() => URL.revokeObjectURL(a.href), 30000)
    } catch (e) {
      if (!kontrol.signal.aborted) bildir(e instanceof TypeError ? 'Dosya indirilemedi.' : e.message)
    } finally {
      if (!kontrol.signal.aborted) beklet(false)
    }
  }
  return <section className="ariza-aktar">
    <select aria-label="Dışa Aktar" disabled={bekle || !model.liste?.toplam} value="" onChange={e => indir(e.target.value)}>
      <option value="" disabled>{bekle ? 'Hazırlanıyor…' : model.liste?.toplam === 0 ? 'Aktarılacak kayıt yok' : '⇩ Dışa Aktar'}</option>
      <option value="xlsx">Excel (.xlsx)</option><option value="csv">CSV</option><option value="pdf">PDF</option>
    </select>
    {mesaj && <small role="alert">{mesaj}</small>}
  </section>
}

