package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.AdminTab
import com.example.ui.components.AnalyticsBarChart
import com.example.ui.components.PillBadge
import com.example.ui.theme.*
import com.example.viewmodel.LocalHubUiState
import com.example.viewmodel.LocalHubViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    state: LocalHubUiState,
    vm: LocalHubViewModel
) {
    BackHandler { vm.switchToCustomerPortal() }
    val pendingCount = state.businesses.count { it.status == "Pending" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🛡️ Super Admin Console", style = MaterialTheme.typography.titleMedium)
                        Text(state.adminTab.label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { vm.switchToCustomerPortal() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Customer App")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.logoutAdmin() }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = RoseDanger)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AdminTab.entries) { tab ->
                    val selected = state.adminTab == tab
                    val label = if (tab == AdminTab.APPROVALS && pendingCount > 0) "${tab.label} ($pendingCount)" else tab.label
                    Button(
                        onClick = { vm.selectAdminTab(tab) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) NavyDeep else SlateLight,
                            contentColor = if (selected) CrispWhite else NavyDeep
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            HorizontalDivider()

            when (state.adminTab) {
                AdminTab.DASHBOARD -> AdminDashboardSection(state)
                AdminTab.APPROVALS -> AdminApprovalsSection(state, vm)
                AdminTab.BUSINESSES -> AdminBusinessesSection(state, vm)
                AdminTab.CATEGORIES -> AdminCategoriesSection(state, vm)
                AdminTab.ENQUIRIES -> AdminEnquiriesSection(state)
                AdminTab.REVIEWS -> AdminReviewsSection(state, vm)
                AdminTab.PAYMENTS -> AdminPaymentsSection(state)
                AdminTab.ADS_COUPONS -> AdminAdsCouponsSection(state, vm)
                AdminTab.CMS_SUPPORT -> AdminCmsSupportSection(state, vm)
                AdminTab.SETTINGS -> AdminSettingsSection(state, vm)
            }
        }
    }
}

@Composable
private fun AdminDashboardSection(state: LocalHubUiState) {
    val totalRev = state.payments.filter { it.status == "Success" }.sumOf { it.amount }
    val approved = state.businesses.count { it.status == "Approved" }
    val pending = state.businesses.count { it.status == "Pending" }
    val custs = state.users.count { it.role == "customer" }
    val owners = state.users.count { it.role == "owner" }
    val paidBiz = state.businesses.count { it.planId != "free" }

    val metrics = listOf(
        "Customers" to custs.toString(),
        "Business Owners" to owners.toString(),
        "Approved / Pending" to "$approved / $pending",
        "Total Revenue" to "₹$totalRev",
        "Paid Subscriptions" to paidBiz.toString(),
        "Enquiries" to state.enquiries.size.toString(),
        "Reviews" to state.reviews.size.toString(),
        "Support Tickets" to state.tickets.size.toString()
    )

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(metrics.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (lbl, valTxt) ->
                    Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SlateBorder)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            Spacer(Modifier.height(4.dp))
                            Text(valTxt, style = MaterialTheme.typography.titleLarge, color = CobaltPrimary)
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📊 Monthly Revenue Growth (₹)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    AnalyticsBarChart(
                        pairs = listOf("Jul" to 4200, "Aug" to 6800, "Sep" to 9400, "Oct" to 12500, "Nov" to totalRev),
                        barColor = CobaltPrimary
                    )
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📈 Category Distribution", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    AnalyticsBarChart(
                        pairs = state.categories.take(5).map { c ->
                            c.name.substringBefore(" ") to (state.businesses.count { it.catId == c.id } * 20 + 10)
                        },
                        barColor = EmeraldSuccess
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminApprovalsSection(state: LocalHubUiState, vm: LocalHubViewModel) {
    val pend = state.businesses.filter { it.status == "Pending" }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (pend.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("🎉 All caught up! Zero pending approvals.", modifier = Modifier.padding(24.dp))
                }
            }
        } else {
            items(pend, key = { it.id }) { b ->
                Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${b.emoji} ${b.name}", style = MaterialTheme.typography.titleMedium)
                        Text("${vm.getCategory(b.catId).name} • ${b.address}, ${b.city}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                        Text("Docs: ${b.docs.joinToString()}", style = MaterialTheme.typography.labelSmall, color = CobaltPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { vm.adminSetBizStatus(b.id, "Approved", true) }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess), modifier = Modifier.weight(1f)) {
                                Text("✓ Approve & Verify")
                            }
                            OutlinedButton(onClick = { vm.adminSetBizStatus(b.id, "Rejected", false) }, modifier = Modifier.weight(1f)) {
                                Text("✕ Reject", color = RoseDanger)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBusinessesSection(state: LocalHubUiState, vm: LocalHubViewModel) {
    val filters = listOf("ALL", "Approved", "Pending", "Rejected", "Suspended")
    val list = state.businesses.filter { state.adminBizFilter == "ALL" || it.status == state.adminBizFilter }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(selected = state.adminBizFilter == f, onClick = { vm.setAdminBizFilter(f) }, label = { Text(f) })
                }
            }
        }
        items(list, key = { it.id }) { b ->
            Card(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${b.emoji} ${b.name}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        PillBadge(b.status, if (b.status == "Approved") EmeraldSoft else AmberSoft, if (b.status == "Approved") EmeraldDark else AmberDark)
                    }
                    Text("${vm.getCategory(b.catId).name} • Plan: ${b.planId.uppercase()} • ${b.city}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { vm.adminToggleVerify(b.id) }, contentPadding = PaddingValues(horizontal = 8.dp), modifier = Modifier.height(32.dp)) {
                            Text(if (b.verified) "Unverify" else "Verify", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(onClick = { vm.adminToggleFeatured(b.id) }, contentPadding = PaddingValues(horizontal = 8.dp), modifier = Modifier.height(32.dp)) {
                            Text(if (b.featured) "Unfeature" else "Feature", style = MaterialTheme.typography.labelSmall)
                        }
                        if (b.status != "Approved") {
                            Button(onClick = { vm.adminSetBizStatus(b.id, "Approved", b.verified) }, contentPadding = PaddingValues(horizontal = 8.dp), modifier = Modifier.height(32.dp)) {
                                Text("Approve", style = MaterialTheme.typography.labelSmall)
                            }
                        } else {
                            OutlinedButton(onClick = { vm.adminSetBizStatus(b.id, "Suspended", false) }, contentPadding = PaddingValues(horizontal = 8.dp), modifier = Modifier.height(32.dp)) {
                                Text("Suspend", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        TextButton(onClick = { vm.adminDeleteBusiness(b.id) }, contentPadding = PaddingValues(horizontal = 6.dp), modifier = Modifier.height(32.dp)) {
                            Text("Del", color = RoseDanger, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesSection(state: LocalHubUiState, vm: LocalHubViewModel) {
    var name by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🛍️") }
    var desc by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create New Category", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = emoji, onValueChange = { emoji = it }, label = { Text("Icon") }, modifier = Modifier.width(80.dp))
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { vm.adminAddCategory(name, emoji, desc); name = ""; desc = "" }, modifier = Modifier.fillMaxWidth()) {
                        Text("+ Add Category")
                    }
                }
            }
        }
        items(state.categories, key = { it.id }) { cat ->
            Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${cat.emoji} ${cat.name}", style = MaterialTheme.typography.titleSmall)
                        Text(cat.description, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    FilledTonalButton(onClick = { vm.adminToggleCategory(cat.id) }) {
                        Text(if (cat.active) "Active" else "Hidden")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEnquiriesSection(state: LocalHubUiState) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(state.enquiries, key = { it.id }) { e ->
            Card(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${e.customerName} → ${e.bizName}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        PillBadge(e.status, CobaltSoft, CobaltDark)
                    }
                    Text("${e.service} • ${e.mobile} • ${e.date}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    Text(e.message, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun AdminReviewsSection(state: LocalHubUiState, vm: LocalHubViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(state.reviews, key = { it.id }) { r ->
            Card(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${r.userName} • ★ ${r.rating}", style = MaterialTheme.typography.titleSmall)
                        if (r.reported) PillBadge("🚩 Reported", RoseSoft, RoseDark) else PillBadge("Clean", EmeraldSoft, EmeraldDark)
                    }
                    Text(r.text, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (r.reported) {
                            OutlinedButton(onClick = { vm.adminClearReviewFlag(r.id) }, modifier = Modifier.height(32.dp), contentPadding = PaddingValues(horizontal = 10.dp)) {
                                Text("Clear Flag", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        TextButton(onClick = { vm.adminDeleteReview(r.id) }, modifier = Modifier.height(32.dp)) {
                            Text("Delete", color = RoseDanger, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPaymentsSection(state: LocalHubUiState) {
    val tot = state.payments.sumOf { it.amount }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = EmeraldSoft)) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Total Verified Revenue", style = MaterialTheme.typography.labelLarge, color = EmeraldDark)
                    Text("₹$tot", style = MaterialTheme.typography.headlineMedium, color = EmeraldDark)
                }
            }
        }
        items(state.payments, key = { it.id }) { p ->
            Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.bizName, style = MaterialTheme.typography.titleSmall)
                        Text("${p.planName} • ${p.razorpayId} • ${p.date}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    Text("₹${p.amount}", style = MaterialTheme.typography.titleMedium, color = EmeraldDark)
                }
            }
        }
    }
}

@Composable
private fun AdminAdsCouponsSection(state: LocalHubUiState, vm: LocalHubViewModel) {
    var code by remember { mutableStateOf("") }
    var pct by remember { mutableStateOf("20") }
    var maxD by remember { mutableStateOf("500") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("📢 Active Ad Campaigns", style = MaterialTheme.typography.titleMedium)
        }
        items(state.ads, key = { it.id }) { ad ->
            Card(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ad.name, style = MaterialTheme.typography.titleSmall)
                        Text("${ad.bizName} • ₹${ad.budget}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    FilledTonalButton(onClick = { vm.adminToggleAd(ad.id) }) { Text(ad.status) }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🎟️ Create Promo Coupon", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = pct, onValueChange = { pct = it }, label = { Text("% Off") }, modifier = Modifier.width(80.dp))
                        OutlinedTextField(value = maxD, onValueChange = { maxD = it }, label = { Text("Max ₹") }, modifier = Modifier.width(90.dp))
                    }
                    Button(
                        onClick = {
                            vm.adminAddCoupon(code, pct.toIntOrNull() ?: 20, maxD.toIntOrNull() ?: 500, "All Plans")
                            code = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Create Coupon") }
                }
            }
        }
        items(state.coupons, key = { it.id }) { c ->
            Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("${c.code} (${c.discountPct}% OFF)", style = MaterialTheme.typography.titleSmall)
                        Text("Cap ₹${c.maxDiscount} • ${c.target}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    FilledTonalButton(onClick = { vm.adminToggleCoupon(c.id) }) { Text(if (c.active) "Active" else "Paused") }
                }
            }
        }
    }
}

@Composable
private fun AdminCmsSupportSection(state: LocalHubUiState, vm: LocalHubViewModel) {
    var about by remember(state.cms) { mutableStateOf(state.cms.about) }
    var privacy by remember(state.cms) { mutableStateOf(state.cms.privacy) }
    var terms by remember(state.cms) { mutableStateOf(state.cms.terms) }
    var pushTitle by remember { mutableStateOf("") }
    var pushMsg by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🔔 Broadcast Notification", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = pushTitle, onValueChange = { pushTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pushMsg, onValueChange = { pushMsg = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { vm.adminSendNotification("all", pushTitle, pushMsg); pushTitle = ""; pushMsg = "" }, modifier = Modifier.fillMaxWidth()) {
                        Text("Send Broadcast")
                    }
                }
            }
        }
        item {
            Text("🎧 Support Tickets", style = MaterialTheme.typography.titleMedium)
        }
        items(state.tickets, key = { it.id }) { t ->
            Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${t.user} (${t.role})", style = MaterialTheme.typography.titleSmall)
                        Text(t.subject, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    if (t.status != "Resolved") {
                        Button(onClick = { vm.adminResolveTicket(t.id) }) { Text("Resolve") }
                    } else {
                        PillBadge("Resolved", EmeraldSoft, EmeraldDark)
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📄 CMS Pages", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = about, onValueChange = { about = it }, label = { Text("About Us") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = privacy, onValueChange = { privacy = it }, label = { Text("Privacy Policy") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = terms, onValueChange = { terms = it }, label = { Text("Terms & Conditions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { vm.adminSaveCms(about, privacy, terms) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Save CMS Content")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSettingsSection(state: LocalHubUiState, vm: LocalHubViewModel) {
    var appName by remember(state.settings) { mutableStateOf(state.settings.appName) }
    var rzpKey by remember(state.settings) { mutableStateOf(state.settings.razorpayKeyId) }
    var autoApprove by remember(state.settings) { mutableStateOf(state.settings.autoApprove) }

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("⚙️ Platform Settings", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = appName, onValueChange = { appName = it }, label = { Text("App Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = rzpKey, onValueChange = { rzpKey = it }, label = { Text("Razorpay Key ID") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoApprove, onCheckedChange = { autoApprove = it })
                    Text("Auto-Approve New Business Registrations", style = MaterialTheme.typography.bodySmall)
                }
                Button(onClick = { vm.adminSaveSettings(appName, rzpKey, autoApprove) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Save Settings")
                }
                OutlinedButton(
                    onClick = { vm.resetDemoData() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset Demo Database", color = RoseDanger)
                }
            }
        }
    }
}
