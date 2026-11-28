package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BusinessItem
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.LocalHubUiState
import com.example.viewmodel.LocalHubViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDetailScreen(
    biz: BusinessItem,
    state: LocalHubUiState,
    vm: LocalHubViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val cat = vm.getCategory(biz.catId)
    val (avg, count) = vm.getRatingFor(biz.id)
    val reviews = remember(state.reviews, biz.id) { state.reviews.filter { it.bizId == biz.id && it.status == "Approved" } }
    val isFav = state.favourites.contains(biz.id)

    var showEnquiryDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(biz.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.toggleFavourite(biz.id) }) {
                        Icon(
                            if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favourite",
                            tint = if (isFav) RoseDanger else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { IntentActions.shareBusiness(context, biz) }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(230.dp)) {
                    Image(
                        painter = painterResource(biz.imageRes),
                        contentDescription = biz.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
                    )
                    Row(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (biz.verified) PillBadge("✓ Verified", CobaltBorder, CobaltDark)
                        if (biz.featured) PillBadge("⭐ Featured", AmberSoft, AmberDark)
                        PillBadge(
                            if (biz.openNow) "Open Now" else "Closed",
                            if (biz.openNow) EmeraldSoft else RoseSoft,
                            if (biz.openNow) EmeraldDark else RoseDark
                        )
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PillBadge("${cat.emoji} ${cat.name} › ${biz.subcat}", SlateLight, SlateMuted)
                    Text("${biz.emoji} ${biz.name}", style = MaterialTheme.typography.headlineMedium)
                    Text("📍 ${biz.address}, ${biz.city} - ${biz.pin} (${biz.distanceKm} km)", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(color = EmeraldSuccess, shape = RoundedCornerShape(8.dp)) {
                            Text("★ $avg ($count Reviews)", color = CrispWhite, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                        Text("👁️ ${biz.views} Profile Views", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                }
            }

            // Quick Actions Row
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.recordCall(biz.id); IntentActions.dialPhone(context, biz.phone) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Call")
                        }
                        Button(
                            onClick = { vm.recordWhatsApp(biz.id); IntentActions.openWhatsApp(context, biz.whatsapp, biz.name) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("WhatsApp")
                        }
                        FilledTonalButton(onClick = { showEnquiryDialog = true }, modifier = Modifier.weight(1f)) {
                            Text("Enquire")
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { IntentActions.openMaps(context, biz.address, biz.city) }, modifier = Modifier.weight(1f)) {
                            Text("🗺️ Directions")
                        }
                        OutlinedButton(onClick = { showQrDialog = true }, modifier = Modifier.weight(1f)) {
                            Text("📱 QR Profile")
                        }
                    }
                }
            }

            item {
                Surface(
                    color = SlateLight,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Text(biz.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                }
            }

            if (biz.offers.isNotEmpty()) {
                item {
                    Surface(
                        color = AmberSoft,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("🏷️ Active Offers", style = MaterialTheme.typography.titleSmall, color = AmberDark)
                            biz.offers.forEach { offer ->
                                Text("• $offer", style = MaterialTheme.typography.bodySmall, color = AmberDark)
                            }
                        }
                    }
                }
            }

            // Contact & Hours
            item {
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("📞 Contact & Schedule", style = MaterialTheme.typography.titleMedium)
                        Text("Phone: ${biz.phone}", style = MaterialTheme.typography.bodySmall)
                        if (biz.email.isNotBlank()) Text("Email: ${biz.email}", style = MaterialTheme.typography.bodySmall)
                        if (biz.website.isNotBlank()) Text("Website: ${biz.website}", style = MaterialTheme.typography.bodySmall)
                        Text("Hours: ${biz.hours}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        if (biz.gst.isNotBlank()) Text("GSTIN: ${biz.gst}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        biz.schedule.entries.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { (d, h) ->
                                    Text("$d: $h", style = MaterialTheme.typography.labelSmall, color = SlateMuted, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Services & Products
            if (biz.services.isNotEmpty() || biz.products.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (biz.services.isNotEmpty()) {
                                Text("🛠️ Services & Pricing", style = MaterialTheme.typography.titleMedium)
                                biz.services.forEach { s ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(s.name, style = MaterialTheme.typography.bodySmall)
                                        Text(s.price, style = MaterialTheme.typography.labelLarge, color = CobaltPrimary)
                                    }
                                    HorizontalDivider(color = SlateLight)
                                }
                            }
                            if (biz.products.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text("📦 Products", style = MaterialTheme.typography.titleMedium)
                                biz.products.forEach { p ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(p.name, style = MaterialTheme.typography.bodySmall)
                                        Text(p.price, style = MaterialTheme.typography.labelLarge, color = EmeraldDark)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // FAQs
            if (biz.faqs.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("❓ Frequently Asked Questions", style = MaterialTheme.typography.titleMedium)
                            biz.faqs.forEach { faq ->
                                Text("Q: ${faq.question}", style = MaterialTheme.typography.titleSmall)
                                Text("A: ${faq.answer}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            }
                        }
                    }
                }
            }

            // Reviews Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⭐ Customer Reviews (${reviews.size})", style = MaterialTheme.typography.titleLarge)
                    Button(onClick = { showReviewDialog = true }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                        Text("+ Write Review", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            items(reviews, key = { it.id }) { rev ->
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SlateBorder)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(rev.userName, style = MaterialTheme.typography.titleSmall)
                                PillBadge("★ ${rev.rating}", EmeraldSoft, EmeraldDark)
                                if (rev.hasPhoto) PillBadge("📷 Photo", SlateLight, SlateMuted)
                            }
                            TextButton(onClick = { vm.reportReview(rev.id) }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text(if (rev.reported) "Flagged" else "🚩 Report", style = MaterialTheme.typography.labelSmall, color = RoseDanger)
                            }
                        }
                        Text(rev.text, style = MaterialTheme.typography.bodySmall)
                        Text(rev.date, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                    }
                }
            }
        }
    }

    if (showEnquiryDialog) {
        EnquiryDialog(
            biz = biz,
            defaultName = state.customerUser?.name ?: "",
            defaultMobile = state.customerUser?.mobile ?: "",
            defaultLocation = state.selectedLocation,
            onSubmit = { n, m, srv, loc, msg -> vm.submitEnquiry(biz.id, n, m, srv, loc, msg) },
            onDismiss = { showEnquiryDialog = false }
        )
    }

    if (showReviewDialog) {
        ReviewDialog(
            bizName = biz.name,
            onSubmit = { r, txt, photo -> vm.submitReview(biz.id, r, txt, photo) },
            onDismiss = { showReviewDialog = false }
        )
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("QR Business Profile") },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    QrProfileMatrix(bizId = biz.id)
                    Text(biz.name, style = MaterialTheme.typography.titleMedium)
                    Text("${biz.address}, ${biz.city}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                }
            },
            confirmButton = { Button(onClick = { showQrDialog = false }) { Text("Done") } }
        )
    }
}
