import BakimPerformansGrafigi from '../bakim/BakimPerformansGrafigi.jsx'

export default function BakimDenetimGrafigi({ aylar }) {
  return (
    <section className="panel-kutu panel-grafik" data-testid="bakim-denetim-grafigi">
      <div className="panel-bolum-baslik"><h2>Aylık Bakım ve Denetim Performansı</h2></div>
      {aylar && <BakimPerformansGrafigi aylar={aylar} />}
      <small>Denetim verileri henüz kullanıma açık değil.</small>
    </section>
  )
}
