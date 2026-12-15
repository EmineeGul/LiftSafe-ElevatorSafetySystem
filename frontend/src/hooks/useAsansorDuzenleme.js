import { useEffect, useMemo, useState } from 'react'
import useAsansorFormu from './useAsansorFormu.js'
import { asansorBolumleri } from '../utils/asansorFormAlanlari.js'
import { apiAlani, apiHatalariniEsle, formDegerleri } from '../utils/asansorFormDogrulama.js'

const alanlar = asansorBolumleri.flatMap(bolum => bolum.alanlar.map(alan => ({
  ...alan, grup: bolum.id, anahtar: apiAlani(alan.id),
})))
alanlar.push({ id: 'teknik-notlar', anahtar: 'teknikNotlar', ad: 'Teknik Notlar' })

function formaCevir(detay) {
  const form = { fotograflar: [], belgeler: [], teknikNotlar: detay.bilgiler.teknikNotlar ?? '' }
  for (const { id, alanlar } of asansorBolumleri) {
    form[id] = Object.fromEntries(alanlar.map(alan => [alan.id, String(detay.bilgiler[apiAlani(alan.id)] ?? '')]))
  }
  form.bakimDenetimBilgileri['teknik-personel'] = String(detay.teknisyenId ?? (detay.bilgiler.teknikPersonel ? 'eski' : ''))
  return form
}

// API ile aynı normalleştirmeyi uygula. Örneğin 1 ve 1.00 aynı teknik değerdir.
function karsilastir(ilk, guncel, personel, gecersiz) {
  function goster(alan, deger) {
    if (alan === 'teknikPersonel') return personel.find(p => String(p.id) === deger)?.ad ?? '—'
    return deger ?? '—'
  }
  return alanlar.flatMap(({ anahtar, ad, grup, id }) => {
    const once = ilk[anahtar]
    const sonra = guncel[anahtar]
    if (once === sonra && !gecersiz.has(id)) return []
    return [{ id, ad, grup, once: goster(anahtar, once),
      sonra: gecersiz.has(id) ? 'Geçersiz değer' : goster(anahtar, sonra) }]
  })
}

export default function useAsansorDuzenleme({ api, id, detay, teknisyenler, degisiklik, islemSuruyor, tamamlandi }) {
  const ilkForm = useMemo(() => formaCevir(detay), [detay])
  const ortak = useAsansorFormu(ilkForm)
  const [mesaj, bildir] = useState('')
  const [kaydediliyor, ayarla] = useState(false)
  const [dosyaIslemi, dosyaAyarla] = useState(false)
  const personel = [...teknisyenler]
  if (detay.bilgiler.teknikPersonel && !personel.some(p => p.id === detay.teknisyenId)) {
    personel.unshift({ id: detay.teknisyenId ?? 'eski', ad: detay.bilgiler.teknikPersonel + ' (mevcut kayıt)', pasif: true })
  }

  const ilk = useMemo(() => formDegerleri(ilkForm), [ilkForm])
  const guncel = formDegerleri(ortak.form)
  guncel.kod = guncel.kod?.toUpperCase() || null
  const farklar = karsilastir(ilk, guncel, personel, ortak.gecersizGirdiler)
  const degisti = farklar.length > 0
  const bekliyor = kaydediliyor || dosyaIslemi
  useEffect(() => {
    degisiklik.current = degisti ? 'form' : null
    function uyar(olay) {
      olay.preventDefault()
      olay.returnValue = ''
    }
    if (degisti || bekliyor) window.addEventListener('beforeunload', uyar)
    return () => {
      degisiklik.current = null
      window.removeEventListener('beforeunload', uyar)
    }
  }, [degisiklik, degisti, bekliyor])

  function kilitle(durum) {
    islemSuruyor.current = durum
    dosyaAyarla(durum)
  }

  async function kaydet(olay) {
    olay.preventDefault()
    const form = olay.currentTarget
    if (islemSuruyor.current || !ortak.dogrula(form) || !degisti) return
    const { sonBakim, sonDenetim, teknikPersonel, ...bilgiler } = guncel
    const atamaDegisti = teknikPersonel !== ilk.teknikPersonel
    islemSuruyor.current = true
    ayarla(true)
    bildir('')
    try {
      const sonuc = await api.guncelle(id, {
        ...bilgiler, surum: detay.surum,
        teknisyenId: atamaDegisti && teknikPersonel ? Number(teknikPersonel) : null,
        personeliKaldir: !teknikPersonel && Boolean(ilk.teknikPersonel),
      })
      degisiklik.current = null
      tamamlandi(sonuc.surum === detay.surum ? 'Kayıtta değişiklik yok.' : 'Asansör bilgileri güncellendi.')
    } catch (hata) {
      const alanHatalari = apiHatalariniEsle(hata.alanlar ?? {})
      ortak.sunucuHatalariniAyarla(alanHatalari)
      bildir(hata.message)
      // Alanlar istek tamamlandığında yeniden etkinleştikten sonra hataya odaklan.
      requestAnimationFrame(() => Array.from(form.elements).find(alan => alanHatalari[alan.name])?.focus())
    } finally {
      islemSuruyor.current = false
      ayarla(false)
    }
  }
  return { ...ortak, farklar, personel, kaydet, mesaj, kaydediliyor, bekliyor, kilitle }
}
