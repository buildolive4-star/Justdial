package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ActivePortal
import com.example.model.CustomerTab
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.LocalHubViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocalHubTheme {
                LocalHubRootApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalHubRootApp(vm: LocalHubViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    var showLocationDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showCustomerAuthDialog by remember { mutableStateOf(false) }
    var showOwnerPortalDialog by remember { mutableStateOf(false) }
    var showAdminAuthDialog by remember { mutableStateOf(false) }
    var showCompareDialog by remember { mutableStateOf(false) }
    var enquiryTargetBizId by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.activePortal) {
            ActivePortal.OWNER -> {
                OwnerPanelScreen(state = state, vm = vm)
            }
            ActivePortal.ADMIN -> {
                AdminPanelScreen(state = state, vm = vm)
            }
            ActivePortal.CUSTOMER -> {
                val detailBiz = state.selectedBizIdForDetail?.let { id ->
                    state.businesses.find { it.id == id }
                }
                if (detailBiz != null) {
                    BusinessDetailScreen(
                        biz = detailBiz,
                        state = state,
                        vm = vm,
                        onBack = { vm.closeBusinessDetail() }
                    )
                } else {
                    val unreadCount = state.notifications.count {
                        !it.read && (it.target == "all" || it.target == "customer")
                    }
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(CobaltPrimary)
                                                .clickable { vm.selectCustomerTab(CustomerTab.HOME) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("L", color = CrispWhite, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Surface(
                                            onClick = { showLocationDialog = true },
                                            shape = RoundedCornerShape(999.dp),
                                            color = CobaltSoft,
                                            modifier = Modifier.testTag("location_pill")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "📍 ${state.selectedLocation}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = CobaltDark,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.widthIn(max = 155.dp)
                                                )
                                            }
                                        }
                                    }
                                },
                                actions = {
                                    FilledTonalButton(
                                        onClick = {
                                            if (state.ownerUser != null) vm.loginOwner(state.ownerUser!!.email, state.ownerUser!!.password)
                                            else showOwnerPortalDialog = true
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("+ List", style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = {
                                        vm.markCustomerNotificationsRead()
                                        showNotificationsDialog = true
                                    }) {
                                        BadgedBox(
                                            badge = {
                                                if (unreadCount > 0) {
                                                    Badge { Text(unreadCount.toString()) }
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                                        }
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            NavigationBar {
                                CustomerTab.entries.forEach { tab ->
                                    val selected = state.customerTab == tab
                                    val icon = when (tab) {
                                        CustomerTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                        CustomerTab.CATEGORIES -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
                                        CustomerTab.SEARCH -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
                                        CustomerTab.ENQUIRIES -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
                                        CustomerTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.PersonOutline
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectCustomerTab(tab) },
                                        icon = { Icon(icon, contentDescription = tab.label) },
                                        label = { Text(tab.label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            when (state.customerTab) {
                                CustomerTab.HOME -> CustomerHomeScreen(
                                    state = state,
                                    vm = vm,
                                    onOpenOwnerPortal = {
                                        if (state.ownerUser != null) vm.loginOwner(state.ownerUser!!.email, state.ownerUser!!.password)
                                        else showOwnerPortalDialog = true
                                    },
                                    onOpenCompare = { showCompareDialog = true }
                                )
                                CustomerTab.CATEGORIES -> CustomerCategoriesScreen(state = state, vm = vm)
                                CustomerTab.SEARCH -> CustomerSearchScreen(
                                    state = state,
                                    vm = vm,
                                    onOpenCompare = { showCompareDialog = true }
                                )
                                CustomerTab.ENQUIRIES -> CustomerEnquiriesScreen(state = state, vm = vm)
                                CustomerTab.PROFILE -> CustomerProfileScreen(
                                    state = state,
                                    vm = vm,
                                    onOpenAuth = { showCustomerAuthDialog = true },
                                    onOpenNotifications = {
                                        vm.markCustomerNotificationsRead()
                                        showNotificationsDialog = true
                                    },
                                    onOpenOwnerPortal = {
                                        if (state.ownerUser != null) vm.loginOwner(state.ownerUser!!.email, state.ownerUser!!.password)
                                        else showOwnerPortalDialog = true
                                    },
                                    onOpenAdminAuth = {
                                        if (state.adminUser != null) vm.loginAdmin(state.adminUser!!.email, state.adminUser!!.password)
                                        else showAdminAuthDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 76.dp, start = 16.dp, end = 16.dp)
        )
    }

    if (showLocationDialog) {
        LocationPickerDialog(
            currentLocation = state.selectedLocation,
            onSelectLocation = { vm.setLocation(it) },
            onDismiss = { showLocationDialog = false }
        )
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            notifications = state.notifications.filter { it.target == "all" || it.target == "customer" },
            onDismiss = { showNotificationsDialog = false }
        )
    }

    if (showCustomerAuthDialog) {
        CustomerAuthDialog(
            onLoginOtp = { mob, otp -> vm.loginCustomerOtp(mob, otp) },
            onDismiss = { showCustomerAuthDialog = false }
        )
    }

    if (showOwnerPortalDialog) {
        OwnerPortalDialog(
            onLogin = { em, pw -> vm.loginOwner(em, pw) },
            onRegisterGuest = { vm.openGuestOwnerRegistration() },
            onDismiss = { showOwnerPortalDialog = false }
        )
    }

    if (showAdminAuthDialog) {
        AdminAuthDialog(
            onLogin = { em, pw -> vm.loginAdmin(em, pw) },
            onDismiss = { showAdminAuthDialog = false }
        )
    }

    if (showCompareDialog) {
        val items = state.compareIds.mapNotNull { id -> state.businesses.find { it.id == id } }
        CompareDialog(
            items = items,
            getRating = { vm.getRatingFor(it) },
            onClear = { vm.clearCompare() },
            onEnquire = { enquiryTargetBizId = it.id },
            onDismiss = { showCompareDialog = false }
        )
    }

    enquiryTargetBizId?.let { bizId ->
        val biz = state.businesses.find { it.id == bizId }
        if (biz != null) {
            EnquiryDialog(
                biz = biz,
                defaultName = state.customerUser?.name ?: "",
                defaultMobile = state.customerUser?.mobile ?: "",
                defaultLocation = state.selectedLocation,
                onSubmit = { n, m, srv, loc, msg -> vm.submitEnquiry(biz.id, n, m, srv, loc, msg) },
                onDismiss = { enquiryTargetBizId = null }
            )
        }
    }
}
