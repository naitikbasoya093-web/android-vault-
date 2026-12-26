package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.IndianDocType
import com.example.data.VaultDocument
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.SaffronGold

@Composable
fun AddEditDocumentScreen(
    existingDoc: VaultDocument?,
    initialType: IndianDocType,
    onBack: () -> Unit,
    onSave: (
        doc: VaultDocument,
        frontUri: Uri?,
        backUri: Uri?,
        removeFront: Boolean,
        removeBack: Boolean,
        onDone: (Boolean) -> Unit
    ) -> Unit
) {
    BackHandler { onBack() }
    val glass = LocalLiquidGlass.current

    var selectedType by remember { mutableStateOf(existingDoc?.type ?: initialType) }
    var title by remember { mutableStateOf(existingDoc?.title ?: initialType.displayName) }
    var holderName by remember { mutableStateOf(existingDoc?.holderName ?: "") }
    var primaryNumber by remember { mutableStateOf(existingDoc?.primaryNumber ?: "") }
    var secondaryInfo by remember { mutableStateOf(existingDoc?.secondaryInfo ?: "") }
    var extraInfo by remember { mutableStateOf(existingDoc?.extraInfo ?: "") }
    var issueDate by remember { mutableStateOf(existingDoc?.issueDate ?: "") }
    var expiryDate by remember { mutableStateOf(existingDoc?.expiryDate ?: "") }
    var notes by remember { mutableStateOf(existingDoc?.notes ?: "") }
    var isFavorite by remember { mutableStateOf(existingDoc?.isFavorite ?: false) }

    var frontUri by remember { mutableStateOf<Uri?>(null) }
    var backUri by remember { mutableStateOf<Uri?>(null) }
    var removeFront by remember { mutableStateOf(false) }
    var removeBack by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // Zero-permission Photo Picker & Storage Access Framework PDF/File Picker
    val frontPhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            frontUri = uri
            removeFront = false
        }
    }
    val backPhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            backUri = uri
            removeBack = false
        }
    }
    val frontDocPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            frontUri = uri
            removeFront = false
        }
    }
    val backDocPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            backUri = uri
            removeBack = false
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = glass.accentCyan,
        unfocusedBorderColor = glass.borderBottom,
        focusedLabelColor = glass.accentCyan,
        unfocusedLabelColor = glass.textSecondary,
        focusedTextColor = glass.textPrimary,
        unfocusedTextColor = glass.textPrimary,
        cursorColor = glass.accentCyan
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("add_edit_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = glass.textPrimary
                    )
                }
                Text(
                    text = if (existingDoc == null) "Add Document" else "Edit Document",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary
                )
            }
            IconButton(
                onClick = { isFavorite = !isFavorite },
                modifier = Modifier.testTag("add_edit_favorite_button")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Toggle favorite",
                    tint = if (isFavorite) SaffronGold else glass.textSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LiquidGlassPill(
                text = "ALL FIELDS & FILES ENCRYPTED WITH AES-256-GCM",
                accent = glass.accentEmerald,
                leadingIcon = Icons.Rounded.Lock
            )

            // Document Type Selector
            Text(
                text = "Document Type",
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IndianDocType.entries.forEach { type ->
                    val selected = type == selectedType
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) type.accentColor.copy(alpha = 0.24f)
                                else glass.glassFillSubtle
                            )
                            .border(
                                1.dp,
                                if (selected) type.accentColor else glass.borderBottom,
                                CircleShape
                            )
                            .clickable {
                                selectedType = type
                                if (existingDoc == null && title == IndianDocType.entries.firstOrNull { it.displayName == title }?.displayName) {
                                    title = type.displayName
                                }
                            }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = type.icon,
                            contentDescription = null,
                            tint = if (selected) type.accentColor else glass.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = type.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) glass.textPrimary else glass.textSecondary
                        )
                    }
                }
            }

            // Form Fields inside liquid glass card
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Label / Title") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("form_title_input")
                    )
                    OutlinedTextField(
                        value = holderName,
                        onValueChange = { holderName = it },
                        label = { Text("Holder Full Name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("form_holder_input")
                    )
                    OutlinedTextField(
                        value = primaryNumber,
                        onValueChange = { primaryNumber = it },
                        label = { Text(selectedType.primaryNumberLabel) },
                        placeholder = { Text(selectedType.primaryNumberHint) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("form_number_input")
                    )
                    OutlinedTextField(
                        value = secondaryInfo,
                        onValueChange = { secondaryInfo = it },
                        label = { Text(selectedType.secondaryLabel) },
                        placeholder = { Text(selectedType.secondaryHint) },
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = extraInfo,
                        onValueChange = { extraInfo = it },
                        label = { Text(selectedType.extraLabel) },
                        placeholder = { Text(selectedType.extraHint) },
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = issueDate,
                            onValueChange = { issueDate = it },
                            label = { Text("Issue Date") },
                            placeholder = { Text("MM/YY") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = { expiryDate = it },
                            label = { Text("Valid Till") },
                            placeholder = { Text("MM/YY") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Private Notes (encrypted)") },
                        minLines = 2,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Encrypted File Attachments Section (Front & Back)
            Text(
                text = "Encrypted File Attachments",
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary
            )

            AttachmentPickerCard(
                label = "Front Side / Primary File",
                hasExisting = !removeFront && !existingDoc?.frontFileName.isNullOrBlank(),
                selectedUri = frontUri,
                onPickImage = {
                    frontPhotoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onPickPdf = {
                    frontDocPicker.launch(arrayOf("application/pdf", "image/*"))
                },
                onClear = {
                    frontUri = null
                    removeFront = true
                },
                tagPrefix = "front"
            )

            AttachmentPickerCard(
                label = "Back Side / Secondary File (Optional)",
                hasExisting = !removeBack && !existingDoc?.backFileName.isNullOrBlank(),
                selectedUri = backUri,
                onPickImage = {
                    backPhotoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onPickPdf = {
                    backDocPicker.launch(arrayOf("application/pdf", "image/*"))
                },
                onClear = {
                    backUri = null
                    removeBack = true
                },
                tagPrefix = "back"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    val finalTitle = title.trim().ifBlank { selectedType.displayName }
                    val updatedDoc = (existingDoc ?: VaultDocument(
                        type = selectedType,
                        title = finalTitle,
                        holderName = "",
                        primaryNumber = "",
                        secondaryInfo = "",
                        extraInfo = "",
                        issueDate = "",
                        expiryDate = "",
                        notes = "",
                        isFavorite = false,
                        isExample = false
                    )).copy(
                        type = selectedType,
                        title = finalTitle,
                        holderName = holderName,
                        primaryNumber = primaryNumber,
                        secondaryInfo = secondaryInfo,
                        extraInfo = extraInfo,
                        issueDate = issueDate,
                        expiryDate = expiryDate,
                        notes = notes,
                        isFavorite = isFavorite,
                        isExample = false
                    )
                    onSave(updatedDoc, frontUri, backUri, removeFront, removeBack) { ok ->
                        isSaving = false
                        if (ok) onBack()
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = glass.accentCyan,
                    contentColor = Color(0xFF06101E)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("form_save_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = Color(0xFF06101E),
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (existingDoc == null) "Encrypt & Save Offline" else "Save Encrypted Changes",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun AttachmentPickerCard(
    label: String,
    hasExisting: Boolean,
    selectedUri: Uri?,
    onPickImage: () -> Unit,
    onPickPdf: () -> Unit,
    onClear: () -> Unit,
    tagPrefix: String
) {
    val glass = LocalLiquidGlass.current
    val attached = selectedUri != null || hasExisting

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentTint = if (attached) glass.accentEmerald else null
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (attached) Icons.Rounded.CheckCircle else Icons.Rounded.AttachFile,
                        contentDescription = null,
                        tint = if (attached) glass.accentEmerald else glass.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary
                        )
                        Text(
                            text = when {
                                selectedUri != null -> "New file ready to encrypt"
                                hasExisting -> "Encrypted file attached"
                                else -> "No file attached yet"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (attached) glass.accentEmerald else glass.textTertiary
                        )
                    }
                }
                if (attached) {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.testTag("clear_${tagPrefix}_attachment")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove attachment",
                            tint = glass.accentCoral,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPickImage,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pick_${tagPrefix}_photo"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Photo", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onPickPdf,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pick_${tagPrefix}_pdf"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("PDF / File", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
