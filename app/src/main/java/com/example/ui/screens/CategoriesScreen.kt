package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DocumentCategory
import com.example.data.IndianDocType
import com.example.ui.VaultUiState
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassNativeAdCard
import com.example.ui.theme.LocalLiquidGlass

@Composable
fun CategoriesScreen(
    uiState: VaultUiState,
    adSdkInitialized: Boolean = false,
    isAdFree: Boolean = false,
    nativeAdUnitId: String = "",
    onOpenCategory: (DocumentCategory) -> Unit,
    onQuickAddType: (IndianDocType) -> Unit,
    contentPadding: PaddingValues
) {
    val glass = LocalLiquidGlass.current
    val categoryPairs = DocumentCategory.entries.chunked(2)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Indian Document Hub",
                    style = MaterialTheme.typography.headlineLarge,
                    color = glass.textPrimary
                )
                Text(
                    text = "Browse by category or tap any template to add offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        }

        // 2-column Bento Category Grid
        items(categoryPairs) { pair ->
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { category ->
                    val count = uiState.documents.count { it.type.category == category }
                    LiquidGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(118.dp)
                            .clickable { onOpenCategory(category) }
                            .testTag("category_card_${category.name.lowercase()}"),
                        accentTint = category.accent,
                        shape = RoundedCornerShape(22.dp)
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
                                        .background(category.accent.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = category.title,
                                        tint = category.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = glass.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (count == 1) "1 saved file" else "$count saved files",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Native Advanced Ad Card themed with Liquid Glass
        if (nativeAdUnitId.isNotBlank()) {
            item(key = "categories_native_ad") {
                LiquidGlassNativeAdCard(
                    adUnitId = nativeAdUnitId,
                    sdkInitialized = adSdkInitialized,
                    isAdFree = isAdFree,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    testTag = "categories_native_ad"
                )
            }
        }

        // All Indian Document Templates Catalog
        item {
            Text(
                text = "Quick Add Templates (${IndianDocType.entries.size})",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        items(IndianDocType.entries, key = { it.name }) { type ->
            val count = uiState.documents.count { it.type == type }
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable { onQuickAddType(type) }
                    .testTag("template_add_${type.name.lowercase()}"),
                shape = RoundedCornerShape(18.dp)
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
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(listOf(type.gradientStart, type.gradientEnd))
                            )
                            .border(0.8.dp, type.accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = type.icon,
                            contentDescription = type.displayName,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = type.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary
                        )
                        Text(
                            text = "${type.category.shortTitle} • ${if (count == 0) "None saved yet" else "$count saved"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(glass.accentCyan.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add ${type.displayName}",
                            tint = glass.accentCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
