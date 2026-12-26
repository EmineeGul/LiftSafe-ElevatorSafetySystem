export default function Yetkiler({ yetkiler, rol }) {
  const satirlar = yetkiler.map(({ modul, okuma, ekleme, duzenleme, aktarim }) =>
    [modul, ...[okuma, ekleme, duzenleme, aktarim].map(izin => izin.some(r => rol.includes(r)))])
  return <div className="yk-tablo">
    <table aria-label="Seçilen rollerin yetkileri">
      <thead><tr>{['Modül', 'Görüntüleme', 'Oluşturma', 'Güncelleme', 'Dışa aktarma'].map(ad => <th key={ad}>{ad}</th>)}</tr></thead>
      <tbody>{satirlar.map(([ad, ...haklar]) => <tr key={ad}><th scope="row">{ad}</th>
        {haklar.map((hak, i) => <td key={i} data-ok={hak}>{hak ? '✓' : '—'}</td>)}</tr>)}</tbody>
    </table>
    <small>Teknisyen erişimi atanan bakımlarla, kullanıcı güncellemesi hesap durumuyla sınırlıdır.</small>
  </div>
}
