package digital.giacomello.kairos.travel

import android.content.Context
import android.content.pm.PackageManager
import java.security.MessageDigest

/** Impronta SHA-1 del certificato di firma dell'app (formato richiesto da Google: esadecimale maiuscolo, senza ":"). */
object AppSignature {
    fun sha1(context: Context): String? = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        val cert = info.signingInfo?.apkContentsSigners?.firstOrNull() ?: return null
        MessageDigest.getInstance("SHA-1").digest(cert.toByteArray()).joinToString("") { "%02X".format(it) }
    }.getOrNull()
}
