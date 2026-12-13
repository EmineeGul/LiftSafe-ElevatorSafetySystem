import { bakimDurumuBul } from './asansorKayitlari.js'

const binalar = [
  ['Vadi Plaza', 'Yeşilyurt', 'İnönü Caddesi', 'Otis', 'Gen2', 'Elektrikli', 630, 8],
  ['Merkez Sitesi A Blok', 'Battalgazi', 'Fırat Caddesi', 'Schindler', '3300', 'Elektrikli', 800, 10],
  ['Atlas İş Merkezi', 'Yeşilyurt', 'Turgut Özal Bulvarı', 'KONE', 'MonoSpace', 'Elektrikli', 1000, 13],
  ['Park Rezidans', 'Yeşilyurt', 'Bostanbaşı Caddesi', 'Kleemann', 'Atlas Basic', 'Hidrolik', 450, 6],
  ['Kuzey Kule', 'Battalgazi', 'Atatürk Caddesi', 'Thyssenkrupp', 'Synergy', 'Elektrikli', 1250, 16],
  ['Teknopark B Blok', 'Battalgazi', 'Üniversite Caddesi', 'Otis', 'Gen2 Premier', 'Elektrikli', 800, 10],
  ['Pınar Konutları', 'Yeşilyurt', 'Pınar Sokak', 'Wittur', 'Hydra', 'Hidrolik', 630, 8],
  ['Marmara Tıp Merkezi', 'Battalgazi', 'Sağlık Caddesi', 'KONE', 'MiniSpace', 'Elektrikli', 1600, 21],
  ['Doğu Ticaret Merkezi', 'Yeşilyurt', 'Ticaret Caddesi', 'Schindler', '5500', 'Elektrikli', 1000, 13],
]

const kosulluKayitlar = new Set([2, 7, 10, 13, 14, 24, 32])
const uygunsuzKayitlar = new Set([3, 8, 12])
const gecikenBakimlar = new Map([[2, -1], [7, -7], [8, -12], [24, -3]])
const yaklasanBakimlar = [3, 5, 10, 11, 15, 16, 17, 18, 19, 21, 27, 41]

// API bağlantısına kadar her kod için bağımsız bir örnek kayıt üretir.
// Örnek tarihleri bugüne göre kurarak iki ekrandaki bakım sayaçlarını tutarlı tutar.
export function ornekAsansorleriGetir(bugun = new Date()) {
  function tarihOlustur(gunFarki) {
    return new Date(bugun.getFullYear(), bugun.getMonth(), bugun.getDate() + gunFarki)
  }

  return Array.from({ length: 48 }, (_, sira) => {
    const numara = sira + 1
    const binaSirasi = numara === 12 ? 0 : numara === 24 ? 1 : numara === 31 ? 2 : sira % binalar.length
    const [bina, ilce, cadde, marka, model, tur, kapasite, kisiSayisi] = binalar[binaSirasi]
    const il = 'Malatya'
    const yaklasanSira = yaklasanBakimlar.indexOf(numara)
    const varsayilanGun = yaklasanSira < 0 ? 16 + numara % 14 : 1 + yaklasanSira % 7
    const gunFarki = gecikenBakimlar.get(numara) ?? varsayilanGun
    const sonrakiBakim = tarihOlustur(gunFarki)

    return {
      kod: `LS-${String(numara).padStart(4, '0')}`,
      bina, il, ilce, marka, model, tur, kapasite, kisiSayisi,
      konum: `${il} / ${ilce}`,
      adres: `${cadde} No: ${binaSirasi + 10}, ${ilce} / ${il}`,
      sonBakim: tarihOlustur(gunFarki - 30),
      sonrakiBakim,
      bakimDurumu: bakimDurumuBul(sonrakiBakim, bugun),
      uygunluk: kosulluKayitlar.has(numara) ? 'kosullu' : uygunsuzKayitlar.has(numara) ? 'uygunsuz' : 'uygun',
      kayitDurumu: numara % 9 === 0 ? 'Pasif' : 'Aktif',
    }
  })
}
