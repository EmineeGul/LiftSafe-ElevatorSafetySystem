import { useEffect, useRef, useState } from 'react'
import { useVeri } from './useBakimListeleme.js'

export const dakika = saat => saat ? Number(saat.slice(0,2))*60 + Number(saat.slice(3,5)) : NaN
export const gun = tarih => tarih?.split('-').reverse().join('.') || '—'
export const saat = new Intl.DateTimeFormat('sv-SE',{ timeZone:'Europe/Istanbul', dateStyle:'short', timeStyle:'medium' })
const ilk = { baslik:'', tur:'', oncelik:'NORMAL', tarih:'', baslangic:'', bitis:'', talimat:'', belgeler:[] }

export function zamanHatalari(p) {
  const [bugun, simdi] = saat.format(new Date()).split(' ')
  const hata = {}
  if (!p.tarih || p.tarih < bugun || p.tarih.length !== 10) hata.tarih = 'Bugün veya ileri bir tarih seçin.'
  if (!p.baslangic || (p.tarih === bugun && p.baslangic + ':00' < simdi)) hata.baslangic = 'Geçerli bir başlangıç saati seçin.'
  if (!p.bitis || p.bitis <= p.baslangic) hata.bitis = 'Aynı gün daha geç bir saat seçin.'
  return hata
}

export function useMusaitlik(api, aralik, bakimId) {
  const [sonuc, yaz] = useState({})
  const [surum, yenile] = useState(0)
  const anahtar = aralik && JSON.stringify(aralik)
  useEffect(() => {
    yaz({})
    if (!anahtar) return
    const iptal = new AbortController()
    const id = setTimeout(() => {
      api('/planlama/musaitlik-kontrolu' + (bakimId ? '?bakimId='+bakimId : ''),iptal.signal,JSON.parse(anahtar))
        .then(veri => { if (!iptal.signal.aborted) yaz({ api, anahtar, veri, surum }) })
        .catch(hata => { if (!iptal.signal.aborted) yaz({ api, anahtar, hata, surum }) })
    },250)
    return () => { clearTimeout(id); iptal.abort() }
  },[api,anahtar,surum,bakimId])
  // Önceki seçimin olumlu yanıtı yeni bir kayda izin vermemeli.
  return { ...(anahtar && sonuc.api===api && sonuc.anahtar===anahtar && sonuc.surum===surum ? sonuc : {}),
    tekrar: () => yenile(n => n+1) }
}

export default function useBakimPlanlama({ personel, api, tamam, degisiklik, islemSuruyor }) {
  const [p, yaz] = useState({ ...ilk, personel })
  const [denendi, dene] = useState(false)
  const [hata, bildir] = useState(null)
  const [kayit, kilitle] = useState(false)
  const [dosyaHata, uyar] = useState('')
  const istek = useRef(null)
  const [, tik] = useState(0)
  const kaynak = useVeri(api,'/planlama/asansorler|/planlama/personeller')
  const [asansorler=[],personeller=[]] = kaynak.veri || []
  const a = asansorler.find(x => x.id===p.asansor)
  const kisi = personeller.find(x => x.id===p.personel)
  const listeler = useVeri(api,a && p.tur && '/planlama/kontrol-listeleri?asansor='+a.id+'&tur='+p.tur)
  const sablonlar = listeler.veri?.[0] || []
  const sablon = sablonlar.find(x => x.id===p.sablon)
  const zaman = zamanHatalari(p)
  const gecerli = !Object.keys(zaman).length
  const kontrol = useMusaitlik(api,gecerli && a && { asansor:a.id, personel:p.personel,
    tarih:p.tarih, baslangic:p.baslangic, bitis:p.bitis })
  const veri = kontrol.veri
  const dolu = veri?.doluPersonel.includes(p.personel)
  const dakikaFarki = dakika(p.bitis)-dakika(p.baslangic)
  const sure = dakikaFarki>0 ? (Math.floor(dakikaFarki/60) ? Math.floor(dakikaFarki/60)+' sa ' : '') + dakikaFarki%60+' dk' : ''
  const bugun = saat.format(new Date()).slice(0,10)

  useEffect(() => {
    const id = setInterval(() => tik(x=>x+1),15000)
    function uyari(e) {
      if (degisiklik.current) { e.preventDefault(); e.returnValue = '' }
    }
    window.addEventListener('beforeunload',uyari)
    return () => {
      clearInterval(id)
      window.removeEventListener('beforeunload',uyari)
      degisiklik.current = null
    }
  },[degisiklik])

  function degistir(alan, deger) {
    degisiklik.current = true
    istek.current = null
    bildir(null)
    yaz(eski => ({ ...eski, [alan]:deger, ...(['asansor','tur'].includes(alan) ? { sablon:undefined } : {}) }))
  }

  const eksik = { ...zaman }
  if (!a) eksik.asansor = 'Asansör seçin.'
  if (!p.baslik.trim()) eksik.baslik = 'Bakım başlığı girin.'
  if (!p.tur) eksik.tur = 'Bakım türü seçin.'
  if (!kisi) eksik.personel = 'Teknisyen seçin.'
  if (!sablon) eksik.sablon = 'Uygun bir kontrol listesi seçin.'
  const hatalar = { ...(denendi ? eksik : {}), ...kontrol.hata?.alanlar, ...hata?.alanlar }
  for (const ad in zaman) if (p[ad]) hatalar[ad] = zaman[ad]
  if (veri?.asansorDolu) hatalar.asansor = 'Asansörde açık görev var. Başka saat veya asansör seçin.'
  if (dolu) hatalar.personel = 'Görev çakışıyor. Başka teknisyen veya saat seçin.'
  if (dosyaHata) hatalar.belgeler = dosyaHata

  async function kaydet(e) {
    e.preventDefault()
    if (islemSuruyor.current) return
    dene(true)
    if (Object.keys(eksik).length || !veri || dolu || veri.asansorDolu || dosyaHata || Object.keys(zamanHatalari(p)).length) {
      bildir(Error('Eksik alanları ve müsaitlik kontrollerini gözden geçirin.'))
      return
    }
    islemSuruyor.current = true
    kilitle(true)
    bildir(null)
    try {
      const { belgeler, ...alanlar } = p
      // Yanıt kaybolursa değişmeyen form aynı kimlikle tekrar gönderilir.
      istek.current ??= crypto.randomUUID()
      const govde = new FormData()
      govde.append('plan',new Blob([JSON.stringify({ ...alanlar, istekId:istek.current,
        kategoriler:belgeler.map(b=>b.kategori) })],{ type:'application/json' }))
      belgeler.forEach(b=>govde.append('belgeler',b.dosya))
      const sonuc = await api('',new AbortController().signal,govde)
      degisiklik.current = null
      tamam(sonuc.id)
    } catch (e) {
      bildir(e.name==='TimeoutError' || e instanceof TypeError ? Error('Sunucu yanıtı alınamadı. Formu değiştirmeden tekrar deneyin.') : e)
      if (e.durum===409) kontrol.tekrar()
    } finally {
      islemSuruyor.current = false
      kilitle(false)
    }
  }

  return { p, degistir, kaynak, asansorler, personeller, a, kisi, listeler, sablonlar, sablon, kontrol,
    veri, dolu, sure, bugun, gecerli, hatalar, kayit, kaydet, hata, uyar, denendi }
}
