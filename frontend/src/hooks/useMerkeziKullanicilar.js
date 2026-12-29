import { useCallback, useEffect, useState } from 'react'
import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'

export function useMerkeziIstek(token, cikisYap) {
  return useCallback(async (yol, filtre, signal) => {
    const dosya = yol.startsWith('/aktar/') || yol.includes('/belgeler/')
    const kayit = filtre instanceof FormData
    const sure = AbortSignal.timeout(dosya || kayit ? 120000 : 20000)
    const yanit = await fetch(apiAdresi+'/api/super-admin/kullanicilar'+yol,{
      method: filtre ? 'POST' : 'GET', body: kayit ? filtre : filtre ? JSON.stringify(filtre) : undefined,
      headers: {Authorization:'Bearer '+token,...(filtre && !kayit && {'Content-Type':'application/json'})},
      cache:'no-store', signal:signal ? AbortSignal.any([signal,sure]) : sure
    })
    const yazma=kayit || yol.endsWith('/islem')
    if (yanit.status===401 || (!yazma && yanit.status===403)) cikisYap()
    if (!yanit.ok && yazma) {
      const hata = await yanit.json().catch(()=>null)
      throw new Error(hata?.mesaj || (yanit.status===403 ? 'Yetki veya yeniden doğrulama başarısız.' : 'Kayıt tamamlanamadı. Alanları kontrol edin.'))
    }
    if (!yanit.ok) throw new Error(({400:'Filtreleri ve tarih aralığını kontrol edin.',
      404:'Kayıt bulunamadı.'})[yanit.status] ?? 'Veri alınamadı.')
    return dosya || yol.endsWith('/fotograf') ? yanit.blob() : yanit.json()
  },[token,cikisYap])
}

// Yeni filtre önceki yanıtın yerine geçer. Eski sonuçla dışa aktarım yapılmaz.
export function useMerkeziVeri(istek, yol, filtre, surum) {
  const [sonuc, ata] = useState({})
  useEffect(()=>{
    if (!yol) return
    const iptal = new AbortController()
    const guncelle = veri => {
      if (!iptal.signal.aborted) ata({yol,filtre,surum,...veri})
    }
    const zaman = setTimeout(()=>{
      istek(yol,filtre,iptal.signal).then(veri=>guncelle({veri})).catch(e=>
        guncelle({hata:e.name==='Error'?e.message:'Bağlantı kurulamadı. Lütfen tekrar deneyin.'}))
    },filtre?.ara || yol==='/onizleme' ? 300 : 0)
    return ()=>{clearTimeout(zaman);iptal.abort()}
  },[istek,yol,filtre,surum])
  return sonuc.yol===yol && sonuc.filtre===filtre && sonuc.surum===surum ? sonuc : {bekle:true}
}
