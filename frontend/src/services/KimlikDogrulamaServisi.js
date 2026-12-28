export const apiAdresi = (import.meta.env.VITE_LIFTSAFE_API_URL || 'http://localhost:8085').replace(/\/+$/, '')

// Kimlik bilgileri yalnizca istek govdesinde gonderilir.
export async function girisYap(eposta, parola, degisim) {
  let yanit
  try {
    yanit = await fetch(`${apiAdresi}/api/auth/giris`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ eposta, parola, ...degisim }),
      signal: AbortSignal.timeout(10_000),
    })
  } catch {
    throw new Error('Giriş servisine ulaşılamadı. Lütfen tekrar deneyin.')
  }

  if (yanit.status === 409) {
    const bilgi = await yanit.json().catch(() => null)
    return { degisim: true, minimum: Number(bilgi?.minimum) || 12 }
  }
  if (yanit.status === 401) {
    throw new Error('E-posta veya şifre hatalı.')
  }
  if (yanit.status === 403) {
    throw new Error('Bu işlem için erişim izniniz yok.')
  }
  if (!yanit.ok) {
    throw new Error('Giriş işlemi tamamlanamadı. Lütfen tekrar deneyin.')
  }

  const oturum = await yanit.json().catch(() => null)
  if (!oturum?.token || !oturum.kullanici) {
    throw new Error('Giriş servisinden beklenen yanıt alınamadı.')
  }
  return oturum
}
