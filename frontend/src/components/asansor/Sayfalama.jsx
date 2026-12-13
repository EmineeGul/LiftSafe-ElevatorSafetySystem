// Sıfır sonuçta kayıt aralığı yerine boş liste bilgisi gösterilir.
export default function Sayfalama({ sayfa, sayfaSayisi, sayfaBoyutu, toplam, baslangic, sayfaDegistir, boyutDegistir }) {
  return (
    <footer className="asansor-sayfalama" data-testid="asansor-sayfalama">
      <div className="asansor-sayfalama-bilgi">
        <span data-testid="asansor-kayit-araligi">
          {toplam ? `${toplam} kayıttan ${baslangic + 1}–${Math.min(baslangic + sayfaBoyutu, toplam)} arası gösteriliyor.` : '0 kayıt'}
        </span>
        <label>Sayfa başına
          <select value={sayfaBoyutu} onChange={(olay) => boyutDegistir(Number(olay.target.value))} data-testid="asansor-sayfa-boyutu">
            {[5, 10, 20, 50].map((boyut) => <option key={boyut}>{boyut}</option>)}
          </select>
        </label>
      </div>
      <nav aria-label="Asansör kayıtları sayfaları">
        <button type="button" disabled={sayfa <= 1} onClick={() => sayfaDegistir(sayfa - 1)} data-testid="asansor-onceki-sayfa">Önceki</button>
        {Array.from({ length: sayfaSayisi }, (_, sira) => (
          <button key={sira} type="button" aria-label={`Sayfa ${sira + 1}`} aria-current={sayfa === sira + 1 ? 'page' : undefined}
            onClick={() => sayfaDegistir(sira + 1)} data-testid={`asansor-sayfa-${sira + 1}`}>{sira + 1}</button>
        ))}
        <button type="button" disabled={sayfa >= sayfaSayisi} onClick={() => sayfaDegistir(sayfa + 1)} data-testid="asansor-sonraki-sayfa">Sonraki</button>
      </nav>
    </footer>
  )
}
