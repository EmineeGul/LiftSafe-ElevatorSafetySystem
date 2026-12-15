import { useState } from 'react'
import { asansorBolumleri } from '../utils/asansorFormAlanlari.js'
import { asansorFormunuDogrula } from '../utils/asansorFormDogrulama.js'

const bosForm = {
  ...Object.fromEntries(asansorBolumleri.map(({ id }) => [id, {}])),
  fotograflar: [],
  belgeler: [],
  anaFotograf: null,
  teknikNotlar: '',
}

export default function useAsansorFormu(ilkForm = bosForm) {
  const [form, formAyarla] = useState(ilkForm)
  const [gecersizGirdiler, gecersizGirdileriAyarla] = useState(new Set())
  const [gosterilenAlanlar, gosterilenAlanlariAyarla] = useState([])
  const [sunucuHatalari, sunucuHatalariniAyarla] = useState({})
  const hatalar = asansorFormunuDogrula(form, gecersizGirdiler)
  const gorunenHatalar = { ...sunucuHatalari, ...Object.fromEntries(gosterilenAlanlar.filter((id) => hatalar[id])
    .map((id) => [id, hatalar[id]])) }
  const degisiklikVar = gecersizGirdiler.size > 0 || form.fotograflar.length > 0 || form.belgeler.length > 0
    || Boolean(form.teknikNotlar)
    || asansorBolumleri.some(({ id }) => Object.values(form[id]).some(Boolean))

  // Kartlar değerleri props ile alır. İlişkili alanlar aynı state güncellemesinde değiştirilir.
  function alanDegistir(grup, id, deger, gecersiz) {
    sunucuHatasiniTemizle(id)
    if (id === 'il') sunucuHatasiniTemizle('ilce')
    formAyarla((onceki) => ({
      ...onceki, [grup]: { ...onceki[grup], [id]: deger, ...(id === 'il' ? { ilce: '' } : {}) },
    }))
    gecersizGirdileriAyarla((onceki) => {
      const guncel = new Set(onceki)
      if (gecersiz) guncel.add(id)
      else guncel.delete(id)
      return guncel
    })
  }

  function sunucuHatasiniTemizle(id) {
    sunucuHatalariniAyarla((onceki) => Object.hasOwn(onceki, id) ? { ...onceki, [id]: undefined } : onceki)
  }

  function dosyalariAyarla(grup, dosyalar) {
    formAyarla((onceki) => ({
      ...onceki, [grup]: dosyalar,
      anaFotograf: grup === 'fotograflar' && !dosyalar.some(({ id }) => id === onceki.anaFotograf)
        ? dosyalar[0]?.id ?? null : onceki.anaFotograf,
    }))
  }

  function dogrula(formElemani) {
    sunucuHatalariniAyarla({})
    gosterilenAlanlariAyarla([...asansorBolumleri.flatMap(({ alanlar }) => alanlar.map(({ id }) => id)), 'fotograflar', 'belgeler'])
    const ilkHata = Array.from(formElemani.elements).find(({ name }) => hatalar[name])
    ilkHata?.focus()
    return !Object.keys(hatalar).length
  }

  return {
    form, gecersizGirdiler, alanDegistir, dosyalariAyarla, degisiklikVar, dogrula, hatalar: gorunenHatalar, sunucuHatalariniAyarla,
    anaFotografAyarla: (id) => formAyarla((onceki) => ({ ...onceki, anaFotograf: id })),
    notlariAyarla: (teknikNotlar) => {
      sunucuHatasiniTemizle('teknik-notlar')
      formAyarla((onceki) => ({ ...onceki, teknikNotlar }))
    },
  }
}
