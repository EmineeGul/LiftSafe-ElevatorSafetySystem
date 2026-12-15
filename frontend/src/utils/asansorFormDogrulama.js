import { asansorBolumleri, dosyaKurallari } from './asansorFormAlanlari.js'

const takvimBicimi = new Intl.DateTimeFormat('sv-SE', {
  timeZone: 'Europe/Istanbul', year: 'numeric', month: '2-digit', day: '2-digit',
})

export function bugununTarihi(bugun = new Date()) {
  const parcalar = Object.fromEntries(takvimBicimi.formatToParts(bugun).map(({ type, value }) => [type, value]))
  return `${parcalar.year}-${parcalar.month}-${parcalar.day}`
}

export function dosyaHatasi(dosya, grup) {
  const { formatlar, boyut } = dosyaKurallari[grup]
  const uzanti = dosya.name.includes('.') ? dosya.name.split('.').at(-1).toLowerCase() : ''
  if (!Object.hasOwn(formatlar, uzanti) || (dosya.type && dosya.type !== formatlar[uzanti])) {
    return `${dosya.name}: Desteklenmeyen dosya biçimi.`
  }
  if (!dosya.size) return `${dosya.name}: Boş dosya yüklenemez.`
  if (dosya.size > boyut * 1024 ** 2) return `${dosya.name}: Dosya en fazla ${boyut} MB olabilir.`
  return ''
}

export function asansorFormunuDogrula(form, gecersizGirdiler) {
  const hatalar = {}
  const bugun = bugununTarihi()
  for (const { id: grup, alanlar } of asansorBolumleri) {
    for (const { id, ad, zorunlu, tur, min = 0, adim } of alanlar) {
      const deger = form[grup][id]?.trim() ?? ''
      if (gecersizGirdiler.has(id)) {
        hatalar[id] = 'Geçerli bir değer girin.'
      } else if (zorunlu && !deger) {
        hatalar[id] = `${ad} zorunludur.`
      } else if (tur === 'number' && deger) {
        const sayi = Number(deger)
        if (!Number.isFinite(sayi) || sayi < min || (adim !== 'any' && !Number.isSafeInteger(sayi))) {
          hatalar[id] = adim === 'any' ? 'Sıfır veya daha büyük bir sayı girin.' : 'Pozitif bir tam sayı girin.'
        } else if (adim === 'any' && (sayi >= 10 ** 10 || Number(sayi.toFixed(6)) !== sayi)) {
          hatalar[id] = 'En fazla 10 tam ve 6 ondalık basamak girin.'
        } else if (adim !== 'any' && sayi > 2_147_483_647) {
          hatalar[id] = 'En fazla 2.147.483.647 değerini girin.'
        }
      }
    }
  }

  const genel = form.genelBilgiler
  const bakim = form.bakimDenetimBilgileri
  if (Number(genel['uretim-yili']) > Number(bugun.slice(0, 4))) hatalar['uretim-yili'] = 'Üretim yılı gelecekte olamaz.'

  for (const alan of ['son-bakim', 'son-denetim']) {
    if (bakim[alan] > bugun) hatalar[alan] = 'Bu tarih gelecekte olamaz.'
  }
  for (const [grup, once, sonra, mesaj] of [
    [genel, 'montaj-tarihi', 'hizmete-baslama', 'Hizmete başlama tarihi montaj tarihinden önce olamaz.'],
    [bakim, 'son-bakim', 'sonraki-bakim', 'Planlanan bakım tarihi son bakım tarihinden önce olamaz.'],
    [bakim, 'son-denetim', 'sonraki-denetim', 'Planlanan denetim tarihi son denetim tarihinden önce olamaz.'],
  ]) {
    if (grup[once] && grup[sonra] && grup[sonra] < grup[once]) hatalar[sonra] = mesaj
  }

  for (const grup of Object.keys(dosyaKurallari)) {
    const { adet } = dosyaKurallari[grup]
    const hata = form[grup].map(({ dosya }) => dosyaHatasi(dosya, grup)).find(Boolean)
    if (hata) hatalar[grup] = hata
    if (form[grup].length > adet) {
      hatalar[grup] = `En fazla ${adet} ${grup === 'fotograflar' ? 'fotoğraf' : 'belge'} ekleyebilirsiniz.`
    }
  }
  return hatalar
}

const apiAlanIstisnalari = {
  'asansor-kodu': 'kod',
  'asansor-adi': 'ad',
  'bina-adi': 'bina',
  'acik-adres': 'adres',
  'tahrik-turu': 'tur',
  'tasima-kapasitesi': 'kapasite',
  'kisi-kapasitesi': 'kisiSayisi',
}

export const apiAlani = (id) => apiAlanIstisnalari[id] ?? id.replace(/-([a-z])/g, (_, harf) => harf.toUpperCase())

// Form gruplari ekranda kalir. API duz alanlar ve ayri multipart istekleri alir.
export function asansorIstegiOlustur(form) {
  return { ...formDegerleri(form), istekId: crypto.randomUUID() }
}

export function formDegerleri(form) {
  const alanlar = asansorBolumleri.flatMap(({ id, alanlar }) => alanlar.map(({ id: alan, tur }) => {
    const deger = form[id][alan]?.trim() || null
    return [apiAlani(alan), tur === 'number' && deger !== null ? Number(deger) : deger]
  }))
  return { ...Object.fromEntries(alanlar), teknikNotlar: form.teknikNotlar.trim() }
}

export function apiHatalariniEsle(alanlar) {
  const formAlanlari = [...asansorBolumleri.flatMap((bolum) => bolum.alanlar.map(({ id }) => id)), 'teknik-notlar']
  return Object.fromEntries(formAlanlari.filter((id) => Object.hasOwn(alanlar, apiAlani(id)))
    .map((id) => [id, alanlar[apiAlani(id)]]))
}
