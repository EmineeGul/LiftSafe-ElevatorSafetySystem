export function parolaUret() {
  const alfabe = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!#$%&*+-'
  let sonuc
  do {
    sonuc = Array.from(crypto.getRandomValues(new Uint8Array(20)), n => alfabe[n % alfabe.length]).join('')
  } while (!kurallar(sonuc).every(([, uygun]) => uygun))
  return sonuc
}

export function kurallar(p, minimum = 12) {
  return [['En az '+minimum+' karakter', p.length >= minimum], ['Büyük ve küçük harf', /[A-Z]/.test(p) && /[a-z]/.test(p)],
    ['Rakam', /\d/.test(p)], ['Özel karakter', /[^\p{L}\d\s]/u.test(p)]]
}

