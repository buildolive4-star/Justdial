package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.AppNotification
import com.example.model.BusinessItem
import com.example.ui.theme.*

@Composable
fun LocationPickerDialog(
    currentLocation: String,
    onSelectLocation: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var customLoc by remember { mutableStateOf("") }
    val cities = listOf(
        "Indiranagar, Bengaluru", "Koramangala, Bengaluru", "HSR Layout, Bengaluru",
        "Bandra West, Mumbai", "Connaught Place, New Delhi", "Banjara Hills, Hyderabad",
        "Kothrud, Pune", "Malviya Nagar, Jaipur"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("📍 Select Location") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customLoc,
                        onValueChange = { customLoc = it },
                        placeholder = { Text("Area or PIN code") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (customLoc.isNotBlank()) {
                                onSelectLocation(customLoc.trim())
                                onDismiss()
                            }
                        }
                    ) { Text("Set") }
                }
                Text("Popular Cities & Neighbourhoods", style = MaterialTheme.typography.labelLarge, color = SlateMuted)
                cities.forEach { city ->
                    OutlinedButton(
                        onClick = { onSelectLocation(city); onDismiss() },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, if (city == currentLocation) CobaltPrimary else SlateBorder)
                    ) {
                        Text("📍 $city", modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun NotificationsDialog(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🔔 Notifications") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (notifications.isEmpty()) {
                    Text("No notifications right now.", color = SlateMuted)
                } else {
                    notifications.forEach { n ->
                        Surface(
                            color = SlateLight,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Text(n.time, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(n.message, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
fun EnquiryDialog(
    biz: BusinessItem,
    defaultName: String,
    defaultMobile: String,
    defaultLocation: String,
    onSubmit: (String, String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(defaultName) }
    var mobile by remember { mutableStateOf(defaultMobile) }
    var selectedService by remember { mutableStateOf(biz.services.firstOrNull()?.name ?: "General Enquiry") }
    var location by remember { mutableStateOf(defaultLocation) }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("📩 Enquire: ${biz.name}", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Your Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Select Service", style = MaterialTheme.typography.labelLarge)
                val opts = biz.services.map { it.name } + "General Enquiry"
                opts.forEach { srv ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selectedService == srv, onClick = { selectedService = srv })
                        Text(srv, style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Your Area") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Requirement Details *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && mobile.isNotBlank() && message.isNotBlank()) {
                        onSubmit(name, mobile, selectedService, location, message)
                        onDismiss()
                    }
                }
            ) { Text("Submit Enquiry") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ReviewDialog(
    bizName: String,
    onSubmit: (Int, String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var text by remember { mutableStateOf("") }
    var hasPhoto by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("⭐ Review $bizName", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select Star Rating", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { star ->
                        FilterChip(
                            selected = rating == star,
                            onClick = { rating = star },
                            label = { Text("${star}★") }
                        )
                    }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Share your experience *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasPhoto, onCheckedChange = { hasPhoto = it })
                    Text("Attach Experience Photo Tag", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onSubmit(rating, text, hasPhoto)
                        onDismiss()
                    }
                }
            ) { Text("Post Review") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun CompareDialog(
    items: List<BusinessItem>,
    getRating: (String) -> Pair<String, Int>,
    onClear: () -> Unit,
    onEnquire: (BusinessItem) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("⚖️ Compare Businesses") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (items.isEmpty()) {
                    Text("Tap '+ Compare' on up to 3 business cards to compare ratings, pricing, and hours side by side.", color = SlateMuted)
                } else {
                    items.forEach { b ->
                        val (avg, cnt) = getRating(b.id)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(b.imageRes),
                                    contentDescription = b.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(b.name, style = MaterialTheme.typography.titleSmall)
                                    Text("★ $avg ($cnt) • ${b.distanceKm} km • ${b.priceRange}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                                    Text("Hours: ${b.hours}", style = MaterialTheme.typography.labelSmall, color = CobaltPrimary)
                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = { onDismiss(); onEnquire(b) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) { Text("Enquire", style = MaterialTheme.typography.labelSmall) }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (items.isNotEmpty()) {
                TextButton(onClick = { onClear(); onDismiss() }) { Text("Clear All", color = RoseDanger) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun CustomerAuthDialog(
    onLoginOtp: (String, String) -> Boolean,
    onDismiss: () -> Unit
) {
    var mobile by remember { mutableStateOf("9876543210") }
    var otp by remember { mutableStateOf("1234") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customer Sign In") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = otp, onValueChange = { otp = it }, label = { Text("OTP (Demo: 1234)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Verify with mobile OTP to sync enquiries & reward points.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
            }
        },
        confirmButton = {
            Button(onClick = { if (onLoginOtp(mobile, otp)) onDismiss() }) {
                Text("Verify & Login")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun OwnerPortalDialog(
    onLogin: (String, String) -> Boolean,
    onRegisterGuest: () -> Unit,
    onDismiss: () -> Unit
) {
    var email by remember { mutableStateOf("owner@spicegarden.in") }
    var password by remember { mutableStateOf("owner123") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🏢 Business Owner Hub") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Owner Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Demo: owner@spicegarden.in / owner123", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                HorizontalDivider()
                OutlinedButton(
                    onClick = { onDismiss(); onRegisterGuest() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Register a New Business Free")
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (onLogin(email, password)) onDismiss() }) {
                Text("Login to Dashboard")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminAuthDialog(
    onLogin: (String, String) -> Boolean,
    onDismiss: () -> Unit
) {
    var email by remember { mutableStateOf("admin@localhub.in") }
    var password by remember { mutableStateOf("admin123") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🛡️ Super Admin Console") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Admin Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Demo: admin@localhub.in / admin123", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                onClick = { if (onLogin(email, password)) onDismiss() }
            ) {
                Text("Unlock Console")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
