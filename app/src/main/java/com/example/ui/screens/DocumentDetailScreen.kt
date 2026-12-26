package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.VaultDocument
import com.example.data.formatBytesCompact
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.VirtualDocumentCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.SaffronGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun DocumentDetailScreen(
    document: VaultDocument,
    decryptAttachment: suspend (String) -> Result<ByteArray>,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopyText: (label: String, value: String) -> Unit,
    onDelete: () -> Unit
) {
    BackHandler { onBack() }
    val glass = LocalLiquidGlass.current

    var revealed by remember { mutableStateOf(false) }
    var flipped by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var previewRequest by remember { mutableStateOf<Pair<String, String>?>(null) } // fileName to mimeType

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = glass.textPrimary
                    )
                }
                Text(
                    text = document.type.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary
                )
            }
            Row {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("detail_favorite_button")
                ) {
                    Icon(
                        imageVector = if (document.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Toggle favorite",
                        tint = if (document.isFavorite) SaffronGold else glass.textSecondary
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("detail_edit_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit document",
                        tint = glass.accentCyan
                    )
                }
                IconButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.testTag("detail_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Delete document",
                        tint = glass.accentCoral
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Interactive 3D Flippable Card
            VirtualDocumentCard(
                document = document,
                revealed = revealed,
                flipped = flipped,
                onToggleReveal = { revealed = !revealed },
                onCopyNumber = {
                    if (document.primaryNumber.isNotBlank()) {
                        onCopyText(document.type.primaryNumberLabel, document.primaryNumber)
                    }
                },
                onClick = { flipped = !flipped },
                cardHeight = 212.dp
            )

            // Quick Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ActionGlassChip(
                    icon = if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    label = if (revealed) "Mask Values" else "Reveal Values",
                    onClick = { revealed = !revealed },
                    modifier = Modifier.weight(1f),
                    testTag = "detail_reveal_button"
                )
                ActionGlassChip(
                    icon = Icons.Rounded.Flip,
                    label = if (flipped) "Front Side" else "Flip Card",
                    onClick = { flipped = !flipped },
                    modifier = Modifier.weight(1f),
                    testTag = "detail_flip_button"
                )
            }

            // Encrypted Fields Breakdown
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Encrypted Record Details",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary
                        )
                        LiquidGlassPill(
                            text = "AES-256",
                            accent = glass.accentEmerald,
                            leadingIcon = Icons.Rounded.Lock
                        )
                    }

                    DetailFieldRow(
                        label = "Holder Name",
                        value = document.holderName.ifBlank { "—" },
                        sensitive = false,
                        revealed = true,
                        onCopy = if (document.holderName.isNotBlank()) {
                            { onCopyText("Holder Name", document.holderName) }
                        } else null
                    )
                    HorizontalDivider(color = glass.borderBottom)
                    DetailFieldRow(
                        label = document.type.primaryNumberLabel,
                        value = document.primaryNumber.ifBlank { "—" },
                        sensitive = true,
                        revealed = revealed,
                        onCopy = if (document.primaryNumber.isNotBlank()) {
                            { onCopyText(document.type.primaryNumberLabel, document.primaryNumber) }
                        } else null
                    )
                    if (document.secondaryInfo.isNotBlank()) {
                        HorizontalDivider(color = glass.borderBottom)
                        DetailFieldRow(
                            label = document.type.secondaryLabel,
                            value = document.secondaryInfo,
                            sensitive = true,
                            revealed = revealed,
                            onCopy = { onCopyText(document.type.secondaryLabel, document.secondaryInfo) }
                        )
                    }
                    if (document.extraInfo.isNotBlank()) {
                        HorizontalDivider(color = glass.borderBottom)
                        DetailFieldRow(
                            label = document.type.extraLabel,
                            value = document.extraInfo,
                            sensitive = true,
                            revealed = revealed,
                            onCopy = { onCopyText(document.type.extraLabel, document.extraInfo) }
                        )
                    }
                    if (document.issueDate.isNotBlank() || document.expiryDate.isNotBlank()) {
                        HorizontalDivider(color = glass.borderBottom)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ISSUED", style = MaterialTheme.typography.labelSmall, color = glass.textTertiary)
                                Text(document.issueDate.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("VALID TILL", style = MaterialTheme.typography.labelSmall, color = glass.textTertiary)
                                Text(document.expiryDate.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
                            }
                        }
                    }
                    if (document.notes.isNotBlank()) {
                        HorizontalDivider(color = glass.borderBottom)
                        Column {
                            Text("NOTES", style = MaterialTheme.typography.labelSmall, color = glass.textTertiary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = document.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textSecondary
                            )
                        }
                    }
                }
            }

            // Encrypted Attachments Viewer Section
            Text(
                text = "Encrypted Attachments",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary
            )

            if (!document.hasAttachments) {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = glass.textTertiary,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "No file attached yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary
                        )
                        Text(
                            text = "Tap Edit above to attach an encrypted photo scan or PDF passbook.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                    }
                }
            } else {
                if (!document.frontFileName.isNullOrBlank()) {
                    AttachmentPreviewTile(
                        title = "Front Side / Primary File",
                        mimeType = document.frontMimeType ?: "image/jpeg",
                        sizeBytes = document.frontFileSizeBytes,
                        fileName = document.frontFileName,
                        decryptAttachment = decryptAttachment,
                        onOpenFull = {
                            previewRequest = document.frontFileName to (document.frontMimeType ?: "image/jpeg")
                        }
                    )
                }
                if (!document.backFileName.isNullOrBlank()) {
                    AttachmentPreviewTile(
                        title = "Back Side / Secondary File",
                        mimeType = document.backMimeType ?: "image/jpeg",
                        sizeBytes = document.backFileSizeBytes,
                        fileName = document.backFileName,
                        decryptAttachment = decryptAttachment,
                        onOpenFull = {
                            previewRequest = document.backFileName to (document.backMimeType ?: "image/jpeg")
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Document?") },
            text = { Text("Permanently remove \"${document.title}\" and any attached encrypted files from this device?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = glass.accentCoral)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    previewRequest?.let { (fileName, mime) ->
        SecureFullScreenViewer(
            fileName = fileName,
            mimeType = mime,
            decryptAttachment = decryptAttachment,
            onDismiss = { previewRequest = null }
        )
    }
}

@Composable
private fun ActionGlassChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val glass = LocalLiquidGlass.current
    LiquidGlassCard(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            Icon(icon, contentDescription = null, tint = glass.accentCyan, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
        }
    }
}

@Composable
private fun DetailFieldRow(
    label: String,
    value: String,
    sensitive: Boolean,
    revealed: Boolean,
    onCopy: (() -> Unit)?
) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = glass.textTertiary
            )
            Text(
                text = if (sensitive && !revealed) "••••••••••••" else value,
                fontFamily = if (sensitive) JetBrainsMonoFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                style = MaterialTheme.typography.bodyLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Medium
            )
        }
        if (onCopy != null) {
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = glass.accentCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AttachmentPreviewTile(
    title: String,
    mimeType: String,
    sizeBytes: Long,
    fileName: String,
    decryptAttachment: suspend (String) -> Result<ByteArray>,
    onOpenFull: () -> Unit
) {
    val glass = LocalLiquidGlass.current
    val isPdf = mimeType.contains("pdf", ignoreCase = true)
    var thumbnail by remember(fileName) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(fileName) {
        if (!isPdf) {
            decryptAttachment(fileName).onSuccess { bytes ->
                thumbnail = withContext(Dispatchers.IO) {
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }
            }
        }
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenFull)
            .testTag("attachment_tile_$fileName"),
        accentTint = glass.accentEmerald
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                if (isPdf) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = "PDF File",
                        tint = glass.accentCoral,
                        modifier = Modifier.size(28.dp)
                    )
                } else if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail!!.asImageBitmap(),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary)
                Text(
                    text = "${if (isPdf) "Encrypted PDF" else "Encrypted Image"} • ${formatBytesCompact(sizeBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.accentEmerald
                )
                Text(
                    text = "Tap to decrypt & view securely offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textTertiary
                )
            }

            Icon(
                imageVector = Icons.Rounded.ZoomIn,
                contentDescription = "Open full viewer",
                tint = glass.accentCyan
            )
        }
    }
}

