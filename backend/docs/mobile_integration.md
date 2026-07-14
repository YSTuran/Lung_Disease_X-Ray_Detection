# Android Integration Notes

Bu dosya Android uygulamasinin backend ile nasil haberlesecegini ozetler.

## 1. Backend'i mobil test icin baslatma

Emulator veya fiziksel cihazdan erisim test edeceksen backend'i tum ag arayuzlerinden dinleyecek sekilde baslat:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
.\run_https_server_mobile.bat
```

Adresler:

```txt
Android emulator:  https://10.0.2.2:8443
Fiziksel cihaz:    https://<bilgisayarin-lokal-ip-adresi>:8443
Bilgisayar:        https://127.0.0.1:8443
```

Fiziksel cihaz ile test ederken telefon ve bilgisayar ayni Wi-Fi aginda olmali, Windows guvenlik duvari 8443 portuna izin vermelidir.

## 2. Lokal HTTPS sertifikasi

Local sertifika self-signed oldugu icin Android bunu varsayilan olarak guvenilir kabul etmeyebilir.

Emulator icin sertifika `127.0.0.1` ve `10.0.2.2` IP adreslerini icerir. Eski sertifika olusturulduysa yeniden uret:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
Remove-Item certs\cert.pem
Remove-Item certs\key.pem
.\run_https_server_mobile.bat
```

Fiziksel cihaz icin bilgisayarin lokal IP adresi sertifikaya eklenmelidir:

```powershell
cd C:\Users\Yusuf\Desktop\Lung_Disease_X-Ray_Detection\backend
Remove-Item certs\cert.pem
Remove-Item certs\key.pem
powershell -ExecutionPolicy Bypass -File scripts\generate_tls_cert.ps1 -IpAddresses 127.0.0.1,10.0.2.2,192.168.1.20
.\run_https_server_mobile.bat
```

`192.168.1.20` yerine bilgisayarin kendi lokal IP adresini yaz.

## 3. Firebase token gonderme

Android uygulamasi Firebase Authentication ile giris yaptiktan sonra ID token alip her korunan istekte header olarak gondermelidir:

```txt
Authorization: Bearer <firebase_id_token>
```

Kotlin ornegi:

```kotlin
FirebaseAuth.getInstance().currentUser
    ?.getIdToken(false)
    ?.addOnSuccessListener { result ->
        val token = result.token
        // Authorization header: Bearer $token
    }
```

Backend token kontrolu icin ilk test endpointi:

```txt
GET /auth/me
```

Bu endpoint basariliysa mobil-Firebase-backend dogrulama hatti calisiyor demektir.

## 4. Rontgen gorseli gonderme

Tahmin istegi multipart/form-data olarak atilir. Dosya alaninin adi `file` olmalidir.

```txt
POST /predict
Authorization: Bearer <firebase_id_token>
Content-Type: multipart/form-data
field name: file
```

Backend desteklenen formatlar:

```txt
.jpg, .jpeg, .png, .bmp, .webp
```

## 5. Mobil tarafta beklenen akış

1. Kullanici Firebase ile giris yapar.
2. Android Firebase ID token alir.
3. `GET /auth/me` ile token dogrulanir.
4. Kullanici KVKK metnini kabul ederse `POST /consents` istegi atilir.
5. Kullanici rontgen gorselini secer.
6. Android `POST /predict` ile gorseli yukler.
7. Backend JSON tahmin sonucunu dondurur.
8. Mobil uygulama sonucu ekranda gosterir.
