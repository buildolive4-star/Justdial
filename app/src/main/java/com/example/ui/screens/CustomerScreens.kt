package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalHubSeedData
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.LocalHubUiState
import com.example.viewmodel.LocalHubViewModel

@Composable
fun CustomerHomeScreen(
    state: LocalHubUiState,
    vm: LocalHubViewModel,
    onOpenOwnerPortal: () -> Unit,
    onOpenCompare: () -> Unit
) {
    val context = LocalContext.current
    val approved = remember(state.businesses) { state.businesses.filter { it.status == "Approved" } }
    val featured = remember(approved) { approved.filter { it.featured } }
    val nearby = remember(approved) { approved.sortedBy { it.distanceKm }.take(4) }
    val topRated = remember(approved, state.reviews) {
        approved.sortedByDescending { vm.getRatingFor(it.id).first.toDoubleOrNull() ?: 4.5 }.take(5)
    }
    val activeCats = remember(state.categories) { state.categories.filter { it.active }.sortedBy { it.order } }
    val activeAd = state.ads.firstOrNull { it.status == "Active" }
    val isHi = state.language == "hi"
    var homeQuery by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Immersive Hero Banner with Generated Street Photography
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 250.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_localhub),
                    contentDescription = "LocalHub marketplace banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    NavyDeep.copy(alpha = 0.78f),
                                    CobaltDark.copy(alpha = 0.72f),
                                    NavyDeep.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    PillBadge(
                        text = "✨ Verified Local Directory • ${approved.size} Live Places",
                        bgColor = CrispWhite.copy(alpha = 0.2f),
                        fgColor = CrispWhite
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isHi) "अपने आस-पास के बेस्ट बिज़नेस और सेवाएँ खोजें"
                        else "Discover Trusted Local Businesses Near You",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isHi) "हज़ारों वेरीफ़ाइड दुकानें, डॉक्टर, रेस्टोरेंट और होम सर्विसेज़"
                        else "Verified shops, doctors, cafes & experts in ${state.selectedLocation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrispWhite.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CrispWhite,
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = "Search", tint = CobaltPrimary)
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(
                                value = homeQuery,
                                onValueChange = { homeQuery = it },
                                placeholder = { Text("Shops, doctors, AC repair...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { vm.executeSearch(homeQuery) }),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_search_input")
                            )
                            Button(
                                onClick = { vm.executeSearch(homeQuery) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("home_search_btn")
                            ) {
                                Text("Go")
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val quickTags = listOf("Restaurants", "Doctors", "AC Repair", "Salon", "Gym", "Interior") + state.recentSearches.take(2)
                        items(quickTags.distinct()) { tag ->
                            Surface(
                                onClick = { vm.executeSearch(tag) },
                                shape = RoundedCornerShape(999.dp),
                                color = CrispWhite.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = tag,
                                    color = CrispWhite,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sponsored Offer Card with Photo
        if (activeAd != null) {
            item {
                val adBiz = state.businesses.find { it.id == activeAd.bizId }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { vm.openBusinessDetail(activeAd.bizId) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyDeep)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (adBiz != null) {
                            Image(
                                painter = painterResource(adBiz.imageRes),
                                contentDescription = adBiz.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            PillBadge("SPONSORED OFFER", AmberSoft, AmberDark)
                            Spacer(Modifier.height(4.dp))
                            Text(activeAd.headline, style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                            Text("${activeAd.bizName} • ${activeAd.targetCity}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                        }
                        IconButton(
                            onClick = { vm.openBusinessDetail(activeAd.bizId) },
                            modifier = Modifier.background(CobaltPrimary, CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open Offer", tint = CrispWhite)
                        }
                    }
                }
            }
        }

        // Explore Categories 3-Column Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isHi) "लोकप्रिय श्रेणियाँ" else "Explore Categories", style = MaterialTheme.typography.titleLarge)
                        Text("${activeCats.size} categories available", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    FilledTonalButton(
                        onClick = { vm.selectCustomerTab(CustomerTab.CATEGORIES) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("View All", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(Modifier.height(12.dp))
                activeCats.take(9).chunked(3).forEach { rowCats ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowCats.forEach { cat ->
                            Card(
                                onClick = { vm.openCategorySearch(cat.id) },
                                modifier = Modifier.weight(1f).testTag("cat_card_${cat.id}"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(cat.bgHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(cat.emoji, fontSize = 24.sp)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        minLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Businesses Horizontal Carousel
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("⭐ Featured Businesses", style = MaterialTheme.typography.titleLarge)
                        Text("Top verified & promoted partners", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    TextButton(onClick = {
                        vm.setSearchFilter(SearchFilter.FEATURED)
                        vm.executeSearch("")
                    }) { Text("See All") }
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(featured, key = { it.id }) { biz ->
                        val (avg, cnt) = vm.getRatingFor(biz.id)
                        BusinessCard(
                            biz = biz,
                            category = vm.getCategory(biz.catId),
                            ratingAvg = avg,
                            reviewCount = cnt,
                            isFavourite = state.favourites.contains(biz.id),
                            isComparing = state.compareIds.contains(biz.id),
                            onOpenDetail = { vm.openBusinessDetail(biz.id) },
                            onToggleFav = { vm.toggleFavourite(biz.id) },
                            onToggleCompare = { vm.toggleCompare(biz.id) },
                            onCall = { vm.recordCall(biz.id); IntentActions.dialPhone(context, biz.phone) },
                            onWhatsApp = { vm.recordWhatsApp(biz.id); IntentActions.openWhatsApp(context, biz.whatsapp, biz.name) },
                            modifier = Modifier.width(305.dp)
                        )
                    }
                }
            }
        }

        // Popular Near You Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("📍 Popular Near You", style = MaterialTheme.typography.titleLarge)
                    Text("Closest verified businesses in ${state.selectedLocation}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                }
                OutlinedButton(
                    onClick = {
                        if (!state.isMapMode) vm.toggleMapMode()
                        vm.selectCustomerTab(CustomerTab.SEARCH)
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) { Text("Map 🗺️", style = MaterialTheme.typography.labelLarge) }
            }
        }

        // Nearby Business Cards
        items(nearby, key = { "near_${it.id}" }) { biz ->
            val (avg, cnt) = vm.getRatingFor(biz.id)
            BusinessCard(
                biz = biz,
                category = vm.getCategory(biz.catId),
                ratingAvg = avg,
                reviewCount = cnt,
                isFavourite = state.favourites.contains(biz.id),
                isComparing = state.compareIds.contains(biz.id),
                onOpenDetail = { vm.openBusinessDetail(biz.id) },
                onToggleFav = { vm.toggleFavourite(biz.id) },
                onToggleCompare = { vm.toggleCompare(biz.id) },
                onCall = { vm.recordCall(biz.id); IntentActions.dialPhone(context, biz.phone) },
                onWhatsApp = { vm.recordWhatsApp(biz.id); IntentActions.openWhatsApp(context, biz.whatsapp, biz.name) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Top Rated Carousel
        item {
            Column {
                Text(
                    text = "🏆 Top Rated Businesses",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(topRated, key = { "top_${it.id}" }) { biz ->
                        val (avg, cnt) = vm.getRatingFor(biz.id)
                        Card(
                            onClick = { vm.openBusinessDetail(biz.id) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.width(220.dp),
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Column {
                                Image(
                                    painter = painterResource(biz.imageRes),
                                    contentDescription = biz.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(115.dp)
                                )
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(biz.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("★ $avg ($cnt) • ${biz.distanceKm} km", style = MaterialTheme.typography.labelSmall, color = EmeraldDark)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Special Coupons & Compare Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CobaltSoft),
                border = BorderStroke(1.dp, CobaltBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🎁 Special Offers & Coupons", style = MaterialTheme.typography.titleMedium)
                        if (state.compareIds.isNotEmpty()) {
                            FilledTonalButton(onClick = onOpenCompare) {
                                Text("⚖️ Compare (${state.compareIds.size})")
                            }
                        }
                    }
                    state.coupons.filter { it.active }.forEach { coupon ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CrispWhite,
                            border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(coupon.code, style = MaterialTheme.typography.titleSmall, color = CobaltPrimary)
                                    Text("${coupon.discountPct}% OFF • ${coupon.target}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                                }
                                FilledTonalButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Coupon", coupon.code))
                                        vm.showMessage("Coupon ${coupon.code} copied!")
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) { Text("Copy", style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                }
            }
        }

        // Business Owner CTA Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDeep)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    PillBadge("FOR BUSINESS OWNERS", CobaltBorder, CobaltDark)
                    Spacer(Modifier.height(10.dp))
                    Text("Grow Your Local Business on LocalHub", style = MaterialTheme.typography.titleLarge, color = CrispWhite)
                    Spacer(Modifier.height(4.dp))
                    Text("Register your shop or service, receive instant customer enquiries & boost visibility.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onOpenOwnerPortal,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = NavyDeep),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Register Your Business Free →", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerCategoriesScreen(
    state: LocalHubUiState,
    vm: LocalHubViewModel
) {
    val filtered = remember(state.categories, state.categoryFilterQuery) {
        val q = state.categoryFilterQuery.trim().lowercase()
        state.categories.filter { it.active && (q.isBlank() || it.name.lowercase().contains(q) || it.subcategories.any { s -> s.lowercase().contains(q) }) }
            .sortedBy { it.order }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("All Business Categories", style = MaterialTheme.typography.headlineSmall)
            Text("Browse ${filtered.size} verified categories & services", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = state.categoryFilterQuery,
                onValueChange = { vm.updateCategoryFilterQuery(it) },
                placeholder = { Text("Filter categories or subcategories...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Filter") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filtered, key = { it.id }) { cat ->
            val liveCount = state.businesses.count { it.status == "Approved" && it.catId == cat.id }
            Card(
                onClick = { vm.openCategorySearch(cat.id) },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(cat.bgHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat.emoji, fontSize = 26.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleMedium)
                            Text(cat.description, style = MaterialTheme.typography.bodySmall, color = SlateMuted, maxLines = 2)
                            Spacer(Modifier.height(4.dp))
                            PillBadge("$liveCount Live Listings", CobaltSoft, CobaltDark)
                        }
                    }
                    if (cat.subcategories.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(cat.subcategories) { sub ->
                                AssistChip(
                                    onClick = { vm.executeSearch(sub) },
                                    label = { Text(sub, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerSearchScreen(
    state: LocalHubUiState,
    vm: LocalHubViewModel,
    onOpenCompare: () -> Unit
) {
    val context = LocalContext.current
    val results = remember(
        state.businesses, state.searchQuery, state.selectedCategoryId,
        state.searchFilter, state.sortOption, state.priceFilter, state.reviews
    ) {
        val q = state.searchQuery.trim().lowercase()
        val filtered = state.businesses.filter { b ->
            if (b.status != "Approved") return@filter false
            val cat = vm.getCategory(b.catId)
            val matchQ = q.isBlank() ||
                b.name.lowercase().contains(q) ||
                cat.name.lowercase().contains(q) ||
                b.subcat.lowercase().contains(q) ||
                b.address.lowercase().contains(q) ||
                b.city.lowercase().contains(q) ||
                b.pin.contains(q) ||
                b.services.any { it.name.lowercase().contains(q) }
            val matchCat = state.selectedCategoryId.isBlank() || b.catId == state.selectedCategoryId
            val matchPrice = state.priceFilter.isBlank() || b.priceRange == state.priceFilter
            val matchFilter = when (state.searchFilter) {
                SearchFilter.ALL -> true
                SearchFilter.VERIFIED -> b.verified
                SearchFilter.OPEN -> b.openNow
                SearchFilter.TOP_RATED -> (vm.getRatingFor(b.id).first.toDoubleOrNull() ?: 0.0) >= 4.5
                SearchFilter.FEATURED -> b.featured
            }
            matchQ && matchCat && matchPrice && matchFilter
        }
        when (state.sortOption) {
            SortOption.DISTANCE -> filtered.sortedBy { it.distanceKm }
            SortOption.RATING -> filtered.sortedByDescending { vm.getRatingFor(it.id).first.toDoubleOrNull() ?: 4.5 }
            SortOption.POPULAR -> filtered.sortedByDescending { it.views }
            SortOption.RELEVANCE -> {
                val prio = mapOf("platinum" to 4, "gold" to 3, "silver" to 2, "free" to 1)
                filtered.sortedByDescending { prio[it.planId] ?: 1 }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = { vm.updateSearchQuery(it) },
                            placeholder = { Text("Search business, service, PIN...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("search_page_input")
                        )
                        FilledTonalIconButton(
                            onClick = { vm.toggleMapMode() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isMapMode) Icons.Filled.ViewList else Icons.Filled.Map,
                                contentDescription = if (state.isMapMode) "List View" else "Map View"
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SearchFilter.entries) { filter ->
                            FilterChip(
                                selected = state.searchFilter == filter,
                                onClick = { vm.setSearchFilter(filter) },
                                label = { Text(filter.label) }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SortOption.entries) { sortOpt ->
                            AssistChip(
                                onClick = { vm.setSortOption(sortOpt) },
                                label = { Text(if (state.sortOption == sortOpt) "✓ ${sortOpt.label}" else sortOpt.label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${results.size} business(es) found", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.compareIds.isNotEmpty()) {
                        FilledTonalButton(onClick = onOpenCompare, modifier = Modifier.height(34.dp), contentPadding = PaddingValues(horizontal = 10.dp)) {
                            Text("⚖️ Compare (${state.compareIds.size})", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (state.searchQuery.isNotBlank() || state.selectedCategoryId.isNotBlank() || state.searchFilter != SearchFilter.ALL) {
                        TextButton(onClick = { vm.clearSearchFilters() }) {
                            Text("Clear", color = RoseDanger)
                        }
                    }
                }
            }
        }

        if (state.isMapMode) {
            item {
                InteractiveMapRadar(
                    businesses = results,
                    selectedBizId = state.selectedMapBizId,
                    locationLabel = state.selectedLocation,
                    getRating = { vm.getRatingFor(it).first },
                    onSelectPin = { vm.selectMapPin(it) },
                    onOpenDetail = { vm.openBusinessDetail(it) }
                )
            }
        } else if (results.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(32.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔍", fontSize = 36.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No matching businesses found", style = MaterialTheme.typography.titleMedium)
                        Text("Try clearing filters or searching another neighborhood.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                }
            }
        } else {
            items(results, key = { it.id }) { biz ->
                val (avg, cnt) = vm.getRatingFor(biz.id)
                BusinessCard(
                    biz = biz,
                    category = vm.getCategory(biz.catId),
                    ratingAvg = avg,
                    reviewCount = cnt,
                    isFavourite = state.favourites.contains(biz.id),
                    isComparing = state.compareIds.contains(biz.id),
                    onOpenDetail = { vm.openBusinessDetail(biz.id) },
                    onToggleFav = { vm.toggleFavourite(biz.id) },
                    onToggleCompare = { vm.toggleCompare(biz.id) },
                    onCall = { vm.recordCall(biz.id); IntentActions.dialPhone(context, biz.phone) },
                    onWhatsApp = { vm.recordWhatsApp(biz.id); IntentActions.openWhatsApp(context, biz.whatsapp, biz.name) }
                )
            }
        }
    }
}

@Composable
fun CustomerEnquiriesScreen(
    state: LocalHubUiState,
    vm: LocalHubViewModel
) {
    val uid = state.customerUser?.id
    val list = remember(state.enquiries, uid) {
        state.enquiries.filter { uid == null || it.userId == uid || it.userId == "guest" }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("My Enquiries", style = MaterialTheme.typography.headlineSmall)
                    Text("Real-time status updates from businesses", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                }
                Button(onClick = { vm.selectCustomerTab(CustomerTab.SEARCH) }) {
                    Text("+ New")
                }
            }
        }

        if (list.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(32.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("💬", fontSize = 36.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No enquiries yet", style = MaterialTheme.typography.titleMedium)
                        Text("Open any business and tap Enquire to request a quote.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                }
            }
        } else {
            items(list, key = { it.id }) { enq ->
                val statusColors = when (enq.status) {
                    "Completed" -> EmeraldSoft to EmeraldDark
                    "Cancelled" -> RoseSoft to RoseDark
                    "New" -> CobaltBorder to CobaltDark
                    else -> AmberSoft to AmberDark
                }
                Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(enq.bizName, style = MaterialTheme.typography.titleMedium)
                                Text("${enq.service} • ${enq.date} • ${enq.location}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            }
                            PillBadge(enq.status, statusColors.first, statusColors.second)
                        }
                        Text(enq.message, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { vm.openBusinessDetail(enq.bizId) }, modifier = Modifier.height(34.dp), contentPadding = PaddingValues(horizontal = 12.dp)) {
                                Text("View Business", style = MaterialTheme.typography.labelSmall)
                            }
                            if (enq.status == "New") {
                                TextButton(onClick = { vm.cancelEnquiry(enq.id) }, modifier = Modifier.height(34.dp)) {
                                    Text("Cancel", color = RoseDanger, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerProfileScreen(
    state: LocalHubUiState,
    vm: LocalHubViewModel,
    onOpenAuth: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenOwnerPortal: () -> Unit,
    onOpenAdminAuth: () -> Unit
) {
    val user = state.customerUser
    val favBusinesses = state.businesses.filter { state.favourites.contains(it.id) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var cmsModalKey by remember { mutableStateOf<String?>(null) }
    var showEditProfile by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CobaltSoft),
                border = BorderStroke(1.dp, CobaltBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(56.dp).clip(CircleShape).background(CobaltPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user?.name?.take(1)?.uppercase() ?: "G",
                                color = CrispWhite,
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user?.name ?: "Guest Explorer", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = if (user != null) "📱 ${user.mobile} • ${user.email}" else "Sign in with OTP to sync enquiries & rewards",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted
                            )
                            if (user != null) {
                                Spacer(Modifier.height(4.dp))
                                PillBadge("🎁 Code: ${user.referralCode} • ${user.rewards} Pts", AmberSoft, AmberDark)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (user != null) {
                            OutlinedButton(onClick = { showEditProfile = true }) { Text("✏️ Edit Profile") }
                            TextButton(onClick = { vm.logoutCustomer() }) { Text("Logout", color = RoseDanger) }
                        } else {
                            Button(onClick = onOpenAuth, modifier = Modifier.fillMaxWidth()) {
                                Text("Login / Sign Up with Mobile OTP")
                            }
                        }
                    }
                }
            }
        }

        // Language Toggle Card
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("🌐 App Language", style = MaterialTheme.typography.titleSmall)
                        Text(if (state.language == "hi") "हिन्दी / Hinglish" else "English", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = state.language == "en", onClick = { vm.toggleLanguage("en") }, label = { Text("EN") })
                        FilterChip(selected = state.language == "hi", onClick = { vm.toggleLanguage("hi") }, label = { Text("HI") })
                    }
                }
            }
        }

        // Saved Favourites
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("❤️ Saved Favourites (${favBusinesses.size})", style = MaterialTheme.typography.titleMedium)
                    if (favBusinesses.isEmpty()) {
                        Text("Tap the heart icon on any business to save it here.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    } else {
                        favBusinesses.forEach { b ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { vm.openBusinessDetail(b.id) }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(b.imageRes),
                                    contentDescription = b.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(b.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(b.address, style = MaterialTheme.typography.bodySmall, color = SlateMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { vm.toggleFavourite(b.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove", tint = RoseDanger)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Portals & Support
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("⚙️ Portals, Support & Legal", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = onOpenOwnerPortal, modifier = Modifier.fillMaxWidth()) {
                        Text("🏢 Business Owner Dashboard")
                    }
                    Button(
                        onClick = onOpenAdminAuth,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🛡️ Super Admin Console")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onOpenNotifications, modifier = Modifier.weight(1f)) { Text("🔔 Alerts") }
                        OutlinedButton(onClick = { showSupportDialog = true }, modifier = Modifier.weight(1f)) { Text("🎧 Support") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { cmsModalKey = "about" }, modifier = Modifier.weight(1f)) { Text("About Us") }
                        TextButton(onClick = { cmsModalKey = "privacy" }, modifier = Modifier.weight(1f)) { Text("Privacy") }
                        TextButton(onClick = { cmsModalKey = "terms" }, modifier = Modifier.weight(1f)) { Text("Terms") }
                    }
                }
            }
        }
    }

    if (showSupportDialog) {
        var subject by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text("🎧 Help & Support") },
            text = {
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Describe your issue or query") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (subject.isNotBlank()) {
                        vm.submitSupportTicket(subject)
                        showSupportDialog = false
                    }
                }) { Text("Submit Ticket") }
            },
            dismissButton = { TextButton(onClick = { showSupportDialog = false }) { Text("Cancel") } }
        )
    }

    if (cmsModalKey != null) {
        val (title, body) = when (cmsModalKey) {
            "about" -> "About LocalHub" to state.cms.about
            "privacy" -> "Privacy Policy" to state.cms.privacy
            else -> "Terms & Conditions" to state.cms.terms
        }
        AlertDialog(
            onDismissRequest = { cmsModalKey = null },
            title = { Text(title) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = { TextButton(onClick = { cmsModalKey = null }) { Text("Close") } }
        )
    }

    if (showEditProfile && user != null) {
        var name by remember { mutableStateOf(user.name) }
        var email by remember { mutableStateOf(user.email) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { vm.updateCustomerProfile(name, email); showEditProfile = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } }
        )
    }
}
