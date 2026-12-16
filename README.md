# Serhat Oto Tamir

Spring Boot (backend) + React/Vite (frontend) ile geliştirilmiş web uygulaması.

```
ESOF401_Final/
├── backend/              # Spring Boot 3.4.4, Java 21, PostgreSQL, JWT
├── frontend/             # React 18, Vite 6, Redux Toolkit, MUI, SCSS
├── .github/workflows/    # CI/CD pipeline (GitHub Actions)
├── monitoring/           # Prometheus + Grafana konfigürasyonu
├── scripts/              # smoke-test.sh (uçtan uca kontrol)
├── docker-compose.yml    # Tüm sistem: db, backend, frontend, prometheus, grafana
├── .env.example          # Docker için gizli değer şablonu
└── docs/
    ├── ODEV_ANALIZI.md   # ESOF401 ödev gereksinimleri ve kontrol listesi
    ├── report/           # Word raporu + kapak sayfası
    ├── diagrams/         # Mimari diyagram
    └── screenshots/      # Demo kanıtları
```

## Hızlı başlangıç (Docker ile — önerilen)

Gereken tek şey **Docker Desktop**. Java, Node veya PostgreSQL kurmanız gerekmez.

```bash
cp .env.example .env
```

`.env` dosyasındaki boş değerleri doldurun (`POSTGRES_PASSWORD`, `JWT_SECRET`, `DEFAULT_ADMIN_PASSWORD`, `GRAFANA_ADMIN_PASSWORD`). `JWT_SECRET` için: `openssl rand -base64 48`

```bash
docker compose up -d --build --wait
```

```bash
./scripts/smoke-test.sh
```

| Servis | Adres |
|---|---|
| Uygulama (React + Nginx) | http://localhost:3000 |
| Backend API / health | http://localhost:8085/actuator/health |
| Prometheus | http://localhost:9090 |
| Grafana (pano: *Serhat Oto Tamir — Backend*) | http://localhost:3001 |

Durdurmak için `docker compose down` (verileri de silmek için `-v`).

### CI/CD

`main` dalına her push'ta [.github/workflows/ci-cd.yml](.github/workflows/ci-cd.yml) çalışır:
backend build/test → frontend lint/build → Docker image'ları + Trivy taraması → GHCR'a push → tüm sistemi ayağa kaldırıp `smoke-test.sh` ile uçtan uca test.

GHCR'daki hazır image'larla çalıştırmak için `.env` dosyasına ekleyin: `IMAGE_PREFIX=ghcr.io/<github-kullanıcı-adı>/serhat-oto-tamir` ve `IMAGE_TAG=latest`, sonra `docker compose pull && docker compose up -d`.

---

## Docker olmadan (geliştirme ortamı)

Ortam değişkeni şablonları: `backend/.env.example`, `frontend/.env.example`.

## Gereksinimler

| Araç | Sürüm | Not |
|---|---|---|
| Java (JDK) | **21** | `java -version` ile kontrol edin |
| Maven | — | Kurmanıza gerek yok, projede `mvnw` (Maven Wrapper) var |
| Node.js | **18.18+** (önerilen 20 LTS) | Vite 6 ve ESLint 9 için |
| npm | Node ile birlikte gelir | |
| PostgreSQL | 14+ | Port `5432` |

macOS (Homebrew) ile kurulum:

```bash
brew install openjdk@21 node@20 postgresql@16
```

```bash
brew services start postgresql@16
```

> `openjdk@21` kurulduktan sonra Homebrew'in gösterdiği `PATH` / `JAVA_HOME` komutlarını çalıştırmayı unutmayın.

## 1. Veritabanı

PostgreSQL'de `serhatotamir` adında bir veritabanı oluşturun:

```bash
createdb serhatotamir
```

Tablolar uygulama ilk çalıştığında otomatik oluşturulur (`spring.jpa.hibernate.ddl-auto: update`).

## 2. Backend

### Ortam değişkenleri (`backend/.env`)

Backend, ayarlarını `backend/.env` dosyasından okur. Dosya yoksa aşağıdaki şablonla oluşturun:

