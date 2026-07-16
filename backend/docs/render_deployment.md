# Render Deployment

Bu notlar backend'i Render uzerinde calistirmak icindir. Render disariya kendi HTTPS URL'sini verdigi icin Android tarafindaki local self-signed sertifika problemi ortadan kalkar.

## 1. Hazirlik

Backend `backend/` klasoru altinda calisir. Repo kokunde `render.yaml` dosyasi bulunur ve Render Blueprint olarak kullanilabilir.

Render icin eklenen temel dosyalar:

```txt
render.yaml
backend/.python-version
backend/scripts/render_start.sh
```

## 2. Render'da Blueprint ile olusturma

1. Projeyi GitHub'a push et.
2. Render Dashboard'a gir.
3. New > Blueprint sec.
4. GitHub reposunu sec.
5. Render `render.yaml` dosyasini okuyarak web service ve PostgreSQL database olusturur.

`render.yaml` sunlari yapar:

- Backend root dizinini `backend` olarak ayarlar.
- Python surumunu `3.11.11` yapar.
- PostgreSQL database olusturur.
- `DATABASE_URL` degerini Render Postgres internal connection string'den alir.
- Free plan uyumlu olmasi icin servis baslarken `alembic upgrade head` calistirir.
- Ardindan FastAPI uygulamasini `$PORT` uzerinden baslatir.

## 3. Firebase service account secret file

Firebase service account JSON dosyasi repoya eklenmemelidir.

Render'da backend web service icin:

1. Service > Environment sayfasina gir.
2. Secret Files bolumunden yeni secret file ekle.
3. Filename:

```txt
firebase-service-account.json
```

4. Contents alanina Firebase service account JSON dosyasinin tamamini yapistir.

Render bu dosyayi runtime'da su path ile verir:

```txt
/etc/secrets/firebase-service-account.json
```

`render.yaml` icindeki `FIREBASE_CREDENTIALS_PATH` bu path'e ayarlidir.

## 4. Environment variables

Blueprint sonrasi Render Dashboard'da su iki degeri elle doldur:

```txt
FIREBASE_PROJECT_ID
FIREBASE_WEB_API_KEY
```

`DATABASE_URL` Render Postgres'ten otomatik gelir.

`RUN_MIGRATIONS=true` ise backend acilirken Alembic migration calisir. Render free plan `preDeployCommand` desteklemedigi icin migration start script icinde yapilir. Alembic zaten yalnizca uygulanmamis migration'lari calistirir.

Manuel Web Service olusturduysan `DATABASE_URL` otomatik gelmez. Bu durumda Render'da once PostgreSQL database olustur, sonra backend Web Service > Environment sayfasina su degiskeni ekle:

```txt
DATABASE_URL=<Render PostgreSQL Internal Database URL>
```

Render Blueprint kullanirsan bu deger `render.yaml` icindeki `fromDatabase` ayariyla otomatik baglanir.

## 5. Deploy sonrasi test

Deploy tamamlaninca Render sana su formatta bir URL verir:

```txt
https://lung-xray-api.onrender.com
```

Kontrol:

```txt
https://lung-xray-api.onrender.com/health
https://lung-xray-api.onrender.com/docs
```

`/health` modelin ve veritabaninin durumunu gosterir.

## 6. Android URL ayari

Android tarafinda backend adresi Gradle property ile degistirilebilir.

Local emulator icin:

```properties
BACKEND_BASE_URL=https://10.0.2.2:8443/
```

Render icin:

```properties
BACKEND_BASE_URL=https://lung-xray-api.onrender.com/
```

URL sonunda `/` olmalidir.

## 7. Uyarilar

- Render free instance uykuya gecerse ilk istek yavas olabilir.
- PyTorch bellek kullandigi icin free instance yetersiz kalirsa paid instance gerekebilir.
- Ham rontgen gorselleri yine kalici saklanmaz; backend bellekte isler ve sadece sonucu kaydeder.
