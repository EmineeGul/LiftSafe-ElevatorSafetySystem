export default function BakimDenetimGrafigi() {
  return (
    <section className="panel-kutu panel-grafik" data-testid="bakim-denetim-grafigi">
      <div className="panel-bolum-baslik"><h2>Aylık Bakım ve Denetim Performansı</h2></div>
      <div className="performans-govde" style={{ '--ay-sayisi': 1 }}>
        <div className="performans-olcek" />
        <p>Bakım ve denetim performansı için veri kaynağı henüz hazır değil.</p>
      </div>
    </section>
  )
}
