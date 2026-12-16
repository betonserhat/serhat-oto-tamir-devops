import "./Politika.scss";
import companyData from "./companyData.json";

const MeslekKurallari = () => {
  return (
    <div className="meslek-kurallari container">
      <h1>Meslek Odası ve Davranış Kuralları</h1>
      <p>
        <strong>Yürürlük Tarihi:</strong>{" "}
        {companyData.policies.meslekKurallariDate}
      </p>
      <p>
        <strong>İşletme Adı:</strong> {companyData.company.fullName}
      </p>
      <p>
        <strong>İş Yeri Adresi:</strong>{" "}
        {companyData.company.address.fullAddress}
      </p>
      <p>
        <strong>Ana Faaliyet Alanı:</strong> {companyData.company.businessArea}
      </p>
      <p>
        <strong>İletişim Bilgisi:</strong> {companyData.company.contact.email}
      </p>

      <h2>1. Meslek Odası Bilgileri</h2>
      <p>
        İşletmemiz, <strong>{companyData.professional.chamber}</strong>’na
        kayıtlıdır. Oda,{" "}
        <strong>{companyData.professional.confederation}</strong>’e bağlı olarak
        faaliyet göstermektedir.
      </p>
      <p>
        TESK Resmi Web Sitesi:{" "}
        <a
          href={companyData.professional.teskWebsite}
          target="_blank"
          rel="noopener noreferrer"
        >
          www.tesk.org.tr
        </a>
      </p>

      <h2>2. Ticari Faaliyetlerle İlgili Davranış Kuralları</h2>
      <ul>
        <li>{companyData.legal.esnafLaw}’na uymak.</li>
        <li>
          Ürün fiyatlarını şeffaf biçimde belirtmek ve her müşteriye eşit
          davranmak.
        </li>
        <li>Satılan ürünlerin kalite, temizlik ve orijinalliğini korumak.</li>
        <li>
          Tüketici haklarına ve iade–değişim süreçlerine tam uyum sağlamak.
        </li>
        <li>
          Müşteri memnuniyetini esas alarak dürüst, saygılı ve etik ticaret
          yapmak.
        </li>
        <li>
          Güvenilir ve sertifikalı tedarikçilerle çalışmak.
        </li>
      </ul>

      <h2>3. Elektronik Olarak Ulaşım</h2>
      <p>
        Ticari faaliyetler ve meslekle ilgili mevzuata şu kaynaklardan
        ulaşabilirsiniz:
      </p>
      <ul>
        <li>
          <a
            href="https://www.tesk.org.tr/tr/mevzuat"
            target="_blank"
            rel="noopener noreferrer"
          >
            TESK – Mevzuat Bölümü
          </a>
        </li>
        <li>
          <a
            href="https://ticaret.gov.tr"
            target="_blank"
            rel="noopener noreferrer"
          >
            Ticaret Bakanlığı – Perakende Ticaret Yönetmeliği
          </a>
        </li>
        <li>
          Yerel meslek odasının web sitesi ({companyData.professional.chamber})
        </li>
      </ul>

      <h2>4. Değişiklikler</h2>
      <p>
        Serhat Oto Tamir, etik ticaret kuralları ve mesleki standartlarda yapılacak
        güncellemeleri resmi web sitesi ve meslek odası aracılığıyla duyurur.
        Müşteri memnuniyetini korumak adına tüm güncellemeler düzenli olarak
        takip edilir.
      </p>
    </div>
  );
};

export default MeslekKurallari;
