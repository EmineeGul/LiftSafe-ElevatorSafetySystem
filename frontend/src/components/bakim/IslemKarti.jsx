export default function Kart({ ad, children }) {
  return <section className="panel-kutu bg-kart">
    <h2>{ad}</h2>
    {children || <p>Henüz görüntülenemiyor.</p>}
  </section>
}
