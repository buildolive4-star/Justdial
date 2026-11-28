package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.PillBadge
import com.example.ui.theme.*
import com.example.viewmodel.LocalHubUiState
import com.example.viewmodel.LocalHubViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerPanelScreen(
    state: LocalHubUiState,
    vm: LocalHubViewModel
) {
    BackHandler { vm.switchToCustomerPortal() }

    val myBizs = remember(state.businesses, state.ownerUser) {
        state.businesses.filter { it.ownerId == state.ownerUser?.id }
    }
    val selectedBiz = myBizs.find { it.id == state.selectedOwnerBizId } ?: myBizs.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🏢 Owner Hub", style = MaterialTheme.typography.titleMedium)
                        Text(state.ownerUser?.name ?: "Partner", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { vm.switchToCustomerPortal() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Customer App")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.logoutOwner() }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = RoseDanger)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (myBizs.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(myBizs, key = { it.id }) { biz ->
                        FilterChip(
                            selected = selectedBiz?.id == biz.id,
                            onClick = { vm.selectOwnerBusiness(biz.id) },
                            label = { Text("${biz.emoji} ${biz.name} (${biz.status})", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(OwnerTab.entries) { tab ->
                    val selected = state.ownerTab == tab
                    Button(
                        onClick = { vm.selectOwnerTab(tab) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) CobaltPrimary else SlateLight,
                            contentColor = if (selected) CrispWhite else NavyDeep
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(tab.label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            HorizontalDivider()

            when (state.ownerTab) {
                OwnerTab.REGISTER -> OwnerRegisterSection(state = state, vm = vm)
                OwnerTab.DASHBOARD -> if (selectedBiz != null) OwnerDashboardSection(selectedBiz, state, vm) else OwnerEmptyState(vm)
                OwnerTab.PROFILE -> if (selectedBiz != null) OwnerManageBizSection(selectedBiz, vm) else OwnerEmptyState(vm)
                OwnerTab.ENQUIRIES -> if (selectedBiz != null) OwnerEnquiriesSection(selectedBiz, state, vm) else OwnerEmptyState(vm)
                OwnerTab.SUBSCRIPTIONS -> if (selectedBiz != null) OwnerPlansSection(selectedBiz, state, vm) else OwnerEmptyState(vm)
            }
        }
    }
}

@Composable
private fun OwnerEmptyState(vm: LocalHubViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("No Business Listed Yet", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { vm.selectOwnerTab(OwnerTab.REGISTER) }) {
            Text("+ Register Your Business")
        }
    }
}

@Composable
private fun OwnerDashboardSection(
    biz: BusinessItem,
    state: LocalHubUiState,
    vm: LocalHubViewModel
) {
    val enqs = state.enquiries.filter { it.bizId == biz.id }
    val (avg, revCnt) = vm.getRatingFor(biz.id)
    val plan = state.plans.find { it.id == biz.planId } ?: state.plans.first()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (biz.status == "Pending") {
            item {
                Surface(color = AmberSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("⏳ Approval Pending: Under Super Admin review.", modifier = Modifier.padding(12.dp), color = AmberDark, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(biz.imageRes),
                        contentDescription = biz.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(biz.name, style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PillBadge(biz.status, if (biz.status == "Approved") EmeraldSoft else AmberSoft, if (biz.status == "Approved") EmeraldDark else AmberDark)
                            PillBadge(plan.name, CobaltSoft, CobaltDark)
                        }
                    }
                }
            }
        }

        val stats = listOf(
            "Profile Views" to biz.views.toString(),
            "Searches" to biz.searches.toString(),
            "Phone Calls" to biz.calls.toString(),
            "WhatsApp Clicks" to biz.waClicks.toString(),
            "Enquiries" to enqs.size.toString(),
            "Rating" to "★ $avg ($revCnt)",
            "Plan" to plan.name,
            "Plan Expiry" to biz.planExpiry
        )
        items(stats.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (lbl, valTxt) ->
                    Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SlateBorder)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            Spacer(Modifier.height(4.dp))
                            Text(valTxt, style = MaterialTheme.typography.titleLarge, color = NavyDeep)
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { vm.toggleOwnerHoliday(biz.id) }, modifier = Modifier.weight(1f)) {
                    Text(if (biz.openNow) "Mark Holiday / Closed" else "Mark Open Now")
                }
                Button(onClick = { vm.switchToCustomerPortal(); vm.openBusinessDetail(biz.id) }, modifier = Modifier.weight(1f)) {
                    Text("👁️ View Public")
                }
            }
        }
    }
}

@Composable
private fun OwnerManageBizSection(biz: BusinessItem, vm: LocalHubViewModel) {
    var name by remember(biz.id) { mutableStateOf(biz.name) }
    var desc by remember(biz.id) { mutableStateOf(biz.description) }
    var phone by remember(biz.id) { mutableStateOf(biz.phone) }
    var whatsapp by remember(biz.id) { mutableStateOf(biz.whatsapp) }
    var address by remember(biz.id) { mutableStateOf(biz.address) }
    var hours by remember(biz.id) { mutableStateOf(biz.hours) }
    var newSrvName by remember { mutableStateOf("") }
    var newSrvPrice by remember { mutableStateOf("") }
    var newOffer by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Edit Business Profile", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Business Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Opening Hours") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { vm.saveOwnerBizProfile(biz.id, name, desc, phone, whatsapp, address, hours) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Profile Changes") }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Services & Pricing", style = MaterialTheme.typography.titleMedium)
                    biz.services.forEachIndexed { idx, s ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${s.name} — ${s.price}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { vm.removeOwnerService(biz.id, idx) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = RoseDanger)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = newSrvName, onValueChange = { newSrvName = it }, placeholder = { Text("Service") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = newSrvPrice, onValueChange = { newSrvPrice = it }, placeholder = { Text("₹ Price") }, modifier = Modifier.width(100.dp))
                    }
                    FilledTonalButton(
                        onClick = {
                            vm.addOwnerService(biz.id, newSrvName, newSrvPrice)
                            newSrvName = ""; newSrvPrice = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("+ Add Service") }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Promotional Offers", style = MaterialTheme.typography.titleMedium)
                    biz.offers.forEachIndexed { idx, offer ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("🏷️ $offer", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { vm.removeOwnerOffer(biz.id, idx) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = RoseDanger)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = newOffer, onValueChange = { newOffer = it }, placeholder = { Text("e.g. 20% OFF First Visit") }, modifier = Modifier.weight(1f))
                        Button(onClick = { vm.addOwnerOffer(biz.id, newOffer); newOffer = "" }) { Text("+ Add") }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerEnquiriesSection(biz: BusinessItem, state: LocalHubUiState, vm: LocalHubViewModel) {
    val enqs = state.enquiries.filter { it.bizId == biz.id }
    val statuses = listOf("New", "Contacted", "In Progress", "Completed", "Cancelled")

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (enqs.isEmpty()) {
            item { Text("No enquiries received yet for ${biz.name}.", color = SlateMuted) }
        } else {
            items(enqs, key = { it.id }) { enq ->
                var note by remember(enq.id, enq.notes) { mutableStateOf(enq.notes) }
                Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlateBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(enq.customerName, style = MaterialTheme.typography.titleMedium)
                                Text("📞 ${enq.mobile} • ${enq.service} • ${enq.date}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            }
                            PillBadge(enq.status, CobaltSoft, CobaltDark)
                        }
                        Text(enq.message, style = MaterialTheme.typography.bodySmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(statuses) { st ->
                                FilterChip(selected = enq.status == st, onClick = { vm.updateEnquiryStatus(enq.id, st) }, label = { Text(st) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = note, onValueChange = { note = it }, placeholder = { Text("Internal note...") }, singleLine = true, modifier = Modifier.weight(1f))
                            FilledTonalButton(onClick = { vm.updateEnquiryNotes(enq.id, note) }) { Text("Save") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerPlansSection(biz: BusinessItem, state: LocalHubUiState, vm: LocalHubViewModel) {
    var checkoutPlan by remember { mutableStateOf<PlanItem?>(null) }
    var couponCode by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(state.plans, key = { it.id }) { plan ->
            val isCurrent = biz.planId == plan.id
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(if (plan.id == "gold") 2.dp else 1.dp, if (plan.id == "gold") CobaltPrimary else SlateBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(plan.name, style = MaterialTheme.typography.titleLarge)
                        if (isCurrent) PillBadge("Current Plan", EmeraldSoft, EmeraldDark)
                    }
                    Text("₹${plan.price} / ${plan.durationDays} days", style = MaterialTheme.typography.headlineSmall, color = CobaltPrimary)
                    plan.features.forEach { feat ->
                        Text("✓ $feat", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = { checkoutPlan = plan; couponCode = "" },
                        enabled = !isCurrent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isCurrent) "Active Plan" else if (plan.price == 0) "Switch to Free" else "Upgrade via Razorpay")
                    }
                }
            }
        }
    }

    checkoutPlan?.let { plan ->
        val coupon = state.coupons.find { it.code.equals(couponCode.trim(), ignoreCase = true) && it.active }
        val discount = if (coupon != null) minOf((plan.price * coupon.discountPct) / 100, coupon.maxDiscount) else 0
        val payable = maxOf(0, plan.price - discount)
        AlertDialog(
            onDismissRequest = { checkoutPlan = null },
            title = { Text("💳 Razorpay Checkout") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${biz.name} → ${plan.name}", fontWeight = FontWeight.Bold)
                    Text("Base Price: ₹${plan.price}")
                    OutlinedTextField(value = couponCode, onValueChange = { couponCode = it }, label = { Text("Coupon Code (Try LOCAL20)") }, singleLine = true)
                    if (discount > 0) Text("Coupon Applied: -₹$discount", color = EmeraldDark, fontWeight = FontWeight.SemiBold)
                    Text("Total Payable: ₹$payable", style = MaterialTheme.typography.titleMedium, color = CobaltPrimary)
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    onClick = {
                        vm.upgradeBusinessPlan(biz.id, plan.id, couponCode)
                        checkoutPlan = null
                    }
                ) { Text("Pay ₹$payable & Activate") }
            },
            dismissButton = { TextButton(onClick = { checkoutPlan = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun OwnerRegisterSection(state: LocalHubUiState, vm: LocalHubViewModel) {
    var bName by remember { mutableStateOf("") }
    var selectedCatId by remember { mutableStateOf(state.categories.first().id) }
    var subcat by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var wa by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Bengaluru") }
    var pin by remember { mutableStateOf("560038") }
    var address by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var gst by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Register Your Business", style = MaterialTheme.typography.headlineSmall)
            Text("All new registrations start as Pending Approval until verified by Admin.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
        }
        item {
            OutlinedTextField(value = bName, onValueChange = { bName = it }, label = { Text("Business Name *") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            Text("Select Category", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.categories.filter { it.active }) { cat ->
                    FilterChip(
                        selected = selectedCatId == cat.id,
                        onClick = { selectedCatId = cat.id },
                        label = { Text("${cat.emoji} ${cat.name}") }
                    )
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = subcat, onValueChange = { subcat = it }, label = { Text("Subcategory (e.g. Bakery)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("WhatsApp Number *") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City *") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pin, onValueChange = { pin = it }, label = { Text("PIN *") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Complete Address *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = gst, onValueChange = { gst = it }, label = { Text("GST Number (Optional)") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (bName.isNotBlank() && phone.isNotBlank() && address.isNotBlank() && desc.isNotBlank()) {
                            vm.registerNewBusiness(bName, selectedCatId, subcat, phone, wa.ifBlank { phone }, city, pin, address, desc, gst)
                        } else {
                            vm.showMessage("Please fill all required fields")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Submit Business for Approval") }
            }
        }
    }
}
