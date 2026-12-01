# QA Automation Test Framework — Web UI & API

[![Automation Test](https://github.com/gealearn/QA-Automation-Framework/actions/workflows/automation-test.yml/badge.svg)](https://github.com/gealearn/QA-Automation-Framework/actions/workflows/automation-test.yml)

Automation test framework berbasis **BDD (Behavior-Driven Development)** yang menggabungkan
pengujian **Web UI** dan **API** dalam satu repository. Seluruh test case ditulis dalam
format **Gherkin** dan dieksekusi menggunakan **Cucumber**.

| | |
|---|---|
| **Bahasa** | Java 21 |
| **Build tool** | Gradle 8.14 (Gradle Wrapper disertakan) |
| **BDD** | Cucumber 7.34.4 (Gherkin) |
| **Web UI** | Selenium WebDriver 4.45.0 |
| **API** | REST Assured 6.0.0 |
| **Assertion** | JUnit 5 Assertions |
| **CI** | GitHub Actions |

**Target pengujian**

| Jenis | Target |
|---|---|
| Web UI | <https://www.demoblaze.com/> |
| API | <https://dummyapi.io/> — resource `/user` dan `/tag` |

---

## Daftar Isi

1. [Tools & Library](#1-tools--library)
2. [Struktur Proyek](#2-struktur-proyek)
3. [Prasyarat](#3-prasyarat)
4. [Cara Menjalankan Test](#4-cara-menjalankan-test)
5. [Laporan Hasil Test](#5-laporan-hasil-test)
6. [Daftar Skenario](#6-daftar-skenario)
7. [Implementasi Page Object Model](#7-implementasi-page-object-model)
8. [Strategi Locator Web UI](#8-strategi-locator-web-ui)
9. [Cara Validasi API Response](#9-cara-validasi-api-response)
10. [GitHub Actions Workflow](#10-github-actions-workflow)
11. [Konfigurasi](#11-konfigurasi)
12. [Menambah Test Baru](#12-menambah-test-baru)

---

## 1. Tools & Library

| Library | Versi | Kegunaan |
|---|---|---|
| `io.cucumber:cucumber-java` | 7.34.4 | Engine BDD, memetakan step Gherkin ke kode Java |
| `io.cucumber:cucumber-junit-platform-engine` | 7.34.4 | Menjalankan Cucumber di atas JUnit Platform |
| `io.cucumber:cucumber-picocontainer` | 7.34.4 | Dependency injection antar step definition (berbagi state per skenario) |
| `org.seleniumhq.selenium:selenium-java` | 4.45.0 | Otomasi browser untuk Web UI test |
| `io.rest-assured:rest-assured` | 6.0.0 | HTTP client & DSL untuk API test |
| `io.rest-assured:json-schema-validator` | 6.0.0 | Validasi struktur response memakai JSON Schema |
| `com.fasterxml.jackson.core:jackson-databind` | 2.17.0 | Serialisasi POJO ke JSON request body |
| `org.junit.jupiter:junit-jupiter` | 5.10.0 | Assertion dan test engine |

> **Catatan:** framework ini **tidak** memakai WebDriverManager. Sejak Selenium 4.6,
> binary `chromedriver` di-resolve otomatis oleh **Selenium Manager** bawaan Selenium,
> sehingga tidak ada dependency tambahan dan tidak perlu menaruh driver secara manual —
> termasuk ketika berjalan di GitHub Actions.

---

## 2. Struktur Proyek

Sesuai requirement, **Java code, step definition, dan feature file dipisah
per jenis test (Web dan API)**.

```text
QA-Automation-Framework/
├── .github/
│   └── workflows/
│       └── automation-test.yml          # Workflow CI (manual trigger + Pull Request)
├── build.gradle                         # Dependensi + gradle task cucumberApi & cucumberWeb
├── settings.gradle
└── src/test/
    ├── java/
    │   ├── common/                      # Dipakai bersama Web & API
    │   │   ├── config/
    │   │   │   └── ConfigReader.java    # Baca config.properties + override env/system property
    │   │   └── runner/
    │   │       ├── ApiTestRunner.java   # Runner JUnit untuk IDE (suite API)
    │   │       └── WebTestRunner.java   # Runner JUnit untuk IDE (suite Web)
    │   │
    │   ├── api/                         # ======== KHUSUS API TEST ========
    │   │   ├── client/
    │   │   │   ├── ApiSpecFactory.java  # RequestSpecification (base URI + header app-id)
    │   │   │   ├── UserApiClient.java   # Request ke resource /user
    │   │   │   └── TagApiClient.java    # Request ke resource /tag
    │   │   ├── context/
    │   │   │   └── ApiContext.java      # State antar step dalam satu skenario
    │   │   ├── model/
    │   │   │   └── UserRequest.java     # POJO request body
    │   │   ├── hooks/
    │   │   │   └── ApiHooks.java        # Attach response saat gagal + cleanup test data
    │   │   └── stepdef/
    │   │       ├── UserStepDef.java     # Step aksi resource /user
    │   │       ├── TagStepDef.java      # Step aksi resource /tag
    │   │       └── ResponseValidationStepDef.java   # Step validasi response (reusable)
    │   │
    │   └── web/                         # ======== KHUSUS WEB UI TEST ========
    │       ├── driver/
    │       │   └── DriverFactory.java   # Lifecycle WebDriver (ThreadLocal)
    │       ├── pages/                   # Page Object Model
    │       │   ├── BasePage.java
    │       │   ├── NavbarPage.java
    │       │   ├── HomePage.java
    │       │   ├── LoginModalPage.java
    │       │   ├── SignUpModalPage.java
    │       │   ├── ProductDetailPage.java
    │       │   ├── CartPage.java
    │       │   ├── OrderModalPage.java
    │       │   └── PageObjectManager.java   # Factory + lazy init page object
    │       ├── context/
    │       │   └── WebContext.java      # State antar step dalam satu skenario
    │       ├── hooks/
    │       │   └── WebHooks.java        # Buka/tutup browser + screenshot saat gagal
    │       └── stepdef/
    │           ├── CommonWebStepDef.java
    │           ├── AuthenticationStepDef.java
    │           ├── ProductStepDef.java
    │           └── CartStepDef.java
    │
    └── resources/
        ├── config.properties            # URL, kredensial, timeout, app-id
        ├── features/
        │   ├── api/                     # Feature file khusus API
        │   │   ├── user.feature
        │   │   └── tag.feature
        │   └── web/                     # Feature file khusus Web UI
        │       ├── authentication.feature
        │       ├── product.feature
        │       └── cart.feature
        └── schemas/                     # JSON Schema untuk validasi response
            ├── user-detail-schema.json
            ├── user-list-schema.json
            ├── tag-list-schema.json
            └── error-schema.json
```

---

## 3. Prasyarat

* **JDK 21** atau lebih baru
* **Google Chrome** versi stabil (hanya untuk Web UI test)
* Koneksi internet — target test adalah situs dan API publik

Gradle **tidak perlu** diinstal terpisah; gunakan Gradle Wrapper (`./gradlew`) yang sudah
disertakan di repository.

---

## 4. Cara Menjalankan Test

Terdapat **2 Gradle task** sesuai requirement:

### a. Menjalankan seluruh test bertag `@api`

```bash
./gradlew cucumberApi
```

### b. Menjalankan seluruh test bertag `@web`

```bash
./gradlew cucumberWeb
```

### c. Menjalankan keduanya

```bash
./gradlew cucumberApi cucumberWeb
```

### d. Menjalankan Web UI dengan browser terlihat (bukan headless)

Berguna saat men-debug skenario yang gagal:

```bash
./gradlew cucumberWeb -Dweb.headless=false
```

### e. Menjalankan lewat IDE

Buka `common/runner/ApiTestRunner` atau `common/runner/WebTestRunner`, lalu klik tombol
**Run** di samping deklarasi kelas.

---

## 5. Laporan Hasil Test

Setiap task menghasilkan report **HTML** dan **JSON** (sesuai requirement):

| Suite | HTML Report | JSON Report |
|---|---|---|
| API | `build/reports/cucumber/api/index.html` | `build/reports/cucumber/api/cucumber.json` |
| Web | `build/reports/cucumber/web/index.html` | `build/reports/cucumber/web/cucumber.json` |

Buka file HTML di browser untuk melihat ringkasan visual (Passed / Failed / Skipped).

Report sudah diperkaya **lampiran otomatis**:

* **Web UI** — screenshot halaman saat skenario gagal.
* **API** — isi response terakhir (pretty-printed) saat skenario gagal, sehingga
  penyebab kegagalan bisa dianalisis tanpa menjalankan ulang test.

Pada GitHub Actions, kedua report diunggah sebagai **artifact** (`cucumber-report-api`
dan `cucumber-report-web`) dan dapat diunduh dari halaman run.

---

## 6. Daftar Skenario

### API — `@api` (12 skenario)

**`features/api/user.feature`**

| Tag | Skenario |
|---|---|
| `@positive` | Mengambil daftar user beserta validasi schema, header, jumlah data, dan response time |
| `@positive` | Membuat user baru dengan data valid |
| `@positive` | Mengambil detail user berdasarkan id setelah dibuat |
| `@positive` | Mengubah `firstName` user yang sudah ada |
| `@positive` | Menghapus user yang sudah ada |
| `@negative` | Menolak pembuatan user ketika payload tidak valid (`BODY_NOT_VALID`) |
| `@negative` | *Scenario Outline* — id tidak terdaftar (`404`) dan format id salah (`400`) |
| `@negative` | Menolak request tanpa header `app-id` (`APP_ID_MISSING`) |
| `@negative` | Menolak request dengan `app-id` tidak terdaftar (`APP_ID_NOT_EXIST`) |

**`features/api/tag.feature`**

| Tag | Skenario |
|---|---|
| `@positive` | Mengambil daftar tag beserta validasi schema dan jumlah data |
| `@negative` | Menolak request tag tanpa header `app-id` |

### Web UI — `@web` (14 skenario)

**`features/web/authentication.feature`**

| Tag | Skenario |
|---|---|
| `@positive` | Login menggunakan akun terdaftar |
| `@positive` | Logout setelah berhasil login |
| `@negative` | *Scenario Outline* — password salah, username tidak ada, dan field kosong |
| `@negative` | Menolak sign up dengan username yang sudah dipakai |

**`features/web/product.feature`**

| Tag | Skenario |
|---|---|
| `@positive` | Filter katalog kategori **Laptops** (6 produk) |
| `@positive` | Filter katalog kategori **Monitors** (2 produk) |
| `@positive` | *Scenario Outline* — membuka halaman detail produk beserta validasi harga |

**`features/web/cart.feature`**

| Tag | Skenario |
|---|---|
| `@positive` | Menambahkan produk ke keranjang dan memverifikasi isi + total |
| `@positive` | Menghapus produk dari keranjang |
| `@positive` | Menyelesaikan pemesanan hingga muncul konfirmasi pembelian |
| `@negative` | Menolak checkout ketika field wajib kosong |

Selain `@api` / `@web`, setiap skenario juga diberi tag fungsional (`@login`, `@cart`,
`@positive`, `@negative`, dsb.) sehingga bisa dijalankan lebih spesifik bila diperlukan.

---

## 7. Implementasi Page Object Model

Web UI test memakai **Page Object Model** dengan satu lapis tambahan berupa
**Page Object Manager**.

```text
Feature (.feature)
      │
      ▼
Step Definition      ← hanya berisi aksi & assertion, tanpa locator
      │
      ▼
PageObjectManager    ← factory terpusat + lazy initialization
      │
      ▼
Page Object          ← satu kelas per halaman/komponen, menyimpan locator & aksi
      │
      ▼
BasePage             ← interaksi dasar yang selalu memakai explicit wait
      │
      ▼
DriverFactory        ← lifecycle WebDriver (ThreadLocal)
```

Prinsip yang dipegang:

1. **Step definition tidak pernah memegang locator.** Semua `By` hanya hidup di dalam
   page object, sehingga perubahan UI cukup diperbaiki di satu tempat.
2. **Tidak ada `findElement` telanjang.** Semua interaksi lewat `BasePage` yang sudah
   dibungkus explicit wait — penting karena Demoblaze memuat produk lewat AJAX.
3. **Tidak ada `Thread.sleep`.** Penantian selalu berbasis kondisi
   (`visibilityOfElementLocated`, `elementToBeClickable`, perubahan isi daftar produk).
4. **Lazy initialization.** `PageObjectManager` baru membuat page object ketika benar-benar
   dipakai, jadi skenario login tidak ikut menginstansiasi halaman keranjang.
5. **Browser baru tiap skenario.** `WebHooks` membuat dan menutup driver per skenario
   sehingga tidak ada sisa login maupun sisa isi keranjang yang bocor antar skenario.
6. **Retry terbatas hanya pada navigasi awal.** Demoblaze adalah situs demo publik yang
   sesekali gagal diakses karena DNS tidak ter-resolve atau renderer Chrome menggantung —
   gangguan jaringan, bukan cacat aplikasi. `BasePage.navigateTo()` mengulang
   `driver.get()` maksimal 3 kali (lihat `web.navigation.retry`). Retry ini **tidak**
   dipasang pada assertion mana pun, sehingga skenario yang gagal karena aplikasinya
   memang salah tetap gagal pada percobaan pertama.

---

## 8. Strategi Locator Web UI

Urutan prioritas pemilihan locator:

| Prioritas | Strategi | Dipakai untuk | Contoh |
|---|---|---|---|
| 1 | `By.id` | Elemen dengan id unik dan stabil | `By.id("login2")`, `By.id("loginusername")`, `By.id("totalp")` |
| 2 | `By.cssSelector` ber-scope | Elemen tanpa id, di-scope ke container induknya | `By.cssSelector("#logInModal button.btn-primary")` |
| 3 | `By.linkText` | Elemen yang hanya dibedakan oleh teksnya | `By.linkText("Laptops")`, `By.linkText("Samsung galaxy s6")` |

Catatan penting:

* **XPath panjang dihindari sepenuhnya.** Tidak ada satu pun locator berbasis
  *absolute path* seperti `//*[@id="x"]/div[3]/h3` yang mudah rusak begitu layout berubah.
* **Tombol submit selalu di-scope ke modalnya.** Demoblaze memiliki tiga modal
  (`#logInModal`, `#signInModal`, `#orderModal`) yang sama-sama punya
  `button.btn-primary`. Tanpa scope, Selenium bisa menekan tombol milik modal yang salah.
* **Baris keranjang dibaca relatif terhadap barisnya**, bukan lewat index baris global,
  supaya tetap benar ketika urutan item berubah.

---

## 9. Cara Validasi API Response

Seluruh step validasi dikumpulkan di `ResponseValidationStepDef` agar dapat dipakai ulang
oleh resource mana pun. Teknik validasi yang digunakan:

| Teknik | Step Gherkin | Keterangan |
|---|---|---|
| **Status code** | `Then the response status code should be 200` | Kontrak dasar HTTP |
| **Nilai field** | `And the response field "firstName" should be "Budi"` | JsonPath, mendukung nested path seperti `data.email` |
| **Potongan teks** | `And the response field "data.email" should contain "is invalid"` | Untuk pesan validasi yang tidak persis sama |
| **JSON Schema** | `And the response should match json schema "user-detail-schema.json"` | Memvalidasi **struktur & tipe data**, bukan hanya nilainya |
| **Response header** | `And the response header "Content-Type" should contain "application/json"` | Memastikan content negotiation benar |
| **Response time** | `And the response time should be less than 10000 ms` | Pengecekan SLA sederhana |
| **Jumlah elemen** | `And the field "data" should contain 10 items` | Memastikan paginasi bekerja |
| **Atribut tiap item** | `And every item in field "data" should have attribute "id"` | Validasi konsistensi seluruh elemen array |

Dua hal yang membuat API test ini tetap bersih:

* **Email selalu unik** (`UserRequest.create()` memakai `System.nanoTime()`), sehingga test
  bisa dijalankan berulang kali tanpa bentrok data.
* **Cleanup otomatis** — `ApiHooks` menghapus seluruh user yang dibuat selama skenario,
  jadi test tidak meninggalkan sampah di server publik DummyAPI.

---

## 10. GitHub Actions Workflow

Berkas: [`.github/workflows/automation-test.yml`](.github/workflows/automation-test.yml)

**Trigger** (sesuai requirement):

1. **Manual** — `workflow_dispatch`, lengkap dengan pilihan suite (`all` / `api` / `web`)
   lewat dropdown di tab **Actions**.
2. **Pull Request** — otomatis berjalan setiap ada PR ke branch `main`.
3. **Push ke `main`** — agar badge status pada README selalu merefleksikan
   kondisi `main` terkini.

Pada push dan Pull Request kedua job selalu dijalankan; pilihan suite hanya
berlaku untuk manual trigger.

**Job yang dijalankan:**

| Job | Perintah | Artifact |
|---|---|---|
| `api-test` | `./gradlew cucumberApi` | `cucumber-report-api` |
| `web-test` | `./gradlew cucumberWeb` | `cucumber-report-web` |

Kedua job berjalan **paralel** di `ubuntu-latest`. Artifact diunggah dengan kondisi
`if: always()` supaya report tetap tersedia walaupun ada skenario yang gagal.

Chrome sudah tersedia di runner `ubuntu-latest` dan driver-nya di-resolve otomatis oleh
Selenium Manager, jadi tidak ada langkah instalasi driver.

---

## 11. Konfigurasi

Seluruh nilai konfigurasi ada di `src/test/resources/config.properties`:

```properties
web.base.url=https://www.demoblaze.com/
web.headless=true
web.timeout.seconds=20
web.navigation.retry=3
web.user.username=qa_dodo_fw_2026
web.user.password=Qa#2026Framework

api.base.url=https://dummyapi.io/data/v1
api.app.id=63a804408eb0cb069b57e43a
api.timeout.ms=15000
```

`ConfigReader` membaca nilai dengan urutan prioritas:

1. **System property** — `./gradlew cucumberWeb -Dweb.headless=false`
2. **Environment variable** — nama key di-uppercase dan titik diganti underscore
   (`api.app.id` → `API_APP_ID`)
3. **File `config.properties`**

Berkat urutan ini, nilai sensitif dapat di-inject dari **GitHub Secrets**
(`DUMMYAPI_APP_ID`, `DEMOBLAZE_USERNAME`, `DEMOBLAZE_PASSWORD`) tanpa mengubah kode.

---

## 12. Menambah Test Baru

**Menambah skenario Web UI**

1. Tambahkan skenario pada feature file di `src/test/resources/features/web/`,
   pastikan diberi tag `@web`.
2. Bila menyentuh halaman baru, buat page class di `web/pages/` (turunan `BasePage`)
   lalu daftarkan getter-nya di `PageObjectManager`.
3. Tambahkan step definition di `web/stepdef/`.

**Menambah skenario API**

1. Tambahkan skenario pada feature file di `src/test/resources/features/api/`,
   pastikan diberi tag `@api`.
2. Bila menyentuh endpoint baru, tambahkan method pada client di `api/client/`.
3. Tambahkan step aksi di `api/stepdef/`. Untuk validasi, **cek dulu**
   `ResponseValidationStepDef` — kemungkinan besar step-nya sudah tersedia.
