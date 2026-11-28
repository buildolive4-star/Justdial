package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.data.LocalHubSeedData
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalHubUiState(
    val activePortal: ActivePortal = ActivePortal.CUSTOMER,
    val customerTab: CustomerTab = CustomerTab.HOME,
    val ownerTab: OwnerTab = OwnerTab.DASHBOARD,
    val adminTab: AdminTab = AdminTab.DASHBOARD,
    val selectedBizIdForDetail: String? = null,
    val selectedLocation: String = "Indiranagar, Bengaluru",
    val language: String = "en",
    val searchQuery: String = "",
    val selectedCategoryId: String = "",
    val searchFilter: SearchFilter = SearchFilter.ALL,
    val sortOption: SortOption = SortOption.RELEVANCE,
    val priceFilter: String = "",
    val isMapMode: Boolean = false,
    val selectedMapBizId: String? = null,
    val categoryFilterQuery: String = "",
    val adminBizFilter: String = "ALL",
    val categories: List<CategoryItem> = LocalHubSeedData.categories,
    val plans: List<PlanItem> = LocalHubSeedData.plans,
    val businesses: List<BusinessItem> = LocalHubSeedData.businesses,
    val users: List<UserAccount> = LocalHubSeedData.users,
    val reviews: List<ReviewItem> = LocalHubSeedData.reviews,
    val enquiries: List<EnquiryItem> = LocalHubSeedData.enquiries,
    val payments: List<PaymentItem> = LocalHubSeedData.payments,
    val ads: List<AdCampaign> = LocalHubSeedData.ads,
    val coupons: List<CouponItem> = LocalHubSeedData.coupons,
    val notifications: List<AppNotification> = LocalHubSeedData.notifications,
    val tickets: List<SupportTicket> = LocalHubSeedData.tickets,
    val cms: CmsContent = LocalHubSeedData.cms,
    val settings: AppSettings = AppSettings(),
    val customerUser: UserAccount? = null,
    val ownerUser: UserAccount? = null,
    val selectedOwnerBizId: String? = null,
    val adminUser: UserAccount? = null,
    val favourites: Set<String> = setOf("biz-1", "biz-3"),
    val compareIds: List<String> = emptyList(),
    val recentSearches: List<String> = listOf("Butter Chicken", "AC Repair", "Dentist"),
    val snackbarMessage: String? = null
)

class LocalHubViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("localhub_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<LocalHubUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): LocalHubUiState {
        val favs = prefs.getStringSet("favs", setOf("biz-1", "biz-3")) ?: setOf("biz-1", "biz-3")
        val loc = prefs.getString("location", "Indiranagar, Bengaluru") ?: "Indiranagar, Bengaluru"
        val lang = prefs.getString("lang", "en") ?: "en"
        val recent = prefs.getString("recent_searches", "Butter Chicken|AC Repair|Dentist")
            ?.split("|")?.filter { it.isNotBlank() } ?: listOf("Butter Chicken", "AC Repair", "Dentist")
        return LocalHubUiState(
            selectedLocation = loc,
            language = lang,
            favourites = favs,
            recentSearches = recent
        )
    }

    private fun savePrefs(state: LocalHubUiState) {
        prefs.edit()
            .putStringSet("favs", state.favourites)
            .putString("location", state.selectedLocation)
            .putString("lang", state.language)
            .putString("recent_searches", state.recentSearches.joinToString("|"))
            .apply()
    }

    private fun todayDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    /* ---------------- NAVIGATION ---------------- */
    fun selectCustomerTab(tab: CustomerTab) {
        _uiState.update { it.copy(activePortal = ActivePortal.CUSTOMER, customerTab = tab, selectedBizIdForDetail = null) }
    }

    fun openBusinessDetail(bizId: String) {
        _uiState.update { state ->
            val updated = state.businesses.map { b -> if (b.id == bizId) b.copy(views = b.views + 1) else b }
            state.copy(businesses = updated, selectedBizIdForDetail = bizId)
        }
    }

    fun closeBusinessDetail() {
        _uiState.update { it.copy(selectedBizIdForDetail = null) }
    }

    fun switchToCustomerPortal() {
        _uiState.update { it.copy(activePortal = ActivePortal.CUSTOMER, selectedBizIdForDetail = null) }
    }

    /* ---------------- SEARCH, LOCATION, FAVS, COMPARE ---------------- */
    fun setLocation(loc: String) {
        _uiState.update {
            val next = it.copy(selectedLocation = loc, snackbarMessage = "Location set to $loc")
            savePrefs(next)
            next
        }
    }

    fun toggleLanguage(lang: String) {
        _uiState.update {
            val next = it.copy(
                language = lang,
                snackbarMessage = if (lang == "hi") "Language switched to Hindi / Hinglish" else "Language switched to English"
            )
            savePrefs(next)
            next
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun executeSearch(query: String, catId: String = "") {
        val trimmed = query.trim()
        _uiState.update { state ->
            val updatedRecent = if (trimmed.isNotBlank()) {
                (listOf(trimmed) + state.recentSearches.filterNot { it.equals(trimmed, ignoreCase = true) }).take(8)
            } else state.recentSearches
            val next = state.copy(
                activePortal = ActivePortal.CUSTOMER,
                customerTab = CustomerTab.SEARCH,
                selectedBizIdForDetail = null,
                searchQuery = trimmed,
                selectedCategoryId = catId,
                recentSearches = updatedRecent
            )
            savePrefs(next)
            next
        }
    }

    fun openCategorySearch(catId: String) {
        _uiState.update {
            it.copy(
                activePortal = ActivePortal.CUSTOMER,
                customerTab = CustomerTab.SEARCH,
                selectedBizIdForDetail = null,
                selectedCategoryId = catId,
                searchQuery = ""
            )
        }
    }

    fun setSearchFilter(filter: SearchFilter) {
        _uiState.update { it.copy(searchFilter = filter) }
    }

    fun setSortOption(sort: SortOption) {
        _uiState.update { it.copy(sortOption = sort) }
    }

    fun setPriceFilter(price: String) {
        _uiState.update { it.copy(priceFilter = price) }
    }

    fun toggleMapMode() {
        _uiState.update { it.copy(isMapMode = !it.isMapMode) }
    }

    fun selectMapPin(bizId: String) {
        _uiState.update { it.copy(selectedMapBizId = bizId) }
    }

    fun clearSearchFilters() {
        _uiState.update {
            it.copy(searchQuery = "", selectedCategoryId = "", searchFilter = SearchFilter.ALL, sortOption = SortOption.RELEVANCE, priceFilter = "")
        }
    }

    fun updateCategoryFilterQuery(q: String) {
        _uiState.update { it.copy(categoryFilterQuery = q) }
    }

    fun toggleFavourite(bizId: String) {
        _uiState.update { state ->
            val added = !state.favourites.contains(bizId)
            val newFavs = if (added) state.favourites + bizId else state.favourites - bizId
            val next = state.copy(
                favourites = newFavs,
                snackbarMessage = if (added) "Saved to favourites!" else "Removed from favourites"
            )
            savePrefs(next)
            next
        }
    }

    fun toggleCompare(bizId: String) {
        _uiState.update { state ->
            if (state.compareIds.contains(bizId)) {
                state.copy(compareIds = state.compareIds - bizId)
            } else if (state.compareIds.size >= 3) {
                state.copy(snackbarMessage = "Compare up to 3 businesses at a time")
            } else {
                state.copy(compareIds = state.compareIds + bizId, snackbarMessage = "Added to compare")
            }
        }
    }

    fun clearCompare() {
        _uiState.update { it.copy(compareIds = emptyList()) }
    }

    fun recordCall(bizId: String) {
        _uiState.update { state ->
            val updated = state.businesses.map { if (it.id == bizId) it.copy(calls = it.calls + 1) else it }
            state.copy(businesses = updated)
        }
    }

    fun recordWhatsApp(bizId: String) {
        _uiState.update { state ->
            val updated = state.businesses.map { if (it.id == bizId) it.copy(waClicks = it.waClicks + 1) else it }
            state.copy(businesses = updated)
        }
    }

    /* ---------------- ENQUIRIES & REVIEWS ---------------- */
    fun submitEnquiry(bizId: String, name: String, mobile: String, service: String, location: String, message: String) {
        val biz = _uiState.value.businesses.find { it.id == bizId } ?: return
        val newEnq = EnquiryItem(
            id = "enq-${System.currentTimeMillis()}",
            bizId = bizId,
            bizName = biz.name,
            userId = _uiState.value.customerUser?.id ?: "guest",
            customerName = name.trim(),
            mobile = mobile.trim(),
            service = service,
            message = message.trim(),
            location = location.trim(),
            date = todayDate(),
            status = "New"
        )
        val notif = AppNotification(
            id = "ntf-${System.currentTimeMillis()}",
            target = "owner",
            title = "New Enquiry: ${biz.name}",
            message = "${newEnq.customerName} enquired about ${newEnq.service}",
            time = "Just now",
            read = false
        )
        _uiState.update {
            it.copy(
                enquiries = listOf(newEnq) + it.enquiries,
                notifications = listOf(notif) + it.notifications,
                snackbarMessage = "Enquiry sent! Owner will contact you shortly."
            )
        }
    }

    fun cancelEnquiry(enqId: String) {
        _uiState.update { state ->
            state.copy(
                enquiries = state.enquiries.map { if (it.id == enqId) it.copy(status = "Cancelled") else it },
                snackbarMessage = "Enquiry cancelled"
            )
        }
    }

    fun submitReview(bizId: String, rating: Int, text: String, hasPhoto: Boolean) {
        val user = _uiState.value.customerUser
        val rev = ReviewItem(
            id = "rev-${System.currentTimeMillis()}",
            bizId = bizId,
            userId = user?.id ?: "guest",
            userName = user?.name ?: "Guest Explorer",
            rating = rating,
            text = text.trim(),
            date = todayDate(),
            hasPhoto = hasPhoto
        )
        _uiState.update {
            it.copy(
                reviews = listOf(rev) + it.reviews,
                snackbarMessage = "Review posted!"
            )
        }
    }

    fun reportReview(reviewId: String) {
        _uiState.update { state ->
            state.copy(
                reviews = state.reviews.map { if (it.id == reviewId) it.copy(reported = true) else it },
                snackbarMessage = "Review flagged for Admin moderation"
            )
        }
    }

    fun markCustomerNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.target == "all" || it.target == "customer") it.copy(read = true) else it
                }
            )
        }
    }

    fun submitSupportTicket(subject: String) {
        val name = _uiState.value.customerUser?.name ?: "Guest Explorer"
        val ticket = SupportTicket(
            id = "tkt-${System.currentTimeMillis() % 10000}",
            user = name,
            role = "Customer",
            subject = subject.trim(),
            status = "Open",
            date = todayDate()
        )
        _uiState.update {
            it.copy(tickets = listOf(ticket) + it.tickets, snackbarMessage = "Support ticket submitted!")
        }
    }

    /* ---------------- CUSTOMER AUTH ---------------- */
    fun loginCustomerOtp(mobile: String, otp: String): Boolean {
        if (otp != "1234") {
            showMessage("Invalid OTP! Use demo OTP 1234")
            return false
        }
        val cleanMob = mobile.trim().ifBlank { "9876543210" }
        val existing = _uiState.value.users.find { it.mobile == cleanMob && it.role == "customer" }
        val user = existing ?: UserAccount(
            id = "usr-${System.currentTimeMillis()}",
            name = "Customer ${cleanMob.takeLast(4)}",
            mobile = cleanMob,
            email = "user@localhub.in",
            role = "customer",
            city = "Bengaluru",
            addresses = listOf(_uiState.value.selectedLocation),
            referralCode = "LH${cleanMob.takeLast(4)}",
            rewards = 100
        )
        _uiState.update { state ->
            val usersList = if (existing == null) state.users + user else state.users
            state.copy(users = usersList, customerUser = user, snackbarMessage = "Welcome back, ${user.name}!")
        }
        return true
    }

    fun logoutCustomer() {
        _uiState.update { it.copy(customerUser = null, snackbarMessage = "Logged out") }
    }

    fun updateCustomerProfile(name: String, email: String) {
        val current = _uiState.value.customerUser ?: return
        val updated = current.copy(name = name.trim(), email = email.trim())
        _uiState.update { state ->
            state.copy(
                customerUser = updated,
                users = state.users.map { if (it.id == updated.id) updated else it },
                snackbarMessage = "Profile updated!"
            )
        }
    }

    /* ---------------- BUSINESS OWNER PORTAL ---------------- */
    fun loginOwner(email: String, password: String): Boolean {
        val user = _uiState.value.users.find { it.email.equals(email.trim(), ignoreCase = true) && (it.role == "owner" || it.role == "admin") }
        if (user == null || (user.password.isNotEmpty() && user.password != password)) {
            showMessage("Invalid owner credentials!")
            return false
        }
        val firstBiz = _uiState.value.businesses.firstOrNull { it.ownerId == user.id }?.id
        _uiState.update {
            it.copy(
                ownerUser = user,
                selectedOwnerBizId = firstBiz,
                activePortal = ActivePortal.OWNER,
                ownerTab = if (firstBiz == null) OwnerTab.REGISTER else OwnerTab.DASHBOARD,
                snackbarMessage = "Welcome, ${user.name}!"
            )
        }
        return true
    }

    fun openGuestOwnerRegistration() {
        val partner = UserAccount(
            id = "usr-owner-new-${System.currentTimeMillis()}",
            name = "New Business Partner",
            mobile = "9800000000",
            email = "partner@localhub.in",
            role = "owner",
            city = "Bengaluru"
        )
        _uiState.update {
            it.copy(
                ownerUser = partner,
                users = it.users + partner,
                activePortal = ActivePortal.OWNER,
                ownerTab = OwnerTab.REGISTER
            )
        }
    }

    fun selectOwnerTab(tab: OwnerTab) {
        _uiState.update { it.copy(ownerTab = tab) }
    }

    fun selectOwnerBusiness(bizId: String) {
        _uiState.update { it.copy(selectedOwnerBizId = bizId) }
    }

    fun logoutOwner() {
        _uiState.update { it.copy(ownerUser = null, activePortal = ActivePortal.CUSTOMER, snackbarMessage = "Logged out from Owner Hub") }
    }

    fun toggleOwnerHoliday(bizId: String) {
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map { if (it.id == bizId) it.copy(openNow = !it.openNow) else it },
                snackbarMessage = "Business open status updated!"
            )
        }
    }

    fun saveOwnerBizProfile(bizId: String, name: String, desc: String, phone: String, whatsapp: String, address: String, hours: String) {
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map {
                    if (it.id == bizId) it.copy(name = name, description = desc, phone = phone, whatsapp = whatsapp, address = address, hours = hours) else it
                },
                snackbarMessage = "Business profile updated live!"
            )
        }
    }

    fun addOwnerService(bizId: String, name: String, price: String) {
        if (name.isBlank()) return
        val p = price.ifBlank { "On Request" }
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map {
                    if (it.id == bizId) it.copy(services = it.services + ServiceOffering(name.trim(), p.trim())) else it
                },
                snackbarMessage = "Service added!"
            )
        }
    }

    fun removeOwnerService(bizId: String, index: Int) {
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map {
                    if (it.id == bizId) it.copy(services = it.services.filterIndexed { i, _ -> i != index }) else it
                }
            )
        }
    }

    fun addOwnerOffer(bizId: String, offer: String) {
        if (offer.isBlank()) return
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map {
                    if (it.id == bizId) it.copy(offers = it.offers + offer.trim()) else it
                },
                snackbarMessage = "Offer added!"
            )
        }
    }

    fun removeOwnerOffer(bizId: String, index: Int) {
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map {
                    if (it.id == bizId) it.copy(offers = it.offers.filterIndexed { i, _ -> i != index }) else it
                }
            )
        }
    }

    fun updateEnquiryStatus(enqId: String, status: String) {
        _uiState.update { state ->
            state.copy(
                enquiries = state.enquiries.map { if (it.id == enqId) it.copy(status = status) else it },
                snackbarMessage = "Enquiry marked $status"
            )
        }
    }

    fun updateEnquiryNotes(enqId: String, notes: String) {
        _uiState.update { state ->
            state.copy(
                enquiries = state.enquiries.map { if (it.id == enqId) it.copy(notes = notes) else it },
                snackbarMessage = "Internal note saved"
            )
        }
    }

    fun upgradeBusinessPlan(bizId: String, planId: String, couponCode: String) {
        val state = _uiState.value
        val plan = state.plans.find { it.id == planId } ?: return
        val biz = state.businesses.find { it.id == bizId } ?: return
        val coupon = state.coupons.find { it.code.equals(couponCode.trim(), ignoreCase = true) && it.active }
        val discount = if (coupon != null) minOf((plan.price * coupon.discountPct) / 100, coupon.maxDiscount) else 0
        val finalAmount = maxOf(0, plan.price - discount)

        val payment = PaymentItem(
            id = "pay-${System.currentTimeMillis()}",
            razorpayId = "pay_RZP_${(100000..999999).random()}",
            bizId = bizId,
            bizName = biz.name,
            planName = plan.name,
            amount = finalAmount,
            type = "Subscription",
            status = "Success",
            date = todayDate()
        )
        _uiState.update { s ->
            s.copy(
                businesses = s.businesses.map {
                    if (it.id == bizId) it.copy(planId = plan.id, featured = plan.featured, planExpiry = "2027-11-30") else it
                },
                payments = listOf(payment) + s.payments,
                snackbarMessage = "Payment ₹$finalAmount verified! ${plan.name} activated."
            )
        }
    }

    fun registerNewBusiness(
        name: String,
        catId: String,
        subcat: String,
        phone: String,
        whatsapp: String,
        city: String,
        pin: String,
        address: String,
        desc: String,
        gst: String
    ) {
        val ownerId = _uiState.value.ownerUser?.id ?: "usr-owner-1"
        val cat = _uiState.value.categories.find { it.id == catId } ?: _uiState.value.categories.first()
        val id = "biz-${System.currentTimeMillis()}"
        val status = if (_uiState.value.settings.autoApprove) "Approved" else "Pending"
        val newBiz = BusinessItem(
            id = id,
            ownerId = ownerId,
            name = name.trim(),
            catId = cat.id,
            subcat = subcat.trim().ifBlank { "General" },
            description = desc.trim(),
            address = address.trim(),
            city = city.trim(),
            state = "Karnataka",
            pin = pin.trim(),
            phone = phone.trim(),
            whatsapp = whatsapp.trim(),
            email = _uiState.value.ownerUser?.email ?: "",
            website = "",
            gst = gst.trim(),
            openNow = true,
            hours = "9:00 AM - 9:00 PM",
            schedule = mapOf("Mon" to "9 AM - 9 PM", "Tue" to "9 AM - 9 PM", "Wed" to "9 AM - 9 PM", "Thu" to "9 AM - 9 PM", "Fri" to "9 AM - 9 PM", "Sat" to "9 AM - 9 PM", "Sun" to "10 AM - 6 PM"),
            status = status,
            verified = false,
            featured = false,
            planId = "free",
            planExpiry = "2027-11-30",
            distanceKm = 1.4,
            priceRange = "₹₹",
            mapX = 0.52f,
            mapY = 0.45f,
            emoji = cat.emoji,
            imageRes = LocalHubSeedData.categoryImageRes(cat.id),
            views = 0,
            searches = 0,
            calls = 0,
            waClicks = 0,
            createdAt = todayDate(),
            services = listOf(ServiceOffering("Primary Consultation", "On Request")),
            docs = listOf("GST / Trade License Uploaded")
        )
        val notif = AppNotification(
            id = "ntf-${System.currentTimeMillis()}",
            target = "admin",
            title = "New Business Registration",
            message = "${newBiz.name} awaiting approval",
            time = "Just now",
            read = false
        )
        _uiState.update {
            it.copy(
                businesses = listOf(newBiz) + it.businesses,
                notifications = listOf(notif) + it.notifications,
                selectedOwnerBizId = id,
                ownerTab = OwnerTab.DASHBOARD,
                snackbarMessage = "Business registered! Status: $status."
            )
        }
    }

    /* ---------------- SUPER ADMIN CONSOLE ---------------- */
    fun loginAdmin(email: String, password: String): Boolean {
        val admin = _uiState.value.users.find { it.email.equals(email.trim(), ignoreCase = true) && it.role == "admin" }
        if (admin == null || admin.password != password) {
            showMessage("Invalid Super Admin credentials!")
            return false
        }
        _uiState.update {
            it.copy(
                adminUser = admin,
                activePortal = ActivePortal.ADMIN,
                adminTab = AdminTab.DASHBOARD,
                snackbarMessage = "Super Admin Console unlocked"
            )
        }
        return true
    }

    fun selectAdminTab(tab: AdminTab) {
        _uiState.update { it.copy(adminTab = tab) }
    }

    fun setAdminBizFilter(filter: String) {
        _uiState.update { it.copy(adminBizFilter = filter) }
    }

    fun logoutAdmin() {
        _uiState.update { it.copy(adminUser = null, activePortal = ActivePortal.CUSTOMER, snackbarMessage = "Logged out of Super Admin") }
    }

    fun adminSetBizStatus(bizId: String, status: String, verify: Boolean) {
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map {
                    if (it.id == bizId) it.copy(status = status, verified = verify) else it
                },
                snackbarMessage = "Listing marked $status!"
            )
        }
    }

    fun adminToggleVerify(bizId: String) {
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map { if (it.id == bizId) it.copy(verified = !it.verified) else it },
                snackbarMessage = "Verification toggled"
            )
        }
    }

    fun adminToggleFeatured(bizId: String) {
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map { if (it.id == bizId) it.copy(featured = !it.featured) else it },
                snackbarMessage = "Featured status updated"
            )
        }
    }

    fun adminDeleteBusiness(bizId: String) {
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.filterNot { it.id == bizId },
                snackbarMessage = "Business deleted"
            )
        }
    }

    fun adminAddCategory(name: String, emoji: String, desc: String) {
        if (name.isBlank()) return
        val cat = CategoryItem(
            id = "cat-${System.currentTimeMillis()}",
            name = name.trim(),
            emoji = emoji.ifBlank { "🏪" },
            bgHex = 0xFFEFF6FF,
            description = desc.trim(),
            order = _uiState.value.categories.size + 1,
            active = true
        )
        _uiState.update { it.copy(categories = it.categories + cat, snackbarMessage = "Category created!") }
    }

    fun adminToggleCategory(catId: String) {
        _uiState.update { state ->
            state.copy(categories = state.categories.map { if (it.id == catId) it.copy(active = !it.active) else it })
        }
    }

    fun adminClearReviewFlag(reviewId: String) {
        _uiState.update { state ->
            state.copy(
                reviews = state.reviews.map { if (it.id == reviewId) it.copy(reported = false) else it },
                snackbarMessage = "Flag cleared"
            )
        }
    }

    fun adminDeleteReview(reviewId: String) {
        _uiState.update { state ->
            state.copy(
                reviews = state.reviews.filterNot { it.id == reviewId },
                snackbarMessage = "Review deleted"
            )
        }
    }

    fun adminAddCoupon(code: String, pct: Int, maxDisc: Int, target: String) {
        if (code.isBlank()) return
        val coupon = CouponItem("cpn-${System.currentTimeMillis()}", code.trim().uppercase(), pct, maxDisc, target.ifBlank { "All Plans" }, true)
        _uiState.update { it.copy(coupons = listOf(coupon) + it.coupons, snackbarMessage = "Coupon ${coupon.code} created!") }
    }

    fun adminToggleCoupon(couponId: String) {
        _uiState.update { state ->
            state.copy(coupons = state.coupons.map { if (it.id == couponId) it.copy(active = !it.active) else it })
        }
    }

    fun adminToggleAd(adId: String) {
        _uiState.update { state ->
            state.copy(ads = state.ads.map {
                if (it.id == adId) it.copy(status = if (it.status == "Active") "Paused" else "Active") else it
            })
        }
    }

    fun adminResolveTicket(ticketId: String) {
        _uiState.update { state ->
            state.copy(
                tickets = state.tickets.map { if (it.id == ticketId) it.copy(status = "Resolved") else it },
                snackbarMessage = "Ticket resolved!"
            )
        }
    }

    fun adminSaveCms(about: String, privacy: String, terms: String) {
        _uiState.update { it.copy(cms = CmsContent(about, privacy, terms), snackbarMessage = "CMS updated live!") }
    }

    fun adminSendNotification(target: String, title: String, message: String) {
        if (title.isBlank() || message.isBlank()) return
        val n = AppNotification("ntf-${System.currentTimeMillis()}", target, title.trim(), message.trim(), "Just now", false)
        _uiState.update { it.copy(notifications = listOf(n) + it.notifications, snackbarMessage = "Notification dispatched!") }
    }

    fun adminSaveSettings(appName: String, razorpayKey: String, autoApprove: Boolean) {
        _uiState.update {
            it.copy(
                settings = AppSettings(appName.ifBlank { "LocalHub" }, it.settings.defaultCity, razorpayKey, autoApprove),
                snackbarMessage = "Settings saved!"
            )
        }
    }

    fun resetDemoData() {
        _uiState.value = LocalHubUiState(snackbarMessage = "Demo database reset complete!")
        savePrefs(_uiState.value)
    }

    /* ---------------- HELPERS ---------------- */
    fun getRatingFor(bizId: String): Pair<String, Int> {
        val list = _uiState.value.reviews.filter { it.bizId == bizId && it.status == "Approved" }
        if (list.isEmpty()) return "4.5" to 0
        val avg = list.sumOf { it.rating }.toDouble() / list.size
        return String.format(Locale.US, "%.1f", avg) to list.size
    }

    fun getCategory(catId: String): CategoryItem {
        return _uiState.value.categories.find { it.id == catId }
            ?: CategoryItem("cat-0", "General", "🏪", 0xFFF1F5F9, "", 99)
    }
}