@Composable
private fun SecureFullScreenViewer(
    fileName: String,
    mimeType: String,
    decryptAttachment: suspend (String) -> Result<ByteArray>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isPdf = mimeType.contains("pdf", ignoreCase = true)

    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pdfPageCount by remember { mutableIntStateOf(0) }
    var currentPage by remember { mutableIntStateOf(0) }
    var tempPdfFile by remember { mutableStateOf<File?>(null) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(fileName) {
        val result = decryptAttachment(fileName)
        result.fold(
            onSuccess = { bytes ->
                if (isPdf) {
                    val temp = withContext(Dispatchers.IO) {
                        File(context.cacheDir, "kv_view_temp_${System.nanoTime()}.pdf").apply {
                            writeBytes(bytes)
                        }
                    }
                    tempPdfFile = temp
                    val rendered = renderPdfPage(temp, 0)
                    pdfPageCount = rendered.first
                    imageBitmap = rendered.second
                } else {
                    imageBitmap = withContext(Dispatchers.IO) {
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    }
                }
            },
            onFailure = { err ->
                errorMsg = err.message ?: "Failed to decrypt file."
            }
        )
        loading = false
    }

    LaunchedEffect(currentPage, tempPdfFile) {
        val temp = tempPdfFile ?: return@LaunchedEffect
        if (isPdf && !loading) {
            val rendered = renderPdfPage(temp, currentPage)
            imageBitmap = rendered.second
        }
    }

    // Delete decrypted temporary PDF file immediately when viewer closes
    DisposableEffect(Unit) {
        onDispose {
            tempPdfFile?.let { file ->
                if (file.exists()) file.delete()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
        ) {
            when {
                loading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = Color.White)
                        Text("Decrypting in memory...", color = Color.White.copy(alpha = 0.8f))
                    }
                }
                errorMsg != null -> {
                    Text(
                        text = errorMsg!!,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )
                }
                imageBitmap != null -> {
                    Image(
                        bitmap = imageBitmap!!.asImageBitmap(),
                        contentDescription = "Decrypted document view",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, 5f)
                                    scale = newScale
                                    offset = if (newScale > 1f) offset + pan else Offset.Zero
                                }
                            }
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            }
                    )
                }
            }

            // Top close bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPill(
                    text = if (isPdf && pdfPageCount > 0) "PDF • Page ${currentPage + 1}/$pdfPageCount" else "PINCH TO ZOOM",
                    accent = Color.White,
                    leadingIcon = Icons.Rounded.Lock
                )
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Text("Close", color = Color.White)
                }
            }

            // PDF pagination controls
            if (isPdf && pdfPageCount > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(bottom = 24.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        enabled = currentPage > 0,
                        onClick = { currentPage--; scale = 1f; offset = Offset.Zero }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous page", tint = Color.White)
                    }
                    Text("${currentPage + 1} / $pdfPageCount", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    IconButton(
                        enabled = currentPage < pdfPageCount - 1,
                        onClick = { currentPage++; scale = 1f; offset = Offset.Zero }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next page", tint = Color.White)
                    }
                }
            }
        }
    }
}

private suspend fun renderPdfPage(file: File, pageIndex: Int): Pair<Int, Bitmap?> =
    withContext(Dispatchers.IO) {
        runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                PdfRenderer(fd).use { renderer ->
                    val count = renderer.pageCount
                    if (count == 0) return@use 0 to null
                    val safeIndex = pageIndex.coerceIn(0, count - 1)
                    renderer.openPage(safeIndex).use { page ->
                        val scale = 2
                        val bmp = Bitmap.createBitmap(
                            page.width * scale,
                            page.height * scale,
                            Bitmap.Config.ARGB_8888
                        )
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        count to bmp
                    }
                }
            }
        }.getOrDefault(0 to null)
    }
