import { useRef, useState } from 'react'
import { girisYap } from '../../services/KimlikDogrulamaServisi.js'

export default function GirisFormu({ girisBasarili }) {
  const [eposta, epostaAyarla] = useState('')
  const [parola, parolaAyarla] = useState('')
  const [minimum, sinirSec] = useState(12)
  const [degisim, degisimSec] = useState(false)
  const [parolaGorunur, parolaGorunurAyarla] = useState(false)
  const [beniHatirla, beniHatirlaAyarla] = useState(false)
  const [hatalar, hatalariAyarla] = useState({})
  const [bilgi, bilgiAyarla] = useState('')
  const [yukleniyor, yukleniyorAyarla] = useState(false)
  const [girisHatasi, girisHatasiAyarla] = useState('')
  const istekSuruyor = useRef(false)

  // Enter ve buton ayni form olayini tetikler. Tarayici e-posta bicimini kontrol eder.
  async function formuGonder(olay) {
    olay.preventDefault()
    if (istekSuruyor.current) return
    const form = olay.currentTarget
    const yeniHatalar = {}
    girisHatasiAyarla('')

    if (!eposta.trim()) {
      yeniHatalar.eposta = 'E-posta adresinizi girin.'
    } else if (form.elements.eposta.validity.typeMismatch) {
      yeniHatalar.eposta = 'Geçerli bir e-posta adresi girin.'
    }

    if (!parola.trim()) {
      yeniHatalar.parola = 'Şifrenizi girin.'
    }

    hatalariAyarla(yeniHatalar)
    const ilkHataliAlan = Object.keys(yeniHatalar)[0]

    if (ilkHataliAlan) {
      bilgiAyarla('')
      form.elements[ilkHataliAlan].focus()
      return
    }

    // Ref, React dugmeyi devre disi birakmadan once gelen ikinci gonderimi de engeller.
    istekSuruyor.current = true
    yukleniyorAyarla(true)
    bilgiAyarla('')
    try {
      const oturum = await girisYap(eposta.trim(), parola, degisim ? {
        yeniParola: form.elements.yeniParola.value, tekrar: form.elements.tekrar.value,
      } : undefined)
      if (oturum.degisim) {
        if (degisim) girisHatasiAyarla('Yeni şifreler eşleşmeli ve geçici şifreden farklı olmalıdır. Uzunluk sınırını kontrol edin.')
        sinirSec(oturum.minimum || 12)
        degisimSec(true)
        return
      }
      girisBasarili(oturum)
    } catch (hata) {
      girisHatasiAyarla(hata.message)
    } finally {
      istekSuruyor.current = false
      yukleniyorAyarla(false)
    }
  }

  // Alan duzenlendiginde eski dogrulama mesajini temizle.
  function alanHatasiniTemizle(alan) {
    if (alan === 'eposta') degisimSec(false)
    hatalariAyarla(oncekiHatalar => ({ ...oncekiHatalar, [alan]: undefined }))
    bilgiAyarla('')
    girisHatasiAyarla('')
  }

  return (
    <form id="giris-formu" className="giris-formu" noValidate onSubmit={formuGonder} aria-busy={yukleniyor}>
      <div className="giris-alani">
        <label htmlFor="giris-eposta">E-posta Adresi</label>
        <div className="giris-kontrol">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
            <rect x="3" y="5" width="18" height="14" rx="2" />
            <path d="m3 7 9 6 9-6" />
          </svg>
          <input
            id="giris-eposta"
            name="eposta"
            type="email"
            autoComplete="username"
            placeholder="E-posta adresinizi giriniz"
            required
            value={eposta}
            onChange={olay => {
              epostaAyarla(olay.target.value)
              alanHatasiniTemizle('eposta')
            }}
            aria-invalid={Boolean(hatalar.eposta)}
            aria-describedby={hatalar.eposta ? 'giris-eposta-hata' : undefined}
          />
        </div>
        {hatalar.eposta && <p id="giris-eposta-hata" className="giris-hata" role="alert">{hatalar.eposta}</p>}
      </div>
      <div className="giris-alani">
        <label htmlFor="giris-parola">Şifre</label>
        <div className="giris-kontrol giris-parola-kontrolu">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
            <rect x="5" y="10" width="14" height="11" rx="2" />
            <path d="M8 10V7a4 4 0 0 1 8 0v3m-4 4v3" />
          </svg>
          <input
            id="giris-parola"
            name="parola"
            type={parolaGorunur ? 'text' : 'password'}
            autoComplete="current-password"
            placeholder="Şifrenizi giriniz"
            required
            value={parola}
            onChange={olay => {
              parolaAyarla(olay.target.value)
              alanHatasiniTemizle('parola')
            }}
            aria-invalid={Boolean(hatalar.parola)}
            aria-describedby={hatalar.parola ? 'giris-parola-hata' : undefined}
          />
          <button
            id="giris-parola-gorunurlugu"
            className="giris-parola-dugmesi"
            type="button"
            aria-controls="giris-parola"
            aria-label={parolaGorunur ? 'Şifreyi gizle' : 'Şifreyi göster'}
            onClick={() => parolaGorunurAyarla(gorunur => !gorunur)}
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" aria-hidden="true">
              <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6-10-6-10-6Z" />
              <circle cx="12" cy="12" r="2.5" />
              {parolaGorunur && <path d="m3 3 18 18" />}
            </svg>
          </button>
        </div>
        {hatalar.parola && <p id="giris-parola-hata" className="giris-hata" role="alert">{hatalar.parola}</p>}
      </div>
      {degisim && <>
        <p role="status">İlk girişte şifrenizi değiştirin. En az {minimum} karakter, en fazla 72 bayt kullanın.</p>
        {['yeniParola', 'tekrar'].map(ad => <div className="giris-alani" key={ad}>
          <label htmlFor={ad}>{ad === 'tekrar' ? 'Yeni şifre tekrarı' : 'Yeni şifre'}</label>
          <div className="giris-kontrol"><input type="password" id={ad} name={ad}
            autoComplete="new-password" required minLength={minimum} /></div>
        </div>)}
      </>}
      <div className="giris-secenekleri">
        <label htmlFor="giris-beni-hatirla">
          <input
            id="giris-beni-hatirla"
            name="beniHatirla"
            type="checkbox"
            checked={beniHatirla}
            onChange={olay => beniHatirlaAyarla(olay.target.checked)}
          />
          Beni hatırla
        </label>
        <button
          id="giris-sifremi-unuttum"
          className="giris-yardim"
          type="button"
          onClick={() => bilgiAyarla('Şifre sıfırlama henüz kullanılamıyor.')}
        >
          Şifremi unuttum
        </button>
      </div>
      <button id="giris-gonder" className="giris-gonder" type="submit" disabled={yukleniyor}>
        {yukleniyor ? 'Giriş yapılıyor…' : degisim ? 'Şifreyi Değiştir ve Giriş Yap' : 'Giriş Yap'}
      </button>
      {girisHatasi && <p id="giris-istek-hatasi" className="giris-hata" role="alert">{girisHatasi}</p>}
      <p id="giris-bilgi" className="giris-bilgi" role="status">{bilgi}</p>
    </form>
  )
}
