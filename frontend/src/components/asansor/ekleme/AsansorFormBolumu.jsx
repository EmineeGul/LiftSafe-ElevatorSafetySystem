import { ilceSecenekleri } from '../../../utils/asansorFormAlanlari.js'

export function AsansorFormKarti({ id, baslik, ek, children }) {
  return (
    <section className="panel-kutu ekleme-kart" aria-labelledby={id}>
      <div className="ekleme-kart-baslik"><h2 id={id}>{baslik}</h2>{ek && <small>{ek}</small>}</div>
      {children}
    </section>
  )
}

export default function AsansorFormBolumu({ bolum, degerler, hatalar, alanDegistir }) {
  const { id: grup, baslik, sutun, bilgi, alanlar } = bolum
  return (
    <AsansorFormKarti id={grup} baslik={baslik} ek={grup === 'genelBilgiler' ? '* Zorunlu alan' : undefined}>
      {bilgi && <p className="ekleme-bilgi">{bilgi}</p>}
      <div className={`ekleme-alanlar ${sutun === 3 ? 'ekleme-alanlar-uc' : ''}`}>
        {alanlar.map(({ id, ad, tur = 'text', secenekler, zorunlu, min = 0, adim = 1, ipucu, tam, saltOkunur, bilgi: alanBilgisi }) => {
          const hata = hatalar[id]
          const secim = id === 'ilce' ? ilceSecenekleri[degerler.il] ?? [] : secenekler
          const props = {
            id, name: id, readOnly: saltOkunur, value: degerler[id] ?? '', required: zorunlu,
            'data-testid': `${id}-${secim ? 'select' : 'input'}`,
            'aria-invalid': Boolean(hata),
            'aria-describedby': [hata && `${id}-hata`, alanBilgisi && `${id}-bilgi`].filter(Boolean).join(' ') || undefined,
            onChange: ({ target }) => alanDegistir(grup, id, target.value, target.validity.badInput),
          }

          return (
            <div key={id} className={`ekleme-alan ${tam ? 'ekleme-tam' : ''}`}>
              <label htmlFor={id}>{ad}{zorunlu && <span aria-hidden="true"> *</span>}</label>
              {secim ? (
                <select {...props} disabled={id === 'ilce' && !degerler.il}>
                  <option value="">{id === 'ilce' && !degerler.il ? 'Önce il seçin' : 'Seçiniz'}</option>
                  {['il', 'ilce'].includes(id) && degerler[id] && !secim.includes(degerler[id]) &&
                    <option>{degerler[id]}</option>}
                  {secim.map(deger => typeof deger === 'string' ? <option key={deger}>{deger}</option>
                    : <option key={deger.id} value={deger.id} disabled={deger.pasif}>{deger.ad}</option>)}
                </select>
              ) : tur === 'textarea' ? <textarea {...props} rows={2} /> : (
                <input {...props} type={tur} placeholder={ipucu}
                  min={tur === 'number' ? min : undefined} step={tur === 'number' ? adim : undefined} />
              )}
              {alanBilgisi && <small id={`${id}-bilgi`}>{alanBilgisi}</small>}
              {hata && <small id={`${id}-hata`} className="ekleme-hata">{hata}</small>}
            </div>
          )
        })}
      </div>
    </AsansorFormKarti>
  )
}
