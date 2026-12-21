package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.JsonListCodec
import com.example.data.local.DiscoveryEntity
import com.example.data.resolveBundledDrawable
import java.io.File
import java.io.FileOutputStream

object ShareUtils {

    fun openExternalUrl(context: Context, url: String) {
        runCatching {
            val safeUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "تعذّر فتح الرابط على هذا الجهاز", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyText(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "تم نسخ النص بنجاح", Toast.LENGTH_SHORT).show()
    }

    fun shareDiscovery(context: Context, discovery: DiscoveryEntity) {
        val references = JsonListCodec.decodeReferences(discovery.referencesJson)
        val shareText = buildString {
            append("اكتشاف عبر تطبيق اعرف – E3REF\n")
            append("━━━━━━━━━━━━━━━\n")
            append("${discovery.title}\n")
            if (discovery.englishName.isNotBlank()) {
                append("(${discovery.englishName})\n")
            }
            append("نسبة الثقة: ${discovery.confidencePercent}% • ${discovery.confidenceLabel}\n")
            if (discovery.isSampleResponse) {
                append("[ملاحظة: بيانات تجريبية — التحليل المباشر عبر Gemini يتطلب Firebase]\n")
            }
            append("\n${discovery.summary}\n")
            if (discovery.extractedText.isNotBlank()) {
                append("\nالنص المستخرج (OCR):\n${discovery.extractedText}\n")
            }
            if (discovery.translatedText.isNotBlank()) {
                append("\nالترجمة:\n${discovery.translatedText}\n")
            }
            if (references.isNotEmpty()) {
                append("\nالمصادر والمراجع:\n")
                references.forEach { ref ->
                    append("• ${ref.title}: ${ref.url}\n")
                }
            }
        }

        val imageShareUri = resolveShareableImageUri(context, discovery.imageRef)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            if (imageShareUri != null) {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, imageShareUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
            putExtra(Intent.EXTRA_SUBJECT, discovery.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(
            sendIntent,
            context.getString(R.string.share_chooser_title)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }.onFailure {
            Toast.makeText(context, "تعذّر فتح قائمة المشاركة", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resolveShareableImageUri(context: Context, imageRef: String): Uri? {
        val authority = "${context.packageName}.fileprovider"
        val drawableRes = resolveBundledDrawable(imageRef)
        if (drawableRes != null) {
            return runCatching {
                val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
                val targetFile = File(sharedDir, "share_${drawableRes}.jpg")
                if (!targetFile.exists()) {
                    val bitmap = BitmapFactory.decodeResource(context.resources, drawableRes)
                    FileOutputStream(targetFile).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                    }
                }
                FileProvider.getUriForFile(context, authority, targetFile)
            }.getOrNull()
        }
        if (imageRef.startsWith("file://")) {
            return runCatching {
                val file = File(Uri.parse(imageRef).path ?: return null)
                if (!file.exists()) return null
                FileProvider.getUriForFile(context, authority, file)
            }.getOrNull()
        }
        return null
    }
}
