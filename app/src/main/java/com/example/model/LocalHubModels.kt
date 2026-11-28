package com.example.model

import androidx.annotation.DrawableRes

enum class ActivePortal { CUSTOMER, OWNER, ADMIN }

enum class CustomerTab(val label: String) {
    HOME("Home"),
    CATEGORIES("Categories"),
    SEARCH("Explore"),
    ENQUIRIES("Enquiries"),
    PROFILE("Profile")
}

enum class OwnerTab(val label: String) {
    DASHBOARD("Dashboard"),
    PROFILE("Manage Biz"),
    ENQUIRIES("Enquiries"),
    SUBSCRIPTIONS("Plans"),
    REGISTER("Add Biz")
}

enum class AdminTab(val label: String) {
    DASHBOARD("Overview"),
    APPROVALS("Approvals"),
    BUSINESSES("Businesses"),
    CATEGORIES("Categories"),
    ENQUIRIES("Enquiries"),
    REVIEWS("Reviews"),
    PAYMENTS("Payments"),
    ADS_COUPONS("Ads & Coupons"),
    CMS_SUPPORT("CMS & Support"),
    SETTINGS("Settings")
}

data class CategoryItem(
    val id: String,
    val name: String,
    val emoji: String,
    val bgHex: Long,
    val description: String,
    val order: Int,
    val active: Boolean = true,
    val subcategories: List<String> = emptyList()
)

data class ServiceOffering(val name: String, val price: String)
data class FaqItem(val question: String, val answer: String)

data class BusinessItem(
    val id: String,
    val ownerId: String,
    val name: String,
    val catId: String,
    val subcat: String,
    val description: String,
    val address: String,
    val city: String,
    val state: String,
    val pin: String,
    val phone: String,
    val whatsapp: String,
    val email: String,
    val website: String,
    val gst: String,
    val openNow: Boolean,
    val hours: String,
    val schedule: Map<String, String>,
    val status: String, // Approved, Pending, Rejected, Suspended
    val verified: Boolean,
    val featured: Boolean,
    val planId: String,
    val planExpiry: String,
    val distanceKm: Double,
    val priceRange: String,
    val mapX: Float, // 0..1 normalized
    val mapY: Float, // 0..1 normalized
    val emoji: String,
    @DrawableRes val imageRes: Int,
    val views: Int,
    val searches: Int,
    val calls: Int,
    val waClicks: Int,
    val createdAt: String,
    val services: List<ServiceOffering> = emptyList(),
    val products: List<ServiceOffering> = emptyList(),
    val offers: List<String> = emptyList(),
    val faqs: List<FaqItem> = emptyList(),
    val docs: List<String> = emptyList()
)

data class UserAccount(
    val id: String,
    val name: String,
    val mobile: String,
    val email: String,
    val password: String = "",
    val role: String, // customer, owner, admin
    val city: String,
    val addresses: List<String> = emptyList(),
    val active: Boolean = true,
    val referralCode: String = "",
    val rewards: Int = 0
)

data class ReviewItem(
    val id: String,
    val bizId: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val text: String,
    val date: String,
    val hasPhoto: Boolean = false,
    val reported: Boolean = false,
    val status: String = "Approved"
)

data class EnquiryItem(
    val id: String,
    val bizId: String,
    val bizName: String,
    val userId: String,
    val customerName: String,
    val mobile: String,
    val service: String,
    val message: String,
    val location: String,
    val date: String,
    val status: String, // New, Contacted, In Progress, Completed, Cancelled
    val notes: String = ""
)

data class PlanItem(
    val id: String,
    val name: String,
    val price: Int,
    val durationDays: Int,
    val photoLimit: Int,
    val priority: Int,
    val featured: Boolean,
    val features: List<String>
)

data class PaymentItem(
    val id: String,
    val razorpayId: String,
    val bizId: String,
    val bizName: String,
    val planName: String,
    val amount: Int,
    val type: String,
    val status: String,
    val date: String
)

data class AdCampaign(
    val id: String,
    val name: String,
    val bizId: String,
    val bizName: String,
    val type: String,
    val targetCity: String,
    val budget: Int,
    val status: String,
    val headline: String,
    val cta: String
)

data class CouponItem(
    val id: String,
    val code: String,
    val discountPct: Int,
    val maxDiscount: Int,
    val target: String,
    val active: Boolean
)

data class AppNotification(
    val id: String,
    val target: String,
    val title: String,
    val message: String,
    val time: String,
    val read: Boolean
)

data class SupportTicket(
    val id: String,
    val user: String,
    val role: String,
    val subject: String,
    val status: String,
    val date: String
)

data class CmsContent(
    val about: String,
    val privacy: String,
    val terms: String
)

data class AppSettings(
    val appName: String = "LocalHub",
    val defaultCity: String = "Indiranagar, Bengaluru",
    val razorpayKeyId: String = "rzp_live_localhub_demo99x",
    val autoApprove: Boolean = false
)

enum class SearchFilter(val label: String) {
    ALL("All"),
    VERIFIED("Verified"),
    OPEN("Open Now"),
    TOP_RATED("4.5+ Rated"),
    FEATURED("Featured")
}

enum class SortOption(val label: String) {
    RELEVANCE("Relevance"),
    DISTANCE("Nearest First"),
    RATING("Highest Rating"),
    POPULAR("Most Popular")
}
