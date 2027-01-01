import { apiAdresi } from './KimlikDogrulamaServisi.js'

export class AsansorIstekHatasi extends Error {
  constructor(mesaj, durum, alanlar = {}) {
    super(mesaj)
    this.durum = durum
    this.alanlar = alanlar
  }
}

// Tum asansor istekleri mevcut oturumun Bearer tokenini kullanir.
export function asansorServisiOlustur(token, oturumuKapat) {
  async function istek(yol, { method = 'GET', body, signal, dosyaIcerigi = false } = {}) {
    const basliklar = { Authorization: `Bearer ${token}` }
    if (body && !(body instanceof FormData)) basliklar['Content-Type'] = 'application/json'
    const zamanAsimi = AbortSignal.timeout(25_000)
    let yanit
    try {
      yanit = await fetch(`${apiAdresi}/api/asansorler${yol}`, {
        method, headers: basliklar, body: basliklar['Content-Type'] ? JSON.stringify(body) : body,
        signal: signal ? AbortSignal.any([signal, zamanAsimi]) : zamanAsimi,
      })
    } catch (hata) {
      if (signal?.aborted) throw hata
      throw new AsansorIstekHatasi('Asansör servisine ulaşılamadı. Lütfen tekrar deneyin.')
    }

    if (!yanit.ok) {
      if (yanit.status === 401) oturumuKapat()
      const hata = await yanit.json().catch(() => ({}))
      const varsayilan = {
        401: 'Oturumunuz sona erdi. Yeniden giriş yapın.',
        403: 'Bu işlem için yetkiniz yok.',
        404: 'İstenen kayıt bulunamadı.',
        409: 'Kayıt mevcut verilerle çakışıyor.',
        413: 'Dosya yükleme boyutu sınırı aşıldı.',
        415: 'Dosya türü desteklenmiyor.',
      }
      throw new AsansorIstekHatasi(hata.mesaj || varsayilan[yanit.status] || 'Asansör işlemi tamamlanamadı.',
        yanit.status, hata.alanlar)
    }
    if (yanit.status === 204) return
    return dosyaIcerigi ? yanit.blob() : yanit.json()
  }

  function dosyaYukle(id, grup, kayit, ana) {
    const veri = new FormData()
    veri.append('dosya', kayit.dosya)
    veri.append('yuklemeId', kayit.yuklemeId)
    if (grup === 'fotograflar') veri.append('ana', String(ana))
    else veri.append('belgeTuru', kayit.tur)
    return istek(`/${id}/${grup}`, { method: 'POST', body: veri })
  }

  return {
    arsivle: (id, body) => istek(`/${id}/arsivle`, { method: 'PATCH', body }),
    geriYukle: (id, body) => istek(`/${id}/geri-yukle`, { method: 'PATCH', body }),
    kaliciSil: (id, body) => istek(`/${id}`, { method: 'DELETE', body }),
    silmeUygunlugu: id => istek(`/${id}/silme-uygunlugu`),
    arsiv: (sorgu, signal) => {
      const params = new URLSearchParams(Object.entries(sorgu).filter(([, v]) => v !== ''))
      return istek(`/arsiv?${params}`, { signal })
    },
    olustur: (body) => istek('', { method: 'POST', body }),
    listele: (sorgu, signal) => {
      const parametreler = new URLSearchParams(Object.entries(sorgu).filter(([, deger]) => deger !== '' && deger != null))
      return istek(`?${parametreler}`, { signal })
    },
    guncelle: (id, body) => istek(`/${id}`, { method: 'PUT', body }),
    teknisyenler: (signal) => istek('/teknisyenler', { signal }),
    detay: (id, signal) => istek(`/${id}`, { signal }),
    uygunluk: (id, signal) => istek(`/${id}/uygunluk`, { signal }),
    uygunluguOnayla: (id, body) => istek(`/${id}/uygunluk`, { method: 'POST', body }),
    istatistikler: (signal) => istek('/istatistikler', { signal }),
    dosyaYukle,
    anaYap: (id, dosyaId) => istek(`/${id}/fotograflar/${dosyaId}/ana`, { method: 'PUT' }),
    sil: (id, grup, dosyaId) => istek(`/${id}/${grup}/${dosyaId}`, { method: 'DELETE' }),
    gecmis: (id, filtre, signal) => istek(`/${id}/islem-gecmisi?${new URLSearchParams(filtre)}`, { signal }),
    dosyalariListele: (id, grup, signal) => istek(`/${id}/${grup}`, { signal }),
    dosyaIcerigi: (id, grup, dosyaId, signal) => istek(`/${id}/${grup}/${dosyaId}/icerik`, { dosyaIcerigi: true, signal }),
  }
}
