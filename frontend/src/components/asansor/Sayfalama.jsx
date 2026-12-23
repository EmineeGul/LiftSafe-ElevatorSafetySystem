// Sıfır sonuçta kayıt aralığı yerine boş liste bilgisi gösterilir.
export default function Sayfalama({ sayfa, sayfaSayisi, sayfaBoyutu, toplam, baslangic, sayfaDegistir, boyutDegistir, boyutlar = [5, 10, 20, 50], kayitAdi = "Asansör" }) {
  const gorunenSayfalar = [...new Set([1, sayfa - 2, sayfa - 1, sayfa, sayfa + 1, sayfa + 2, sayfaSayisi])]
    .filter((numara) => numara >= 1 && numara <= sayfaSayisi)
  return (
    <footer className="asansor-sayfalama" data-testid="asansor-sayfalama">
      <div className="asansor-sayfalama-bilgi">
        <span data-testid="asansor-kayit-araligi">
          {toplam === null ? 'Kayıt sayısı —' : toplam ? `${toplam} kayıttan ${baslangic + 1}–${Math.min(baslangic + sayfaBoyutu, toplam)} arası gösteriliyor.` : '0 kayıt'}
        </span>
        <label>Sayfa başına
          <select disabled={!boyutDegistir} value={sayfaBoyutu} onChange={(olay) => boyutDegistir(Number(olay.target.value))} data-testid="asansor-sayfa-boyutu">
            {boyutlar.map((boyut) => <option key={boyut}>{boyut}</option>)}
          </select>
        </label>
      </div>
      <nav aria-label={kayitAdi + " kayıtları sayfaları"}>
        <button type="button" disabled={sayfa <= 1} onClick={() => sayfaDegistir(sayfa - 1)} data-testid="asansor-onceki-sayfa">Önceki</button>
        {gorunenSayfalar.map((numara) => (
          <button key={numara} type="button" aria-label={`Sayfa ${numara}`} aria-current={sayfa === numara ? 'page' : undefined}
            onClick={() => sayfaDegistir(numara)} data-testid={`asansor-sayfa-${numara}`}>{numara}</button>
        ))}
        <button type="button" disabled={sayfa >= sayfaSayisi} onClick={() => sayfaDegistir(sayfa + 1)} data-testid="asansor-sonraki-sayfa">Sonraki</button>
      </nav>
    </footer>
  )
}
