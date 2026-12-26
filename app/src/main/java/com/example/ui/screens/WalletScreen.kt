package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.VaultDocument
import com.example.ui.VaultUiState
import com.example.ui.components.LiquidGlassBannerAd
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VirtualDocumentCard
import com.example.ui.theme.LocalLiquidGlass

@Composable
fun WalletScreen(
    uiState: VaultUiState,
    adSdkInitialized: Boolean = false,
    isAdFree: Boolean = false,
    bannerAdUnitId: String = "",
    onOpenDocument: (VaultDocument) -> Unit,
    onCopyNumber: (VaultDocument) -> Unit,
    onAddCard: () -> Unit,
    contentPadding: PaddingValues
) {
    val glass = LocalLiquidGlass.current
    val walletDocs = remember(uiState.documents) {
        uiState.documents.filter { it.type.isWalletCard }
    }
    var flippedIds by remember { mutableStateOf(setOf<Long>()) }
    var revealedIds by remember { mutableStateOf(setOf<Long>()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Encrypted Wallet",
                        style = MaterialTheme.typography.headlineLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = "Tap any card to flip front/back • Eye icon reveals numbers",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }
        }

        if (walletDocs.isEmpty()) {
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
                            imageVector = Icons.Rounded.CreditCard,
                            contentDescription = null,
                            tint = glass.accentCyan,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "No Wallet Cards Yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary
                        )
                        Text(
                            text = "Add Aadhaar, PAN, Debit/Credit Cards, Passbook, or Driving Licence to keep them ready offline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )
                        Button(
                            onClick = onAddCard,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = glass.accentCyan,
                                contentColor = Color(0xFF06101E)
                            )
                        ) {
                            Text("Add Card")
                        }
                    }
                }
            }
        } else {
            items(walletDocs, key = { "wallet_${it.id}" }) { doc ->
                val isFlipped = doc.id in flippedIds
                val isRevealed = doc.id in revealedIds
                Column(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    VirtualDocumentCard(
                        document = doc,
                        revealed = isRevealed,
                        flipped = isFlipped,
                        onToggleReveal = {
                            revealedIds = if (isRevealed) revealedIds - doc.id else revealedIds + doc.id
                        },
                        onCopyNumber = { onCopyNumber(doc) },
                        onClick = {
                            flippedIds = if (isFlipped) flippedIds - doc.id else flippedIds + doc.id
                        },
                        cardHeight = 206.dp,
                        modifier = Modifier.testTag("wallet_card_${doc.id}")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                flippedIds = if (isFlipped) flippedIds - doc.id else flippedIds + doc.id
                            },
                            modifier = Modifier.testTag("wallet_flip_${doc.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flip,
                                contentDescription = null,
                                tint = glass.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isFlipped) "  Show Front" else "  Flip Back",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.textSecondary
                            )
                        }
                        TextButton(
                            onClick = { onOpenDocument(doc) },
                            modifier = Modifier.testTag("wallet_open_${doc.id}")
                        ) {
                            Text(
                                text = "Details & Files →",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.accentCyan
                            )
                        }
                    }
                }
            }
        }

        if (bannerAdUnitId.isNotBlank()) {
            item(key = "wallet_banner_ad") {
                LiquidGlassBannerAd(
                    adUnitId = bannerAdUnitId,
                    sdkInitialized = adSdkInitialized,
                    isAdFree = isAdFree,
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .padding(horizontal = 20.dp),
                    testTag = "wallet_banner_ad"
                )
            }
        }
    }
}
