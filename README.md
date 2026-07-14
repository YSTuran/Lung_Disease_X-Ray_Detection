# Lung Disease X-Ray Detection Backend

FastAPI tabanli bu backend, yuklenen tek bir rontgen goruntusunu model ile analiz eder ve sonucu JSON olarak dondurur.

Kod yapisi `backend/app/routers/` altinda endpoint gruplarina ayrilmistir. `main.py` uygulama ayarlari, CORS ve router baglantilarindan sorumludur.

## KVKK Odakli Tasarim

- Yuklenen ham rontgen goruntusu varsayilan olarak kalici sekilde saklanmaz.
- Tahmin gecmisinde dosya adi tutulmaz.
- History kayitlarinda sadece minimum teknik veri saklanir: tahmin, guven skoru, olasiliklar, tarih ve islem suresi.
- `DELETE /history/{prediction_id}` ile tahmin kaydi silinebilir.
- Bu proje tani koyma araci degildir; son karar uzman hekim tarafindan verilmelidir.

## HTTPS/TLS Ile Calistirma

Backend artik yerel gelistirme icin HTTPS uzerinden calistirilacak sekilde hazirlandi.

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\run_https_server.bat
```

Ilk calistirmada `backend/certs/cert.pem` ve `backend/certs/key.pem` dosyalari olusturulur.

Swagger:

```txt
https://127.0.0.1:8443/docs
```

Tarayici self-signed sertifika icin uyari gosterebilir. Bu local gelistirme sertifikasidir.

Android emulator veya fiziksel cihaz ile test icin:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\run_https_server_mobile.bat
```

Mobil entegrasyon notlari:

```txt
backend/docs/mobile_integration.md
```

Render deployment notlari:

```txt
backend/docs/render_deployment.md
```

## Endpointler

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
GET     /model-info
GET     /consents
POST    /consents
```

## Model

Backend sadece su dosyayi kullanir:

```txt
backend/models/model.pt
```

`stage2_best.pt` fallback'i kaldirilmistir.

## Profil Ornegi

```json
{
  "display_name": "Demo User",
  "role": "doctor",
  "institution": "Demo Hospital",
  "title": "Radiology Specialist"
}
```

## Predict Notu

`POST /predict` bir goruntu dosyasi alir. Desteklenen formatlar:

```txt
.jpg, .jpeg, .png, .bmp, .webp
```

Maksimum dosya boyutu: `10 MB`.

## PostgreSQL Ayari

Veritabani semasi su dosyada bulunur:

```txt
backend/db/schema.sql
```

Backend artik tahmin gecmisi, profil ve KVKK onay kayitlari icin PostgreSQL'i ana veri kaynagi olarak kullanir. Lokal JSON fallback kaldirilmistir.

Backend'in PostgreSQL'e baglanmasi icin `backend/.env` dosyasi olusturulmalidir. Ornek:

```txt
DATABASE_URL=postgresql://postgres:your_password@localhost:5432/lung_xray_db
DATABASE_CONNECT_TIMEOUT=5
```

Ornek dosya:

```txt
backend/.env.example
```

Alembic migration kullanmak icin:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\venv\Scripts\python.exe -m pip install -r requirements.txt
.\venv\Scripts\alembic.exe upgrade head
```

Firebase Authentication baglanana kadar backend demo kullanici bilgilerini kullanabilir:

```txt
DEMO_FIREBASE_UID=demo-firebase-user
DEMO_USER_EMAIL=demo@example.com
DEMO_USER_ROLE=doctor
```

## Firebase Authentication

Kullaniciya ait endpointler Firebase ID token ile korunur:

```txt
Authorization: Bearer <firebase_id_token>
```

Korunan endpointler:

```txt
GET     /auth/me
GET     /profile
PUT     /profile
POST    /predict
GET     /history
DELETE  /history
GET     /history/{prediction_id}
DELETE  /history/{prediction_id}
GET     /consents
POST    /consents
```

Backend'in token dogrulayabilmesi icin `backend/.env` dosyasina Firebase ayarlari eklenmelidir:

```txt
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_CREDENTIALS_PATH=secrets/firebase-service-account.json
FIREBASE_AUTH_REQUIRED=true
FIREBASE_WEB_API_KEY=your-firebase-web-api-key
```

`FIREBASE_CREDENTIALS_PATH`, Firebase service account JSON dosyasinin yoludur. Bu dosya repoya eklenmemelidir.

`FIREBASE_WEB_API_KEY`, Firebase Console > Project settings > General sayfasindaki Web API Key degeridir. Backend token dogrulamak icin buna ihtiyac duymaz; sadece test scripti ile ID token almak icin kullanilir.

## Firebase Test Token Alma

Firebase Authentication > Sign-in method altindan Email/Password provider aktif edilmeli ve test kullanicisi olusturulmalidir.

Test kullanicisi icin ID token almak:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\venv\Scripts\python.exe scripts\get_firebase_id_token.py test@example.com
```

Script sifreyi terminalde gizli olarak ister ve ID token'i ekrana basar.

## Authenticated Smoke Test

HTTPS server acikken token ile uc uca test:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\venv\Scripts\python.exe scripts\api_smoke_test.py --token "<ID_TOKEN>" --insecure
```

## Kurulum Kontrolu

`.env`, PostgreSQL ve Firebase ayarlarini kontrol etmek icin:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\venv\Scripts\python.exe scripts\check_setup.py
```
