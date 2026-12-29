import { useState } from 'react'
import { useMerkeziVeri } from '../hooks/useMerkeziKullanicilar.js'
import { kurallar } from '../utils/geciciParola.js'

export function Gerekce({ deger, sec }) {
  return <label>Değişiklik gerekçesi *
    <select required value={deger || ''} onChange={e=>sec(e.target.value)}>
      <option value="">Gerekçe seçin</option>
      {['Bilgi düzeltme','Görev değişikliği','Güvenlik','Personel talebi','İşten ayrılma'].map(g=><option key={g}>{g}</option>)}
    </select></label>
}

export function KritikIslem({ hesap, istek, yenile, kendisi, surum }) {
  const {veri:ayar}=useMerkeziVeri(istek,'/form',undefined,0)
  const [islem,sec]=useState('')
  const [gerekce,ata]=useState('')
  const [mesaj,bildir]=useState('')
  const [bekle,beklet]=useState(false)
  if (kendisi) return <small>Kendi hesabınızda kritik işlemler kapalıdır.</small>
  if (surum==null || !ayar || (hesap.roller.includes('SUPER_ADMIN') && !ayar.platform))
    return <small>Kritik işlemler için V44 ve uygun yönetim yetkisi gereklidir.</small>
  async function uygula(e) {
    e.preventDefault()
    const form=e.currentTarget
    const {dogrulama,gecici,tekrar}=Object.fromEntries(new FormData(form))
    if (islem==='PAROLA' && (gecici!==tekrar || !kurallar(gecici,ayar.minimum).every(([,ok])=>ok)))
      return bildir('Parolalar eşleşmeli ve güçlü olmalıdır.')
    if (!window.confirm(olaylar[islem]+' · #'+hesap.id+' için onaylıyor musunuz?')) return
    beklet(true)
    try {
      await istek('/'+hesap.id+'/islem',{islem,surum,gerekce,dogrulama,gecici})
      window.alert('İşlem tamamlandı.')
      yenile()
    } catch(hata) { bildir(hata.name==='Error'?hata.message:'Sonuç alınamadı. Yenileyin.') }
    finally { form.reset(); beklet(false) }
  }
  const olaylar={...(hesap.aktif?{PASIFLESTIR:'Hesabı pasifleştir'}:{ETKINLESTIR:'Hesabı etkinleştir'}),
    ...(hesap.kilitli && {KILIT_AC:'Giriş kilidini kaldır'}),PAROLA:'Parolayı sıfırla',OTURUM:'Oturumları sonlandır'}
  return <form className="sa-kolon" onSubmit={uygula}>
    {Object.entries(olaylar).map(([k,ad])=><button type="button" key={k} disabled={bekle} aria-pressed={k===islem}
      onClick={()=>{sec(k===islem?'':k);ata('');bildir('')}}>{ad}</button>)}
    {islem && <div key={islem} className="sa-kolon">
      <Gerekce deger={gerekce} sec={ata}/>
      {islem==='PAROLA' && <><small>En az {ayar.minimum} karakter, büyük/küçük harf, rakam ve özel karakter. İlk girişte değiştirilecek.</small>
        <label>Geçici parola<input required type="password" autoComplete="new-password" name="gecici"/></label>
        <label>Tekrar<input required type="password" autoComplete="new-password" name="tekrar"/></label></>}
      <label>Yönetici parolanız<input required type="password" autoComplete="current-password" name="dogrulama"/></label>
      <button disabled={bekle}>İşlemi onayla</button><small role="status">{mesaj}</small>
    </div>}
  </form>
}
