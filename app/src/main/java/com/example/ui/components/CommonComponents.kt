package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BusinessItem
import com.example.model.CategoryItem
import com.example.ui.theme.*
import kotlin.math.abs

object IntentActions {
    fun dialPhone(context: Context, phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.trim()}"))
        context.startActivity(intent)
    }

    fun openWhatsApp(context: Context, whatsapp: String, bizName: String) {
        val clean = whatsapp.filter { it.isDigit() }
        val uri = Uri.parse("https://wa.me/$clean?text=${Uri.encode("Hi $bizName, found you on LocalHub!")}")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
    }

    fun openMaps(context: Context, address: String, city: String) {
        val uri = Uri.parse("geo:0,0?q=${Uri.encode("$address, $city")}")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
    }

    fun shareBusiness(context: Context, biz: BusinessItem) {
        val shareText = "${biz.name} (${biz.hours})\n${biz.address}, ${biz.city}\nCall: ${biz.phone}\nDiscover on LocalHub!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share ${biz.name}"))
    }
}

@Composable
fun PillBadge(
    text: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = fgColor,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun BusinessCard(
    biz: BusinessItem,
    category: CategoryItem,
    ratingAvg: String,
    reviewCount: Int,
    isFavourite: Boolean,
    isComparing: Boolean,
    onOpenDetail: () -> Unit,
    onToggleFav: () -> Unit,
    onToggleCompare: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("biz_card_${biz.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clickable(onClick = onOpenDetail)
            ) {
                Image(
                    painter = painterResource(id = biz.imageRes),
                    contentDescription = biz.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Top and bottom subtle scrims
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.38f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (biz.featured) {
                            PillBadge("⭐ Featured", AmberSoft, AmberDark)
                        }
                        if (biz.verified) {
                            PillBadge("✓ Verified", CobaltBorder, CobaltDark)
                        }
                    }
                    Surface(
                        onClick = onToggleFav,
                        shape = CircleShape,
                        color = CrispWhite.copy(alpha = 0.94f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("fav_btn_${biz.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isFavourite) "Remove favourite" else "Save favourite",
                                tint = if (isFavourite) RoseDanger else SlateMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Floating Emoji / Crest badge at bottom-left
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CrispWhite,
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, CrispWhite),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 14.dp, bottom = 10.dp)
                        .size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(biz.emoji, fontSize = 22.sp)
                    }
                }

                // Open status chip at bottom-right
                PillBadge(
                    text = if (biz.openNow) "● Open Now" else "● Closed",
                    bgColor = if (biz.openNow) EmeraldSoft else RoseSoft,
                    fgColor = if (biz.openNow) EmeraldDark else RoseDark,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 12.dp)
                )
            }

            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = biz.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenDetail)
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = EmeraldSuccess,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "★ $ratingAvg ($reviewCount)",
                            color = CrispWhite,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PillBadge("${category.emoji} ${category.name}", SlateLight, SlateMuted)
                    Text(
                        text = "📍 ${biz.distanceKm} km • ${biz.priceRange}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${biz.address}, ${biz.city}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = biz.offers.firstOrNull()?.let { "🏷️ $it" } ?: "🕒 ${biz.hours}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CobaltPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onToggleCompare,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isComparing) "✓ Compare" else "+ Compare",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onCall,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Call", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Call", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                    Button(
                        onClick = onWhatsApp,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = CrispWhite),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = "WhatsApp", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("WhatsApp", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                    Button(
                        onClick = onOpenDetail,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text("Details", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveMapRadar(
    businesses: List<BusinessItem>,
    selectedBizId: String?,
    locationLabel: String,
    getRating: (String) -> String,
    onSelectPin: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFEEF2F6))
                .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
        ) {
            val mapW = maxWidth
            val mapH = maxHeight
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 36.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(Color(0xFFE2E8F0), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color(0xFFE2E8F0), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    y += step
                }
                // Main roads
                drawRect(Color(0xFFCBD5E1).copy(alpha = 0.65f), Offset(0f, size.height * 0.35f), Size(size.width, 12.dp.toPx()))
                drawRect(Color(0xFFCBD5E1).copy(alpha = 0.55f), Offset(0f, size.height * 0.70f), Size(size.width, 9.dp.toPx()))
                drawRect(Color(0xFFCBD5E1).copy(alpha = 0.65f), Offset(size.width * 0.45f, 0f), Size(12.dp.toPx(), size.height))
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CrispWhite,
                shadowElevation = 3.dp,
                modifier = Modifier.padding(10.dp)
            ) {
                Text(
                    text = "📍 $locationLabel • Radar",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            businesses.forEach { b ->
                val isSelected = b.id == selectedBizId
                Surface(
                    onClick = { onSelectPin(b.id) },
                    shape = RoundedCornerShape(999.dp),
                    color = if (isSelected) NavyDeep else CobaltPrimary,
                    border = BorderStroke(2.dp, CrispWhite),
                    shadowElevation = if (isSelected) 8.dp else 4.dp,
                    modifier = Modifier
                        .offset(x = (mapW - 96.dp) * b.mapX, y = (mapH - 42.dp) * b.mapY)
                ) {
                    Text(
                        text = "${b.emoji} ★${getRating(b.id)}",
                        color = CrispWhite,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
        }

        val activePin = businesses.find { it.id == selectedBizId } ?: businesses.firstOrNull()
        if (activePin != null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(activePin.imageRes),
                        contentDescription = activePin.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activePin.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${activePin.distanceKm} km • ${activePin.address}", style = MaterialTheme.typography.bodySmall, color = SlateMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = { onOpenDetail(activePin.id) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("View Profile", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QrProfileMatrix(bizId: String, modifier: Modifier = Modifier) {
    val seed = abs(bizId.hashCode())
    Canvas(
        modifier = modifier
            .size(168.dp)
            .background(CrispWhite, RoundedCornerShape(14.dp))
            .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        val cells = 11
        val cellSize = size.width / cells
        for (y in 0 until cells) {
            for (x in 0 until cells) {
                val corner = (x < 3 && y < 3) || (x > 7 && y < 3) || (x < 3 && y > 7)
                val bit = ((x * 7 + y * 13 + seed) % 3) == 0
                if (corner || bit) {
                    drawRoundRect(
                        color = NavyDeep,
                        topLeft = Offset(x * cellSize, y * cellSize),
                        size = Size(cellSize * 0.86f, cellSize * 0.86f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyticsBarChart(
    pairs: List<Pair<String, Int>>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = (pairs.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            pairs.forEach { (label, value) ->
                val frac = value.toFloat() / maxVal.toFloat()
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = value.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SlateMuted
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height((95 * frac).coerceAtLeast(8f).dp)
                            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                            .background(barColor)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = SlateMuted
                    )
                }
            }
        }
    }
}
