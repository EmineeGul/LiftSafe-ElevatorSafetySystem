import { useCallback, useEffect, useRef, useState } from 'react'
import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'

export function usePlatformAyarlari(token, cikisYap) {
  const [panel, ata] = useState(null)
  const [taslak, yaz] = useState({})
  const [onay, dogrulandi] = useState(false)
  const [bekle, beklet] = useState(true)
  const [mesaj, bildir] = useState('')
  const [gerekce, sec] = useState('')
  const [cakisma, kilitle] = useState(false)
  const parola = useRef(null)
  const istek = useCallback(async (method, body, signal) => {
    const url = apiAdresi + '/api/super-admin/sistem-ayarlari' + (method==='POST'?'/dogrula':'')
    const res = await fetch(url, {
      method, cache:'no-store', headers:{ Authorization:'Bearer '+token, ...(body && {'Content-Type':'application/json'}) },
      signal:signal ? AbortSignal.any([signal,AbortSignal.timeout(15000)]) : AbortSignal.timeout(15000),
      body:body && JSON.stringify(body)
    }).catch(() => { throw new Error('Ayar servisine ulaşılamadı. Güncel sürümü yükleyin.') })
    if (res.status===401 || (res.status===403 && method!=='PUT')) cikisYap()
    const veri = await res.json().catch(() => null)
    if (res.status===409) kilitle(true)
    if (!res.ok || !veri) throw new Error(veri?.mesaj || 'İşlem gerçekleştirilemedi.')
    return veri
  },[token,cikisYap])

  function sifirla(veri) {
    ata(veri)
    const { ek, ...temel } = veri.kayit.ayar
    yaz({ ...temel, ...ek })
    dogrulandi(false)
    kilitle(false)
    sec('')
    if (parola.current) parola.current.value=''
  }

  const yukle = useCallback(async signal => {
    beklet(true)
    bildir('')
    try {
      const veri=await istek('GET',undefined,signal)
      if (!signal?.aborted) sifirla(veri)
    } catch (e) {
      if (!signal?.aborted) bildir(e.message)
    } finally {
      if (!signal?.aborted) beklet(false)
    }
  },[istek])
  useEffect(() => {
    const iptal=new AbortController()
    yukle(iptal.signal)
    return () => iptal.abort()
  },[yukle])
  function degistir(key,value) {
    yaz(eski => ({...eski,[key]:value}))
    dogrulandi(false)
    bildir('')
    if (parola.current) parola.current.value=''
  }
  async function uygula(kaydet) {
    if (!panel || bekle || cakisma || (kaydet && !onay)) return
    const ayar={...taslak,ek:{}}
    for (const key of Object.keys(panel.kayit.ayar.ek || {})) {
      ayar.ek[key]=taslak[key]
      delete ayar[key]
    }
    const body={ surum:panel.kayit.surum, ayar }
    if (kaydet) {
      if (!gerekce || !parola.current?.value) {
        bildir('Gerekçe seçip yönetici parolanızı girin.')
        document.getElementById('ayar-onay')?.focus()
        return
      }
      if (!window.confirm('Gösterilen değişiklikler tüm şirketler için geçerli olacak ve Audit Log’a yazılacak. Onaylıyor musunuz?')) return
      body.onay=true
      body.gerekce=gerekce
      body.parola=parola.current.value
      parola.current.value=''
    }
    beklet(true)
    bildir('')
    try {
      const sonuc=await istek(kaydet?'PUT':'POST',body)
      if (kaydet) {
        sifirla(sonuc)
        window.dispatchEvent(new Event('platform-duyuru'))
        bildir('Ayarlar kaydedildi.')
      } else {
        dogrulandi(true)
        bildir('Ayarlar doğrulandı. Kaydetmek için yönetici kimliğinizi doğrulayın.')
      }
    } catch (e) { bildir(e.message) }
    finally { beklet(false) }
  }
  return {panel,taslak,degistir,uygula,yukle,bekle,mesaj,gerekce,sec,parola,onay,cakisma,
    vazgec:() => { sifirla(panel); bildir('') }}
}