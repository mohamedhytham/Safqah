package com.safqah.app.core.qr

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/**
 * مسح QR بالكاميرا عن طريق Google Code Scanner (واجهة جاهزة من خدمات Google Play،
 * بدون طلب صلاحية الكاميرا). onError بيتنادى لو الخدمة غير متاحة على الجهاز.
 */
fun scanQr(context: Context, onResult: (String) -> Unit, onError: (String) -> Unit) {
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()
    GmsBarcodeScanning.getClient(context, options)
        .startScan()
        .addOnSuccessListener { barcode ->
            val raw = barcode.rawValue
            if (raw.isNullOrBlank()) onError("") else onResult(raw)
        }
        .addOnFailureListener { e ->
            // الإلغاء من المستخدم مش خطأ
            val msg = e.message.orEmpty()
            if (msg.contains("cancel", ignoreCase = true)) onError("") else onError(msg.ifBlank { "unavailable" })
        }
}
