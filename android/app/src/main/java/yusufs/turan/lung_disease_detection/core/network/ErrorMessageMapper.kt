package yusufs.turan.lung_disease_detection.core.network

import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

fun Throwable.toUserFriendlyMessage(defaultMessage: String): String {
    return when (this) {
        is HttpException -> messageForHttpCode(code(), defaultMessage)
        is SocketTimeoutException -> "Sunucuya baglanmak zaman aldi. Render servisi uykudan uyaniyor olabilir; biraz bekleyip tekrar dene."
        is UnknownHostException -> "Internet baglantisi bulunamadi veya sunucu adresine ulasilamadi."
        is ConnectException -> "Backend servisine baglanilamadi. Sunucu kapali ya da yeniden basliyor olabilir."
        is SSLHandshakeException -> "Guvenli baglanti kurulurken sorun olustu. Backend HTTPS sertifikasini kontrol et."
        is IOException -> message ?: "Ag baglantisi sirasinda bir sorun olustu."
        is IllegalArgumentException -> message ?: defaultMessage
        else -> message ?: defaultMessage
    }
}

private fun messageForHttpCode(code: Int, defaultMessage: String): String {
    return when (code) {
        400 -> "Istek gecersiz. Dosya formati, boyutu veya gonderilen bilgiler kontrol edilmeli."
        401 -> "Oturum dogrulanamadi. Cikis yapip tekrar giris yapmayi dene."
        403 -> "Bu islem icin yetkin yok."
        404 -> "Istenen kayit bulunamadi."
        408 -> "Sunucu istege zamaninda cevap veremedi. Biraz sonra tekrar dene."
        413 -> "Gonderilen dosya cok buyuk. En fazla 10 MB yuklenebilir."
        422 -> "Gonderilen bilgiler beklenen formatta degil."
        500 -> "Backend tarafinda bir hata olustu. Render loglarini kontrol etmek gerekebilir."
        502 -> "Backend gecici olarak cevap veremedi. Model yukleniyor ya da servis yeniden basliyor olabilir."
        503 -> "Backend su anda hazir degil. Biraz sonra tekrar dene."
        504 -> "Backend cevap vermekte gecikti. Render servisi uykudan uyaniyor olabilir."
        else -> defaultMessage
    }
}
