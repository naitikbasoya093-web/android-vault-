package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DocumentCategory
import com.example.data.VaultDocument
import com.example.data.formatBytesCompact
import com.example.ui.VaultUiState
import com.example.ui.components.LiquidGlassBannerAd
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.VirtualDocumentCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.SaffronGold

@Composable
fun VaultHomeScreen(
    uiState: VaultUiState,
    adSdkInitialized: Boolean = false,
    isAdFree: Boolean = false,
    bannerAdUnitId: String = "",
    onSearchChange: (String) -> Unit,
    onSelectCategory: (DocumentCategory?) -> Unit,
    onToggleFavorites: () -> Unit,
    onToggleGridView: () -> Unit,
    onOpenDocument: (VaultDocument) -> Unit,
    onCopyNumber: (VaultDocument) -> Unit,
    onAddDocument: () -> Unit,
    onLockNow: () -> Unit,
    contentPadding: PaddingValues
) {
    val glass = LocalLiquidGlass.current
    var revealedCardIds by remember { mutableStateOf(setOf<Long>()) }

    val featuredCards = remember(uiState.documents) {
        uiState.documents.filter { it.type.isWalletCard }.take(6)
    }
    val totalEncryptedBytes = remember(uiState.documents) {
        uiState.documents.sumOf { it.totalAttachmentBytes }
    }
    val attachmentCount = remember(uiState.documents) {
        uiState.documents.count { it.hasAttachments }
    }

    val showPinnedBanner = bannerAdUnitId.isNotBlank() && adSdkInitialized && !isAdFree

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + if (showPinnedBanner) 186.dp else 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Android Vault",
                        style = MaterialTheme.typography.headlineLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = uiState.cloudSyncMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onAddDocument,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(glass.accentCyan.copy(alpha = 0.16f))
                            .border(1.dp, glass.accentCyan.copy(alpha = 0.4f), CircleShape)
                            .testTag("home_add_icon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add document",
                            tint = glass.accentCyan
                        )
                    }
                    IconButton(
                        onClick = onLockNow,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(glass.glassFillSubtle)
                            .border(1.dp, glass.borderBottom, CircleShape)
                            .testTag("home_lock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Lock vault now",
                            tint = glass.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Security Summary Liquid Glass Banner
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                accentTint = glass.accentCyan,
                strong = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidGlassPill(
                            text = "CLOUD SYNC • AES-256",
                            accent = glass.accentEmerald,
                            leadingIcon = Icons.Rounded.Shield
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            StatBlock(
                                value = uiState.documents.size.toString(),
                                label = "Documents"
                            )
                            StatBlock(
                                value = attachmentCount.toString(),
                                label = "Files"
                            )
                            StatBlock(
                                value = formatBytesCompact(totalEncryptedBytes),
                                label = "Encrypted"
                            )
                        }
                    }
                }
            }
        }

        // Glass Search Bar + View Toggle
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search documents",
                            tint = glass.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search Aadhaar, PAN, cards, bank...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.textTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = onSearchChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = glass.textPrimary
                                ),
                                cursorBrush = SolidColor(glass.accentCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_search_input")
                            )
                        }
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("home_search_clear")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = glass.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorites,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (uiState.favoritesOnly) SaffronGold.copy(alpha = 0.2f)
                            else glass.glassFillSubtle
                        )
                        .border(
                            1.dp,
                            if (uiState.favoritesOnly) SaffronGold.copy(alpha = 0.55f)
                            else glass.borderBottom,
                            RoundedCornerShape(16.dp)
                        )
                        .testTag("home_favorites_toggle")
                ) {
                    Icon(
                        imageVector = if (uiState.favoritesOnly) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Filter favorites",
                        tint = if (uiState.favoritesOnly) SaffronGold else glass.textSecondary
                    )
                }

                IconButton(
                    onClick = onToggleGridView,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(glass.glassFillSubtle)
                        .border(1.dp, glass.borderBottom, RoundedCornerShape(16.dp))
                        .testTag("home_layout_toggle")
                ) {
                    Icon(
                        imageVector = if (uiState.isGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                        contentDescription = "Switch list or grid view",
                        tint = glass.textSecondary
                    )
                }
            }
        }

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipGlass(
                    label = "All",
                    selected = uiState.selectedCategory == null,
                    accent = glass.accentCyan,
                    onClick = { onSelectCategory(null) },
                    testTag = "filter_all"
                )
                DocumentCategory.entries.forEach { category ->
                    FilterChipGlass(
                        label = category.shortTitle,
                        selected = uiState.selectedCategory == category,
                        accent = category.accent,
                        onClick = {
                            onSelectCategory(if (uiState.selectedCategory == category) null else category)
                        },
                        testTag = "filter_${category.name.lowercase()}"
                    )
                }
            }
        }

        // Featured Quick Cards Carousel (only when unfiltered)
        if (featuredCards.isNotEmpty() && uiState.searchQuery.isEmpty() && uiState.selectedCategory == null && !uiState.favoritesOnly) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick Access Cards",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary
                        )
                        Text(
                            text = "Swipe →",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textTertiary
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(featuredCards, key = { "featured_${it.id}" }) { doc ->
                            val isRevealed = doc.id in revealedCardIds
                            VirtualDocumentCard(
                                document = doc,
                                revealed = isRevealed,
                                compact = true,
                                cardHeight = 178.dp,
                                onToggleReveal = {
                                    revealedCardIds = if (isRevealed) revealedCardIds - doc.id else revealedCardIds + doc.id
                                },
                                onCopyNumber = { onCopyNumber(doc) },
                                onClick = { onOpenDocument(doc) },
                                modifier = Modifier.width(304.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section Heading
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiState.selectedCategory?.title ?: if (uiState.favoritesOnly) "Favorite Documents" else "All Documents",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary
                )
                Text(
                    text = "${uiState.filteredDocuments.size} items",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textTertiary
                )
            }
        }

        // Empty State or Documents List/Grid
        if (uiState.filteredDocuments.isEmpty()) {
            item {
                LiquidGlassCard(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = glass.accentCyan.copy(alpha = 0.7f),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = if (uiState.documents.isEmpty()) "Your Vault Is Empty" else "No Matching Documents",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary
                        )
                        Text(
                            text = if (uiState.documents.isEmpty()) {
                                "Add your Aadhaar, PAN, debit/credit cards, bank passbook, or PDF files — everything stays encrypted locally."
                            } else {
                                "Try clearing your search or switching category filter."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onAddDocument,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = glass.accentCyan,
                                contentColor = Color(0xFF06101E)
                            ),
                            modifier = Modifier.testTag("empty_add_doc_button")
                        ) {
                            Text("Add First Document")
                        }
                    }
                }
            }
        } else if (uiState.isGridView) {
            val rows = uiState.filteredDocuments.chunked(2)
            items(rows) { rowDocs ->
                Row(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowDocs.forEach { doc ->
                        DocumentGridTile(
                            doc = doc,
                            onClick = { onOpenDocument(doc) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowDocs.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(uiState.filteredDocuments, key = { it.id }) { doc ->
                val isRevealed = doc.id in revealedCardIds
                DocumentListRow(
                    doc = doc,
                    revealed = isRevealed,
                    onToggleReveal = {
                        revealedCardIds = if (isRevealed) revealedCardIds - doc.id else revealedCardIds + doc.id
                    },
                    onClick = { onOpenDocument(doc) },
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 20.dp)
                )
            }
        }
    }

    // Pinned Banner Ad at the bottom of the main screen (clears floating bottom dock)
    if (showPinnedBanner) {
        LiquidGlassBannerAd(
            adUnitId = bannerAdUnitId,
            sdkInitialized = adSdkInitialized,
            isAdFree = isAdFree,
            compact = true,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = contentPadding.calculateBottomPadding() + 92.dp),
            testTag = "home_banner_ad"
        )
    }
    }
}

