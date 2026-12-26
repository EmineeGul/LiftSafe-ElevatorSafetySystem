import { apiAdresi } from './KimlikDogrulamaServisi.js'

export async function profilIstegi(token, method, veri, signal) {
  const fotograf = method === 'POST' || method === 'DELETE'
  return istek(token, method, veri, signal, fotograf ? '/fotograf' : '')
}

export function guvenlikOzeti(token, signal) {
  return istek(token, 'GET', null, signal, '/guvenlik')
}

async function istek(token, method, veri, signal, yol) {
  const headers = { Authorization: 'Bearer ' + token }
  let body
  if (method === 'PUT') {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(veri)
  } else if (method === 'POST') {
    body = new FormData()
    body.append('dosya', veri)
  }
  const yanit = await fetch(apiAdresi + '/api/profil' + yol, {
    method, headers, body, signal: signal ?? AbortSignal.timeout(30000),
  }).catch(() => { throw new Error('Profil servisine ulaşılamadı.') })
  const sonuc = await yanit.json().catch(() => null)
  if (!yanit.ok || !sonuc) {
    throw Object.assign(new Error(sonuc?.mesaj || 'Profil işlemi tamamlanamadı.'), { alanlar: sonuc?.alanlar })
  }
  return sonuc
}
