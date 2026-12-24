import '../styles/yeni-bakim-planlama.css'
import '../styles/yeni-ariza.css'

function Secim({ ad }) {
  return <label>{ad}<select><option>Seçiniz</option></select></label>
}

export default function YeniArizaSayfasi() {
  return <div className="yp yeni-ariza">
    <div className="yp-bas">
      <div>
        <h1>Yeni Arıza Kaydı Oluştur</h1>
        <p>Arızalı asansörü seçin ve arıza bilgilerini girin.</p>
      </div>
      <button type="button" onClick={() => { window.location.hash = '#/arizalar' }}>
        ← Arıza Listesine Dön
      </button>
    </div>
    <div className="yp-icerik">
      <fieldset disabled aria-label="Arıza kaydı">
        <section className="panel-kutu">
          <h2>Arızalı Asansör <em>*</em><small>Asansör seçimi zorunludur.</small></h2>
          <input type="search" aria-label="Asansör ara" placeholder="Asansör kodu, seri numarası veya bina adıyla ara" />
          <div className="asansor-secim-alani">Henüz asansör seçilmedi.</div>
        </section>
        <section className="panel-kutu">
          <h2>Arıza Genel Bilgileri</h2>
          <div className="yp-iki">
            <label>Arıza numarası<input placeholder="Otomatik oluşturulur" /></label>
            <Secim ad="Arıza kategorisi" />
          </div>
          <label>Arıza başlığı<input placeholder="Arızayı kısaca tanımlayın" /></label>
          <div className="yp-iki">
            <label>Bildirim tarihi<input type="date" /></label>
            <label>Bildirim saati<input type="time" /></label>
            <Secim ad="Arızanın tespit kaynağı" />
            <Secim ad="Arızanın oluşma sıklığı" />
          </div>
        </section>
        <section className="panel-kutu">
          <h2>Arıza Açıklaması ve Teknik Gözlemler</h2>
          <label>Arıza açıklaması <em>*</em>
            <textarea rows={4} placeholder="Arızanın nasıl ve ne zaman ortaya çıktığını açıklayın" />
          </label>
          <div className="yp-iki">
            <label>Hata kodu<input placeholder="Varsa hata kodunu girin" /></label>
            <Secim ad="Etkilenen sistem veya bileşen" />
            <label>Arızanın görüldüğü kat<input /></label>
            <Secim ad="Arızanın tekrarlanma durumu" />
          </div>
        </section>
        <section className="panel-kutu">
          <h2>Arıza Önceliği <em>*</em></h2>
          <div className="yp-dort">
            {['Düşük', 'Normal', 'Yüksek', 'Kritik'].map(ad =>
              <label className="ariza-secenek" key={ad}>
                <input type="radio" name="oncelik" value={ad} />{ad}
              </label>)}
          </div>
          <label>Öncelik gerekçesi<textarea rows={2} placeholder="Öncelik seçiminin nedenini belirtin" /></label>
        </section>
        <section className="panel-kutu">
          <h2>İşletim ve Güvenlik Durumu</h2>
          <div className="yp-iki">
            <Secim ad="Asansörün çalışma durumu" />
            <Secim ad="Güvenlik riski" />
            {['Kabinde mahsur kalan var', 'Yaralanma bildirildi', 'Asansör devre dışı bırakıldı', 'Güvenlik önlemleri alındı'].map(ad =>
              <label className="ariza-secenek" key={ad}><input type="checkbox" />{ad}</label>)}
          </div>
        </section>
        <section className="panel-kutu">
          <h2>Arıza Bildirim Bilgileri</h2>
          <div className="yp-iki">
            <Secim ad="Bildirim kaynağı" />
            <Secim ad="Bildirim kanalı" />
            <label>Bildiren kişinin adı soyadı<input /></label>
            <label>Telefon numarası<input type="tel" /></label>
          </div>
        </section>
        <section className="panel-kutu">
          <h2>Teknik Personel Atama</h2>
          <Secim ad="Teknik personel" />
          <h3>Müdahale Planlaması</h3>
          <div className="ariza-plan">
            <label>Müdahale tarihi<input type="date" /></label>
            <label>Başlangıç saati<input type="time" /></label>
            <label>Bitiş saati<input type="time" /></label>
          </div>
        </section>
        <section className="panel-kutu">
          <h2>Arıza Fotoğrafları ve Belgeleri</h2>
          <label className="yp-birak">
            Fotoğraf veya belge seçin
            <small>Dosyaları buraya sürükleyip bırakabilirsiniz</small>
            <input type="file" multiple />
          </label>
        </section>
        <section className="panel-kutu">
          <h2>Ek Bilgiler ve Teknik Talimatlar</h2>
          <textarea aria-label="Ek bilgiler ve teknik talimatlar" rows={4} placeholder="Teknik ekibe iletilecek notları girin" />
        </section>
      </fieldset>
      <aside aria-label="Arıza özeti">
        <section className="panel-kutu">
          <h2>Seçilen Asansör Özeti</h2>
          <p>Asansör seçildiğinde bilgileri burada görünecek.</p>
        </section>
      </aside>
    </div>
    <div className="yp-alt panel-kutu">
      <small>* Zorunlu alan</small>
      <div className="ariza-islemler">
        <button type="button" onClick={() => { window.location.hash = '#/arizalar' }}>Vazgeç</button>
        <button type="button" disabled>Arıza Kaydını Oluştur</button>
      </div>
    </div>
  </div>
}
