import { useRef, useState } from 'react'
import { apiHatalariniEsle, asansorIstegiOlustur } from '../utils/asansorFormDogrulama.js'

export default function useAsansorKaydet({ api, form, dogrula, sunucuHatalariniAyarla, islemSuruyor, kayitOlustu, tamamlandi }) {
  const [kayit, kayitAyarla] = useState(null)
  const [mesaj, mesajAyarla] = useState('')
  const [yukleniyor, yukleniyorAyarla] = useState(false)
  const [yuklemeler, yuklemeleriAyarla] = useState({})
  const [sonucBelirsiz, sonucBelirsizAyarla] = useState(false)
  const bekleyenIstek = useRef(null)

  async function formuGonder(olay) {
    olay.preventDefault()
    if (islemSuruyor.current) return
    const formElemani = olay.currentTarget
    if (!kayit && !bekleyenIstek.current && !dogrula(formElemani)) return

    islemSuruyor.current = true
    yukleniyorAyarla(true)
    mesajAyarla('')
    let guncelKayit = kayit

    try {
      if (!guncelKayit) {
        // Yaniti kaybolan bir POST ayni girdi ve anahtarla tekrar gonderilir.
        bekleyenIstek.current ??= asansorIstegiOlustur(form)
        guncelKayit = (await api.olustur(bekleyenIstek.current)).asansor
        bekleyenIstek.current = null
        sonucBelirsizAyarla(false)
        kayitAyarla(guncelKayit)
        kayitOlustu()
      }

      // Ana fotoğraf önce yüklenir. Tamamlanan yüklemeler yeniden gönderilmez.
      const fotograflar = form.fotograflar.toSorted((ilk, ikinci) =>
        Number(ikinci.id === form.anaFotograf) - Number(ilk.id === form.anaFotograf))
      const gruplar = { fotograflar, belgeler: form.belgeler }
      const guncelYuklemeler = { ...yuklemeler }
      let basarisiz = 0
      for (const [grup, dosyalar] of Object.entries(gruplar)) {
        for (const dosya of dosyalar) {
          if (guncelYuklemeler[dosya.yuklemeId]?.tamamlandi) continue
          const ana = guncelYuklemeler[dosya.yuklemeId]?.ana ?? (dosya.id === form.anaFotograf)
          try {
            await api.dosyaYukle(guncelKayit.id, grup, dosya, ana)
            guncelYuklemeler[dosya.yuklemeId] = { tamamlandi: true }
          } catch (hata) {
            basarisiz += 1
            const belirsiz = !hata.durum || hata.durum >= 500
            guncelYuklemeler[dosya.yuklemeId] = { mesaj: hata.message, belirsiz, ana: belirsiz ? ana : undefined }
            if (hata.durum === 401) return
          }
          yuklemeleriAyarla({ ...guncelYuklemeler })
        }
      }

      if (basarisiz) {
        mesajAyarla(`${guncelKayit.kod} kaydedildi. ${basarisiz} dosyanın yüklemesi tamamlanmadı. Dosyaları kontrol edin ve yeniden deneyin.`)
      } else {
        tamamlandi(guncelKayit)
      }
    } catch (hata) {
      const alanHatalari = apiHatalariniEsle(hata.alanlar ?? {})
      const belirsiz = bekleyenIstek.current && (!hata.durum || hata.durum >= 500)
      if (!belirsiz) bekleyenIstek.current = null
      sonucBelirsizAyarla(Boolean(belirsiz))
      sunucuHatalariniAyarla(alanHatalari)
      mesajAyarla(belirsiz
        ? 'Kayıt işleminin sonucu alınamadı. Aynı isteği güvenle yeniden deneyebilirsiniz.'
        : hata.message)
      const ilkHata = Array.from(formElemani.elements).find(({ id }) => Object.hasOwn(alanHatalari, id))
      requestAnimationFrame(() => ilkHata?.focus())
    } finally {
      islemSuruyor.current = false
      yukleniyorAyarla(false)
    }
  }

  return { formuGonder, kayit, mesaj, sonucBelirsiz, yukleniyor, yuklemeler }
}