@Composable
private fun StatBlock(value: String, label: String) {
    val glass = LocalLiquidGlass.current
    Column {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = glass.textPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary
        )
    }
}

@Composable
private fun FilterChipGlass(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val glass = LocalLiquidGlass.current
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(
                if (selected) accent.copy(alpha = if (glass.isDark) 0.24f else 0.18f)
                else glass.glassFillSubtle.copy(alpha = if (glass.isDark) 0.12f else 0.72f)
            )
            .border(
                width = 1.dp,
                color = if (selected) accent.copy(alpha = 0.75f) else glass.borderBottom,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) (if (glass.isDark) Color.White else accent) else glass.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun DocumentListRow(
    doc: VaultDocument,
    revealed: Boolean,
    onToggleReveal: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("doc_row_${doc.id}"),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(doc.type.gradientStart, doc.type.gradientEnd)
                        )
                    )
                    .border(1.dp, doc.type.accentColor.copy(alpha = 0.45f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = doc.type.icon,
                    contentDescription = doc.type.displayName,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (doc.isExample) {
                        Text(
                            text = "EXAMPLE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = glass.accentGold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(glass.accentGold.copy(alpha = 0.14f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (doc.isFavorite) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Favorite",
                            tint = SaffronGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = if (revealed) doc.primaryNumber.ifBlank { doc.type.displayName } else doc.maskedPrimaryNumber(),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = glass.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = doc.type.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = doc.type.accentColor
                    )
                    if (doc.hasAttachments) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AttachFile,
                                contentDescription = "Encrypted file attached",
                                tint = glass.accentEmerald,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = formatBytesCompact(doc.totalAttachmentBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.accentEmerald
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onToggleReveal,
                modifier = Modifier.testTag("doc_row_reveal_${doc.id}")
            ) {
                Icon(
                    imageVector = if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (revealed) "Mask number" else "Reveal number",
                    tint = glass.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun DocumentGridTile(
    doc: VaultDocument,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    LiquidGlassCard(
        modifier = modifier
            .height(146.dp)
            .clickable(onClick = onClick)
            .testTag("doc_grid_${doc.id}"),
        shape = RoundedCornerShape(20.dp),
        accentTint = doc.type.accentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(listOf(doc.type.gradientStart, doc.type.gradientEnd))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = doc.type.icon,
                        contentDescription = doc.type.displayName,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (doc.hasAttachments) {
                    Icon(
                        imageVector = Icons.Rounded.AttachFile,
                        contentDescription = "Has attachment",
                        tint = glass.accentEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                } else if (doc.isFavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Favorite",
                        tint = SaffronGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = doc.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = doc.maskedPrimaryNumber(),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = glass.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (doc.isExample) "EXAMPLE • ${doc.type.category.shortTitle}" else doc.type.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (doc.isExample) glass.accentGold else doc.type.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
