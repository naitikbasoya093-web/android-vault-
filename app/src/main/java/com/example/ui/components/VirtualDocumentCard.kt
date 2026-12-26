package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IndianDocType
import com.example.data.VaultDocument
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.TricolorGreen
import com.example.ui.theme.TricolorSaffron
import com.example.ui.theme.TricolorWhite

@Composable
fun VirtualDocumentCard(
    document: VaultDocument,
    revealed: Boolean,
    flipped: Boolean = false,
    onToggleReveal: (() -> Unit)? = null,
    onCopyNumber: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    cardHeight: Dp = 204.dp,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "card_flip"
    )
    val type = document.type
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(type.gradientStart, type.gradientEnd)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        type.accentColor.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = shape
            )
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
    ) {
        // Liquid glass diagonal specular highlights inside card
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(type.accentColor.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.14f),
                    radius = w * 0.56f
                ),
                center = Offset(w * 0.88f, h * 0.14f),
                radius = w * 0.56f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(w * 0.14f, h * 0.92f),
                    radius = w * 0.46f
                ),
                center = Offset(w * 0.14f, h * 0.92f),
                radius = w * 0.46f
            )
            // Subtle curved sheen ribbon
            drawLine(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.11f), Color.Transparent)
                ),
                start = Offset(w * 0.12f, h),
                end = Offset(w * 0.65f, 0f),
                strokeWidth = 64.dp.toPx()
            )
        }

        if (rotation <= 90f) {
            // FRONT FACE
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = if (compact) 14.dp else 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Column {
                    if (type.showTricolorLine) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(CircleShape)
                        ) {
                            Box(modifier = Modifier.weight(1f).fillMaxSize().background(TricolorSaffron.copy(alpha = 0.9f)))
                            Box(modifier = Modifier.weight(1f).fillMaxSize().background(TricolorWhite.copy(alpha = 0.85f)))
                            Box(modifier = Modifier.weight(1f).fillMaxSize().background(TricolorGreen.copy(alpha = 0.9f)))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(type.accentColor.copy(alpha = 0.22f))
                                    .border(0.8.dp, type.accentColor.copy(alpha = 0.5f), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = type.icon,
                                    contentDescription = type.displayName,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = type.subtitleLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = type.accentColor.copy(alpha = 0.95f),
                                    maxLines = 1
                                )
                                Text(
                                    text = document.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (document.isExample) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .border(0.6.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "EXAMPLE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                            if (document.isFavorite) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Favorite",
                                    tint = SaffronGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (type == IndianDocType.DEBIT_CARD || type == IndianDocType.CREDIT_CARD) {
                                Icon(
                                    imageVector = Icons.Rounded.Contactless,
                                    contentDescription = "Contactless card",
                                    tint = Color.White.copy(alpha = 0.78f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Middle: Chip + Number + Reveal/Copy
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if ((type == IndianDocType.DEBIT_CARD || type == IndianDocType.CREDIT_CARD) && !compact) {
                        EmvChipGraphic()
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (revealed) document.primaryNumber.ifBlank { "Not added" } else document.maskedPrimaryNumber(),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (compact) 15.sp else 17.sp,
                            letterSpacing = 1.4.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (onToggleReveal != null) {
                                IconButton(
                                    onClick = onToggleReveal,
                                    modifier = Modifier.testTag("card_reveal_toggle_${document.id}")
                                ) {
                                    Icon(
                                        imageVector = if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (revealed) "Hide number" else "Reveal number",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            if (onCopyNumber != null && document.primaryNumber.isNotBlank()) {
                                IconButton(
                                    onClick = onCopyNumber,
                                    modifier = Modifier.testTag("card_copy_number_${document.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy number",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Footer: Holder + Expiry + Attachment badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HOLDER",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color.White.copy(alpha = 0.56f)
                        )
                        Text(
                            text = document.holderName.ifBlank { "—" },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.94f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (document.hasAttachments) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AttachFile,
                                    contentDescription = "Has encrypted file",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "FILE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color.White
                                )
                            }
                        }
                        if (document.expiryDate.isNotBlank()) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "VALID",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color.White.copy(alpha = 0.56f)
                                )
                                Text(
                                    text = document.expiryDate,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.92f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // BACK FACE (mirrored so text reads naturally when flipped 180 deg)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "AES Encrypted",
                            tint = type.accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "AES-256 ENCRYPTED BACK",
                            style = MaterialTheme.typography.labelSmall,
                            color = type.accentColor
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Flip,
                        contentDescription = "Tap to flip front",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Magnetic strip styling for bank cards
                if (type == IndianDocType.DEBIT_CARD || type == IndianDocType.CREDIT_CARD) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackDetailRow(
                        label = type.secondaryLabel,
                        value = if (revealed) document.secondaryInfo.ifBlank { "—" } else "•••••• ••••••"
                    )
                    BackDetailRow(
                        label = type.extraLabel,
                        value = if (revealed) document.extraInfo.ifBlank { "—" } else "••• ••••"
                    )
                    if (document.issueDate.isNotBlank()) {
                        BackDetailRow(label = "ISSUED", value = document.issueDate)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (revealed) "Showing decrypted details" else "Tap eye icon to reveal values",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.62f)
                    )
                    Text(
                        text = "OFFLINE VAULT",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White.copy(alpha = 0.45f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BackDetailRow(label: String, value: String) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = Color.White.copy(alpha = 0.56f)
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.94f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmvChipGraphic() {
    Canvas(
        modifier = Modifier
            .width(34.dp)
            .height(24.dp)
    ) {
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFFFDE68A), Color(0xFFD99A2E), Color(0xFFFBE29F))
            ),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )
        val stroke = Stroke(width = 1.dp.toPx())
        val lineColor = Color(0xFF784E10).copy(alpha = 0.55f)
        drawLine(lineColor, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), stroke.width)
        drawLine(lineColor, Offset(size.width * 0.35f, 0f), Offset(size.width * 0.35f, size.height), stroke.width)
        drawLine(lineColor, Offset(size.width * 0.65f, 0f), Offset(size.width * 0.65f, size.height), stroke.width)
        drawRoundRect(
            color = lineColor,
            topLeft = Offset(size.width * 0.3f, size.height * 0.25f),
            size = Size(size.width * 0.4f, size.height * 0.5f),
            cornerRadius = CornerRadius(2.dp.toPx()),
            style = stroke
        )
    }
}