```properties
JWT_SECRET=<en az 256 bit (32+ karakter) uzunluğunda rastgele bir anahtar>

# Veritabanı
DB_URL=jdbc:postgresql://localhost:5432/serhatotamir
DB_USERNAME=<postgres kullanıcı adı>
DB_PASSWORD=<postgres şifresi>

# Dosya yükleme
UPLOAD_FILE_DIR=src/main/resources/uploads/
UPLOAD_FILE_URL=http://localhost:8085/api/v1/upload/

# Cookie / JWT
REFRESH_TOKEN_SECURE=false
REFRESH_TOKEN_MAX_AGE=604800
REFRESH_TOKEN_SAME_SITE=Lax
JWT_ACCESS_EXP=900000
JWT_REFRESH_AGE=604800000

# Domain (CORS için; localhost:5173 zaten izinli)
DOMAIN_NAME=https://serhatotamir.com
DOMAIN_NAMEWWW=https://www.serhatotamir.com

# Sunucu portu
SERVER_PORT=8085

# Loglama
SPRING_SECURITY_LOG_LEVEL=INFO
LOGPATTERN_CONSOLE=%green(%d{HH:mm:ss.SSS}) %blue(%-5level) %red([%thread]) %yellow(%logger{15}) - %msg%n

# Varsayılan admin (uygulama açılışında admin yoksa oluşturulur)
DEFAULT_ADMIN_USERNAME=<admin kullanıcı adı>
DEFAULT_ADMIN_PASSWORD=<admin şifresi>
DEFAULT_ADMIN_PHONE=<telefon>
```

> ⚠️ `.env` dosyaları gizli bilgi içerir; git'e eklemeyin.

### Çalıştırma

```bash
cd backend
```

```bash
./mvnw spring-boot:run
```

Windows'ta: `mvnw.cmd spring-boot:run`

Backend `http://localhost:8085` adresinde açılır.

Jar olarak derleyip çalıştırmak için:

```bash
./mvnw clean package -DskipTests
```

```bash
java -jar target/serhat-oto-tamir-backend-0.0.1-SNAPSHOT.jar
```

> Jar'ı `backend/` klasörünün içinden çalıştırın; `.env` dosyası çalışma dizininden okunur.

## 3. Frontend

### Ortam değişkenleri (`frontend/.env`)

```properties
VITE_BASE_URL=http://localhost:8085
```

Tanımlanmazsa varsayılan olarak `http://localhost:8084` kullanılır, bu yüzden backend portuyla eşleşecek şekilde ayarlayın.

### Çalıştırma

```bash
cd frontend
```

```bash
npm install
```

```bash
npm run dev
```

Uygulama `http://localhost:5173` adresinde açılır.

Diğer komutlar:

| Komut | Açıklama |
|---|---|
| `npm run build` | Üretim derlemesi (`dist/` klasörüne) |
| `npm run preview` | Üretim derlemesini yerelde önizleme |
| `npm run lint` | ESLint kontrolü |

## Hızlı başlangıç (özet)

1. PostgreSQL'i başlatın ve `serhatotamir` veritabanını oluşturun.
2. `backend/.env` ve `frontend/.env` dosyalarını doldurun.
3. Bir terminalde: `cd backend && ./mvnw spring-boot:run`
4. Başka bir terminalde: `cd frontend && npm install && npm run dev`
5. Tarayıcıda `http://localhost:5173` adresini açın.

## Test hesapları

Yerel test hesapları için [TEST_HESAPLARI.md](TEST_HESAPLARI.md) dosyasına bakın. Admin hesabı `backend/.env` içindeki `DEFAULT_ADMIN_*` değerleriyle ilk açılışta oluşturulur.

## Sık karşılaşılan sorunlar

- **CORS hatası:** Frontend'i `5173` dışında bir portta çalıştırıyorsanız `SecurityConfig.java` içindeki izinli origin listesine ekleyin.
- **`Unable to locate a Java Runtime`:** JDK 21 kurulu değil veya `PATH`/`JAVA_HOME` ayarlanmamış.
- **Veritabanı bağlantı hatası:** PostgreSQL'in çalıştığını ve `DB_USERNAME` / `DB_PASSWORD` değerlerinin doğru olduğunu kontrol edin.
- **JWT hatası (`WeakKeyException`):** `JWT_SECRET` çok kısa; daha uzun bir anahtar kullanın.
