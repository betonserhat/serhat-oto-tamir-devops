# ESOF401 Final Ödevi — Analiz ve Kontrol Listesi

**Ders:** Software Deployment & Maintenance (Volkan Abur, 2026-27)
**Başlık:** From Code to Production — Package, Deploy and Observe a Small Application
**Ağırlık:** 100 puan → final notunun 40 puanı
**Süre:** ~4 hafta
**Teslim:** 1 adet Word raporu (`.docx`, 10–15 sayfa, kapak ve ekler hariç) **+ public GitHub repo linki**

> Kısaca: Bir uygulamayı **paketle** (container), **deploy et** (otomatik pipeline) ve **gözlemle** (monitoring/log).
> Bizim uygulama: Serhat Oto Tamir (Spring Boot + React + PostgreSQL).

## Puanlama ve projede karşılığı

| # | Kriter | Puan | Ne yapılacak | Projede nerede |
|---|---|---|---|---|
| 1 | Uygulama ve repo | 10 | Çalışan uygulama, tek public GitHub repo, temiz yapı, README | `backend/`, `frontend/`, `README.md` |
| 2 | Araç konfigürasyonu (3 araç × 15) | 45 | 3 DevOps aracını gerçekten kurup yapılandırmak | aşağıdaki tablo |
| 3 | Uçtan uca demo | 15 | Commit → CI build/test → image → deploy → metrikler görünüyor; ekran görüntüleriyle kanıt | `docs/screenshots/3-uctan-uca-demo/` |
| 4 | Mimari diyagram + konfigürasyon açıklaması | 15 | Bileşenleri ve akışı gösteren diyagram; her config dosyasının satır satır açıklaması | `docs/diagrams/`, rapor |
| 5 | Araç seçim gerekçesi | 5 | Neden bu araç, alternatiflere göre (ör. Jenkins vs GitHub Actions) | rapor |
| 6 | Tekrarlanabilirlik + rapor kalitesi | 10 | Başkası README'yi izleyip tek komutla ayağa kaldırabilmeli | `README.md`, `.env.example`, `docker-compose.yml` |
| B | Bonus: 4. araç | +5 | (toplam 100 ile sınırlı) | aşağıdaki tablo |

## Önerilen araç seti

| Aşama | Araç | Dosyalar |
|---|---|---|
| Paketleme | **Docker + Docker Compose** | `backend/Dockerfile`, `frontend/Dockerfile`, `docker-compose.yml` |
| CI/CD | **GitHub Actions** | `.github/workflows/ci-cd.yml` (build, test, image, Trivy, GHCR push, smoke test) |
| Gözlemleme | **Prometheus + Grafana** (Spring Boot Actuator/Micrometer ile) | `monitoring/prometheus/`, `monitoring/grafana/` |
| Bonus | Nginx reverse proxy (+ CI'da Trivy taraması) | `frontend/nginx.conf`, workflow'daki Trivy adımı |

## Yapılacaklar

- [x] Tek repo (monorepo) oluştur, GitHub'a public olarak push et
- [x] `backend/Dockerfile` (multi-stage: Maven build → JRE 21)
- [x] `frontend/Dockerfile` (multi-stage: Node build → Nginx)
- [x] `docker-compose.yml` (postgres + backend + frontend + prometheus + grafana)
- [x] Backend'e `spring-boot-starter-actuator` + `micrometer-registry-prometheus` ekle
- [x] `.github/workflows/ci-cd.yml`
- [x] Grafana datasource + dashboard provisioning
- [x] Mimari diyagram (`docs/diagrams/`)
- [x] Her aşamanın ekran görüntüleri (`docs/screenshots/`)
- [x] Rapor (`docs/report/ESOF401_Final_Report.docx`)
- [ ] Kapakta Öğrenci No ve Bölüm alanlarını doldur, son okuma yap

## Rapor taslağı (10–15 sayfa)

1. Kapak (verilen şablon) — Ad/Soyad, Öğrenci No, Bölüm
2. Giriş ve uygulamanın tanıtımı
3. Mimari diyagram ve akış
4. Araç seçimi ve gerekçeleri
5. Araç 1 — Docker: konfigürasyon + açıklama
6. Araç 2 — GitHub Actions: konfigürasyon + açıklama
7. Araç 3 — Prometheus/Grafana: konfigürasyon + açıklama
8. (Bonus) Araç 4
9. Uçtan uca demo (ekran görüntüleri)
10. Tekrarlanabilirlik: kurulum adımları
11. Sonuç
12. Ekler: GitHub linki, tam config dosyaları
