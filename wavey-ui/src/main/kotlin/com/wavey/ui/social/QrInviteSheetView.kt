package com.wavey.ui.social

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun QrInviteSheetView(
    socialGraphVM: SocialGraphViewModel,
    isDark: Boolean,
    onToast: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var manualInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        socialGraphVM.generateQrInvite(forceNew = false, onMessage = onToast)
    }

    val token = socialGraphVM.activeInviteToken
    val qrBitmap = remember(token?.inviteUrl) {
        token?.inviteUrl?.let { generateQrImageBitmap(it) }
    }

    val bg = if (isDark) Color.fromHex("#171A1C") else WaveyPalette.ivory
    val cardBg = if (isDark) Color.fromHex("#1E2224") else Color.fromHex("#F2ECE3")
    val border = if (isDark) Color.fromHex("#2E3235") else Color.fromHex("#CFC2B4")
    val primary = if (isDark) MineralDarkText else MineralLightText
    val muted = if (isDark) MineralDarkMuted else MineralLightMuted
    val kicker = if (isDark) WaveyPalette.ochre else WaveyPalette.terracotta
    val petrolFg = if (isDark) MineralPetrolTextDark else MineralPetrolTextLight
    val petrolBg = if (isDark) Color.fromHex("#152023") else Color.fromHex("#E4EFF1")
    val petrolBorder = if (isDark) Color.fromHex("#2E484F") else WaveyPalette.petrol.copy(alpha = 0.4f)

    Column(
        modifier = modifier.fillMaxWidth().background(bg).verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SafetySheetHeader("KIEZ-PASS · EINLADUNG", "QR-Einladung", kicker, primary, muted, cardBg, border, onClose)

        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(cardBg)
                .border(1.dp, border, RoundedCornerShape(20.dp)).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier.size(204.dp).clip(RoundedCornerShape(18.dp))
                    .background(WaveyPalette.ivory).padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    socialGraphVM.isGeneratingQr -> CircularProgressIndicator(
                        color = WaveyPalette.terracotta,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(32.dp),
                    )
                    qrBitmap != null -> Image(bitmap = qrBitmap, contentDescription = "Wavey Einladungs-QR-Code", modifier = Modifier.size(180.dp))
                    else -> Text(
                        text = socialGraphVM.lastError ?: "Melde dich an, um deinen persönlichen QR-Code zu erzeugen.",
                        style = WaveyTypography.body(12f),
                        color = MineralLightMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (token != null) {
                Text(token.inviteUrl.removePrefix("https://"), style = WaveyTypography.mono(10.5f, FontWeight.SemiBold), color = kicker, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Gültig 72 Std. · ${token.usesCount}/${token.maxUses} Nutzungen", style = WaveyTypography.body(11.5f), color = muted)
            }
        }

        // Actions: Kopieren · Teilen · Neu
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.weight(1f).height(40.dp).clip(CircleShape).background(cardBg)
                    .border(1.dp, border, CircleShape)
                    .clickable(enabled = token != null) {
                        token?.let {
                            copyInviteLink(context, it.inviteUrl)
                            onToast("Einladungslink kopiert")
                        }
                    },
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = primary, modifier = Modifier.size(14.dp))
                Text("Kopieren", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = primary)
            }

            Row(
                modifier = Modifier.weight(1f).height(40.dp).clip(CircleShape).background(WaveyPalette.terracotta)
                    .clickable(enabled = token != null) {
                        token?.let { shareInviteLink(context, it.inviteUrl) }
                    },
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(14.dp))
                Text("Link teilen", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.ivory)
            }

            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(cardBg).border(1.dp, border, CircleShape)
                    .clickable(enabled = !socialGraphVM.isGeneratingQr) {
                        socialGraphVM.generateQrInvite(forceNew = true, onMessage = onToast)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Neuen Code erzeugen", tint = kicker, modifier = Modifier.size(17.dp))
            }
        }

        // Native QR Scanner (Google Play Services — no CAMERA permission needed)
        Row(
            modifier = Modifier.fillMaxWidth().height(42.dp).clip(CircleShape).background(petrolBg)
                .border(1.dp, petrolBorder, CircleShape)
                .clickable(enabled = !socialGraphVM.isRedeemingQr) {
                    launchQrScanner(
                        context = context,
                        onScanned = { raw -> socialGraphVM.redeemQrInvite(raw, onToast) },
                        onError = { msg -> onToast(msg) },
                    )
                },
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = petrolFg, modifier = Modifier.size(16.dp))
            Text(
                text = if (socialGraphVM.isRedeemingQr) "Wird verbunden…" else "QR-Code eines Freundes scannen",
                style = WaveyTypography.body(12f, FontWeight.SemiBold),
                color = petrolFg,
            )
        }

        // Manual fallback for emulator testing (paste wavey://invite/<token> or https://wavey.app/invite/<token>)
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(if (isDark) Color.fromHex("#131618") else Color.fromHex("#F4EFE7"))
                .border(1.dp, border, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (manualInput.isEmpty()) {
                    Text("Einladungslink einfügen…", style = WaveyTypography.body(12f), color = muted.copy(alpha = 0.65f))
                }
                BasicTextField(
                    value = manualInput,
                    onValueChange = { manualInput = it },
                    singleLine = true,
                    textStyle = WaveyTypography.body(12f).copy(color = primary),
                    cursorBrush = SolidColor(kicker),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(
                text = "Einlösen",
                style = WaveyTypography.body(11.5f, FontWeight.Bold),
                color = if (manualInput.isNotBlank()) WaveyPalette.ivory else muted,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (manualInput.isNotBlank()) WaveyPalette.terracotta else cardBg)
                    .clickable(enabled = manualInput.isNotBlank() && !socialGraphVM.isRedeemingQr) {
                        val submitted = manualInput.trim()
                        manualInput = ""
                        socialGraphVM.redeemQrInvite(submitted, onToast)
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

private fun generateQrImageBitmap(content: String, sizePx: Int = 512): ImageBitmap? = runCatching {
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.MARGIN to 1,
    )
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val darkPx = Color.fromHex("#1C1F21").toArgb()
    val lightPx = WaveyPalette.ivory.toArgb()
    val pixels = IntArray(sizePx * sizePx) { idx ->
        val x = idx % sizePx
        val y = idx / sizePx
        if (matrix.get(x, y)) darkPx else lightPx
    }
    Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
    }.asImageBitmap()
}.getOrNull()

private fun launchQrScanner(
    context: Context,
    onScanned: (String) -> Unit,
    onError: (String) -> Unit,
) {
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .enableAutoZoom()
        .build()
    GmsBarcodeScanning.getClient(context, options)
        .startScan()
        .addOnSuccessListener { barcode ->
            val raw = barcode.rawValue
            if (!raw.isNullOrBlank()) onScanned(raw) else onError("Kein QR-Code erkannt")
        }
        .addOnFailureListener { err ->
            onError(err.localizedMessage ?: "QR-Scanner auf diesem Gerät nicht verfügbar")
        }
}

private fun copyInviteLink(context: Context, inviteUrl: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Wavey Einladung", inviteUrl))
}

private fun shareInviteLink(context: Context, inviteUrl: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Wavey Einladung")
        putExtra(Intent.EXTRA_TEXT, "Komm auf meine Welle bei Wavey: $inviteUrl")
    }
    context.startActivity(Intent.createChooser(intent, "Einladungslink teilen"))
}
