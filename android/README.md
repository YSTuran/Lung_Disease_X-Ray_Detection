# Lung Disease Detection Android

Bu Android uygulamasi Firebase Authentication ile kullanici girisi yapar ve Retrofit ile backend API'ye baglanir.

## Mevcut temel akış

1. Kullanici e-posta ve sifre ile giris yapar veya kayit olur.
2. Firebase Authentication oturumu olusturur.
3. Retrofit her backend istegine Firebase ID token ekler.
4. Uygulama `GET /auth/me` ile backend dogrulamasini test eder.
5. Basarili olursa ana ekran acilir.
6. Kullanici `Cikis Yap` ile Firebase oturumunu kapatabilir.

## Backend adresi

Emulator icin varsayilan backend adresi:

```txt
https://10.0.2.2:8443/
```

Bu deger su dosyada tutulur:

```txt
gradle.properties
```

Fiziksel cihaz ile test ederken bu adresi bilgisayarin lokal IP adresiyle degistir:

```txt
https://192.168.x.x:8443/
```

Render deploy sonrasi bu degeri Render URL ile degistir:

```properties
BACKEND_BASE_URL=https://lung-xray-api.onrender.com/
```

## Backend'i mobil test icin baslatma

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\run_https_server_mobile.bat
```

## Derleme

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\android
.\gradlew.bat :app:assembleDebug
```

## Siradaki adimlar

- KVKK onay ekranini giris sonrasi akisa eklemek.
- `POST /consents` endpointini Android tarafina baglamak.
- Rontgen secme ekranini eklemek.
- `POST /predict` icin multipart upload yapmak.
- Tahmin sonucunu ve gecmis ekranini eklemek.
