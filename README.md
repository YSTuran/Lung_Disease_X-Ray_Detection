# Lung Disease X-Ray Detection

Bu proje, rontgen goruntusu uzerinden akciger hastaligi tahmini yapan FastAPI backend ve Android mobil uygulamasindan olusur.

Backend tarafinda egitilmis PyTorch modeli kullanilir. Mobil uygulama Firebase Authentication ile kullaniciyi dogrular, rontgen goruntusunu backend'e gonderir ve analiz sonucunu kullaniciya gosterir.

## Genel Yapi

```txt
backend/   FastAPI, PyTorch model, PostgreSQL, Firebase Admin
android/   Kotlin Android, Jetpack Compose, Firebase Auth, Retrofit
```

## Temel Ozellikler

- Tek rontgen goruntusu ile model tahmini
- Firebase Authentication ile giris/kayit
- E-posta dogrulama ve sifremi unuttum akisi
- Supabase PostgreSQL ile kullanici, profil, gecmis ve KVKK kayitlari
- Analiz gecmisi listeleme, detay goruntuleme ve silme
- Profil goruntuleme/guncelleme
- Hesap silme
- KVKK odakli veri minimizasyonu
- Render uzerinden backend deploy

## KVKK Odakli Tasarim

- Yuklenen ham rontgen goruntusu kalici olarak saklanmaz.
- Tahmin gecmisinde dosya adi tutulmaz.
- Analiz sonucunda yalnizca tahmin, guven skoru, olasiliklar, risk seviyesi, model bilgisi ve tarih gibi minimum veriler saklanir.
- `DELETE /history/{prediction_id}` ile tek analiz kaydi silinebilir.
- `DELETE /history` ile tum analiz gecmisi silinebilir.
- `DELETE /profile` ile kullanici hesabi ve iliskili veriler silinebilir.
- Analiz sonucu tibbi tani yerine gecmez; kesin degerlendirme uzman hekim tarafindan yapilmalidir.

## Backend Endpointleri

```txt
GET     /
GET     /health

GET     /auth/me

POST    /predict

GET     /history
DELETE  /history
GET     /history/{prediction_id}
DELETE  /history/{prediction_id}

GET     /profile
PUT     /profile
DELETE  /profile

GET     /model-info

GET     /consents
POST    /consents
```

## Health Kontrolu

Deploy sonrasi ilk kontrol edilmesi gereken endpoint:

```txt
GET /health
```

Beklenen veritabani durumu:

```json
{
  "status": "ok",
  "model_loaded": false,
  "database": {
    "configured": true,
    "connected": true,
    "detail": "PostgreSQL connection is healthy."
  }
}
```

`connected: true` gorunmuyorsa `DATABASE_URL`, Supabase sifresi, pooler kullanici adi veya SSL ayarlari kontrol edilmelidir.

## Model

Backend su model dosyasini kullanir:

```txt
backend/models/model.pt
```

Model bilgisi:

```txt
GET /model-info
```

## PostgreSQL ve Supabase

Backend PostgreSQL baglantisini `DATABASE_URL` ortam degiskeninden okur.

Lokal gelistirme ornegi:

```txt
DATABASE_URL=postgresql://postgres:your_password@localhost:5432/lung_xray_db
DATABASE_CONNECT_TIMEOUT=5
```

Render + Supabase icin ornek:

```txt
DATABASE_URL=postgresql://postgres.PROJECT_REF:DB_PASSWORD@aws-0-eu-west-1.pooler.supabase.com:5432/postgres?sslmode=require
```

Supabase session pooler kullaniliyorsa kullanici adi genellikle:

```txt
postgres.PROJECT_REF
```

Sekilde olmalidir. Sifrede URL'yi bozabilecek ozel karakterler varsa Supabase database password degistirilebilir veya URL encode edilmelidir.

Migration calistirma:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\venv\Scripts\python.exe -m alembic upgrade head
```

## Render Deploy

`render.yaml` dosyasi backend servisini deploy etmek icin hazirlanmistir.

Render ortam degiskenlerinde en az su degerler bulunmalidir:

```txt
DATABASE_URL
DATABASE_CONNECT_TIMEOUT=5
RUN_MIGRATIONS=true
MODEL_PRELOAD_ON_STARTUP=true
TORCH_NUM_THREADS=1
FIREBASE_AUTH_REQUIRED=true
FIREBASE_PROJECT_ID
FIREBASE_CREDENTIALS_PATH veya FIREBASE_CREDENTIALS_JSON
FIREBASE_WEB_API_KEY
```

Render uzerinde Supabase kullanildigi icin `DATABASE_URL` manuel secret env olarak girilir.

## Firebase Authentication

Kullaniciya ait endpointler Firebase ID token ile korunur:

```txt
Authorization: Bearer <firebase_id_token>
```

Backend token dogrulamak icin Firebase Admin SDK kullanir.

Gerekli ayarlar:

```txt
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_AUTH_REQUIRED=true
FIREBASE_CREDENTIALS_PATH=/etc/secrets/firebase-service-account.json
```

Render Secret File kullanilmiyorsa service account JSON icerigi:

```txt
FIREBASE_CREDENTIALS_JSON={"type":"service_account",...}
```

Seklinde ortam degiskeni olarak da verilebilir.

## Android Uygulamasi

Mobil uygulama `android/` klasorundedir.

Kullanilan ana teknolojiler:

- Kotlin
- Jetpack Compose
- Firebase Authentication
- Retrofit
- OkHttp
- Material 3

Backend adresi `android/gradle.properties` veya Gradle property uzerinden ayarlanir:

```txt
BACKEND_BASE_URL=https://lung-xray-api.onrender.com/
```

Temel mobil akis:

```txt
Kayit ol -> E-postayi dogrula -> Giris yap -> KVKK onayi ver
-> Rontgen sec -> Analiz et -> Sonucu gor -> Gecmisten kontrol et
```

## Hesap Silme

Mobil uygulamada profil ekranindan hesap silinebilir.

Backend endpoint:

```txt
DELETE /profile
```

Bu islem:

- `users` kaydini siler.
- `profiles`, `predictions` ve `consent_logs` kayitlarini cascade ile temizler.
- Firebase Admin SDK uygunsa Firebase kullanicisini de siler.
- Mobil uygulamada oturum kapatilir ve kullanici giris ekranina doner.

## Kurulum Kontrolu

Backend ayarlarini kontrol etmek icin:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\venv\Scripts\python.exe scripts\check_setup.py
```

## Not

Bu proje egitim ve prototip amaclidir. Model tahmini tibbi tani olarak kullanilmamalidir.
