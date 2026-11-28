package com.example.data

import com.example.R
import com.example.model.*

object LocalHubSeedData {

    fun categoryImageRes(catId: String): Int = when (catId) {
        "cat-1" -> R.drawable.img_biz_restaurant
        "cat-2" -> R.drawable.img_biz_clinic
        "cat-3" -> R.drawable.img_biz_academy
        "cat-4" -> R.drawable.img_biz_salon
        "cat-5", "cat-14" -> R.drawable.img_biz_repair
        "cat-6" -> R.drawable.img_biz_garage
        "cat-7", "cat-15" -> R.drawable.img_biz_interiors
        "cat-8", "cat-12" -> R.drawable.img_biz_banquet
        "cat-9" -> R.drawable.img_biz_gadgets
        "cat-13" -> R.drawable.img_biz_fitness
        else -> R.drawable.img_hero_localhub
    }

    val categories = listOf(
        CategoryItem("cat-1", "Restaurants & Food", "🍽️", 0xFFFEF3C7, "Fine dining, cafes, cloud kitchens & street food", 1, true, listOf("North Indian", "South Indian", "Cafes & Bakery", "Fast Food")),
        CategoryItem("cat-2", "Hospitals & Healthcare", "🏥", 0xFFFEE2E2, "Multi-specialty hospitals, clinics & diagnostics", 2, true, listOf("Hospitals", "Dental Clinics", "Diagnostics", "Pharmacy")),
        CategoryItem("cat-3", "Education & Coaching", "🎓", 0xFFDBEAFE, "Coaching institutes, schools & skill training", 3, true, listOf("IIT/NEET Coaching", "IT & Coding", "Schools", "Music & Arts")),
        CategoryItem("cat-4", "Beauty & Spa", "💆‍♀️", 0xFFFCE7F3, "Unisex salons, spas, bridal makeup & wellness", 4, true, listOf("Hair Salon", "Bridal Makeup", "Spa & Massage", "Skin Clinic")),
        CategoryItem("cat-5", "Home Services", "🧹", 0xFFD1FAE5, "Plumbers, electricians, deep cleaning & pest control", 5, true, listOf("Electrician", "Plumber", "Deep Cleaning", "Pest Control")),
        CategoryItem("cat-6", "Automobile Services", "🚗", 0xFFE0E7FF, "Car garages, bike service, detailing & tyres", 6, true, listOf("Car Service", "Two Wheeler", "Car Wash", "Battery & Tyres")),
        CategoryItem("cat-7", "Real Estate", "🏢", 0xFFF3E8FF, "Property dealers, rentals, commercial & PG", 7, true, listOf("Buy/Sell Homes", "Rental Agents", "Commercial Space", "PG & Hostels")),
        CategoryItem("cat-8", "Hotels & Travel", "🏨", 0xFFCFFAFE, "Luxury hotels, resorts, tour operators & cabs", 8, true, listOf("Hotels", "Resorts", "Travel Agents", "Car Rentals")),
        CategoryItem("cat-9", "Electronics & Mobile", "📱", 0xFFE2E8F0, "Smartphones, laptops, appliances & accessories", 9, true, listOf("Mobile Stores", "Laptop & PC", "Home Appliances", "CCTV Security")),
        CategoryItem("cat-10", "Shopping & Fashion", "🛍️", 0xFFFFE4E6, "Boutiques, ethnic wear, footwear & jewellery", 10, true, listOf("Ethnic Wear", "Boutiques", "Jewellery", "Footwear")),
        CategoryItem("cat-11", "Professional Services", "💼", 0xFFFEF9C3, "CA, lawyers, tax consultants & digital agencies", 11, true, listOf("Chartered Accountant", "Legal & Advocates", "Web & Marketing", "Insurance")),
        CategoryItem("cat-12", "Events & Banquets", "🎉", 0xFFEDE9FE, "Wedding planners, photographers, DJs & caterers", 12, true, listOf("Wedding Planners", "Photography", "Catering", "Banquet Halls")),
        CategoryItem("cat-13", "Fitness & Gym", "🏋️", 0xFFDCFCE7, "Gyms, yoga studios, crossfit & personal trainers", 13, true, listOf("Gym & CrossFit", "Yoga Studio", "Zumba & Dance", "Nutritionist")),
        CategoryItem("cat-14", "Repair & Maintenance", "🔧", 0xFFFFEDD5, "AC repair, fridge, washing machine & mobile repair", 14, true, listOf("AC Repair", "Appliance Repair", "Mobile Repair", "Laptop Service")),
        CategoryItem("cat-15", "Construction & Interior", "🏗️", 0xFFF1F5F9, "Architects, interior designers, modular kitchen", 15, true, listOf("Interior Designers", "Architects", "Modular Kitchen", "Contractors"))
    )

    val plans = listOf(
        PlanItem("free", "Free Plan", 0, 365, 3, 1, false, listOf("Basic Business Listing", "Up to 3 Photos", "Basic Analytics Dashboard")),
        PlanItem("silver", "Silver Plan", 999, 90, 10, 2, false, listOf("Up to 10 Photos", "Full Business Analytics", "Priority Enquiry Access")),
        PlanItem("gold", "Gold Plan", 2499, 180, 25, 3, true, listOf("Featured Listing Badge", "Priority Search Placement", "Advanced Analytics", "Promotional Offers")),
        PlanItem("platinum", "Platinum Plan", 4999, 365, 100, 4, true, listOf("Premium Featured Listing", "Highest Search Priority", "Unlimited Photo Uploads", "Dedicated Support & Promo"))
    )

    val businesses = listOf(
        BusinessItem(
            id = "biz-1", ownerId = "usr-owner-1", name = "Spice Garden Kitchen & Bar", catId = "cat-1", subcat = "North Indian",
            description = "Authentic Mughlai, Tandoori & modern Indian cuisine with rooftop seating and live acoustic evenings.",
            address = "100 Feet Road, HAL 2nd Stage, Indiranagar", city = "Bengaluru", state = "Karnataka", pin = "560038",
            phone = "+91 9845011223", whatsapp = "919845011223", email = "hello@spicegarden.in", website = "https://spicegarden.in",
            gst = "29ABCDE1234F1Z5", openNow = true, hours = "11:00 AM - 11:30 PM",
            schedule = mapOf("Mon" to "11 AM - 11:30 PM", "Tue" to "11 AM - 11:30 PM", "Wed" to "11 AM - 11:30 PM", "Thu" to "11 AM - 11:30 PM", "Fri" to "11 AM - 12:30 AM", "Sat" to "11 AM - 12:30 AM", "Sun" to "11 AM - 11:30 PM"),
            status = "Approved", verified = true, featured = true, planId = "platinum", planExpiry = "2027-05-01",
            distanceKm = 1.2, priceRange = "₹₹", mapX = 0.48f, mapY = 0.42f, emoji = "🍛",
            imageRes = R.drawable.img_biz_restaurant, views = 1420, searches = 3890, calls = 214, waClicks = 178, createdAt = "2026-08-12",
            services = listOf(ServiceOffering("Rooftop Table Reservation", "Free"), ServiceOffering("Corporate Buffet Lunch", "₹599 / person"), ServiceOffering("Private Party Catering", "₹750 / plate")),
            products = listOf(ServiceOffering("Royal Nawabi Thali", "₹499"), ServiceOffering("Smoked Butter Chicken", "₹420")),
            offers = listOf("FLAT 20% OFF on Weekday Lunch", "Free Dessert on orders above ₹1200"),
            faqs = listOf(FaqItem("Is valet parking available?", "Yes, complimentary valet parking is available all day."), FaqItem("Do you serve Jain food?", "Yes, dedicated Jain preparation is available on request.")),
            docs = listOf("FSSAI License Verified", "GST Certificate Verified")
        ),
        BusinessItem(
            id = "biz-2", ownerId = "usr-owner-2", name = "Apollo Care Multi-Specialty Clinic", catId = "cat-2", subcat = "Hospitals",
            description = "24x7 emergency care, cardiology, pediatrics, dental & digital diagnostics lab under one roof.",
            address = "12th Main Road, Indiranagar", city = "Bengaluru", state = "Karnataka", pin = "560038",
            phone = "+91 9845022334", whatsapp = "919845022334", email = "care@apollocarelocal.in", website = "https://apollocarelocal.in",
            gst = "29AAPCA4321B1Z2", openNow = true, hours = "Open 24 Hours",
            schedule = mapOf("Mon" to "24 Hours", "Tue" to "24 Hours", "Wed" to "24 Hours", "Thu" to "24 Hours", "Fri" to "24 Hours", "Sat" to "24 Hours", "Sun" to "24 Hours"),
            status = "Approved", verified = true, featured = true, planId = "gold", planExpiry = "2027-02-15",
            distanceKm = 0.8, priceRange = "₹₹", mapX = 0.32f, mapY = 0.55f, emoji = "🏥",
            imageRes = R.drawable.img_biz_clinic, views = 2150, searches = 5100, calls = 490, waClicks = 310, createdAt = "2026-07-19",
            services = listOf(ServiceOffering("General Physician Consultation", "₹500"), ServiceOffering("Full Body Health Checkup", "₹1,499"), ServiceOffering("Home Blood Sample Pickup", "₹150")),
            products = listOf(ServiceOffering("Diabetes Care Package", "₹999")),
            offers = listOf("30% OFF Full Body Checkup Package"),
            faqs = listOf(FaqItem("Is cashless insurance accepted?", "Yes, all major TPA & health insurers are accepted.")),
            docs = listOf("Clinical Establishment Reg #KA-9921")
        ),
        BusinessItem(
            id = "biz-3", ownerId = "usr-owner-1", name = "Aura Luxe Salon & Spa", catId = "cat-4", subcat = "Hair Salon",
            description = "Award-winning unisex salon offering Keratin treatments, bridal makeup, Korean facials & aroma spa.",
            address = "Koramangala 4th Block, Near Sony World", city = "Bengaluru", state = "Karnataka", pin = "560034",
            phone = "+91 9900112233", whatsapp = "919900112233", email = "book@auraluxe.in", website = "https://auraluxe.in",
            gst = "", openNow = true, hours = "10:00 AM - 9:00 PM",
            schedule = mapOf("Mon" to "10 AM - 9 PM", "Tue" to "10 AM - 9 PM", "Wed" to "10 AM - 9 PM", "Thu" to "10 AM - 9 PM", "Fri" to "10 AM - 9:30 PM", "Sat" to "9:30 AM - 9:30 PM", "Sun" to "9:30 AM - 9:30 PM"),
            status = "Approved", verified = true, featured = true, planId = "gold", planExpiry = "2027-03-10",
            distanceKm = 2.4, priceRange = "₹₹₹", mapX = 0.68f, mapY = 0.66f, emoji = "💇‍♀️",
            imageRes = R.drawable.img_biz_salon, views = 980, searches = 2340, calls = 155, waClicks = 245, createdAt = "2026-09-02",
            services = listOf(ServiceOffering("Haircut & Styling", "₹699"), ServiceOffering("Keratin Smooth Therapy", "₹3,999"), ServiceOffering("Deep Tissue Aroma Spa", "₹1,999")),
            products = listOf(ServiceOffering("Argan Hair Serum 100ml", "₹850")),
            offers = listOf("FLAT ₹500 OFF on Spa + Haircut Combo"),
            faqs = listOf(FaqItem("Do I need prior appointment?", "Walk-ins are welcome, weekends booking is recommended.")),
            docs = listOf("Trade License Verified")
        ),
        BusinessItem(
            id = "biz-4", ownerId = "usr-owner-3", name = "CoolTech AC & Appliance Repair", catId = "cat-14", subcat = "AC Repair",
            description = "Same-day doorstep repair for Split/Window AC, Refrigerator, Washing Machine & Microwave with 90-day warranty.",
            address = "HSR Layout Sector 2, 27th Main", city = "Bengaluru", state = "Karnataka", pin = "560102",
            phone = "+91 9741234567", whatsapp = "919741234567", email = "support@cooltechrepair.in", website = "",
            gst = "29BBCDE9876K1Z1", openNow = true, hours = "8:00 AM - 9:00 PM",
            schedule = mapOf("Mon" to "8 AM - 9 PM", "Tue" to "8 AM - 9 PM", "Wed" to "8 AM - 9 PM", "Thu" to "8 AM - 9 PM", "Fri" to "8 AM - 9 PM", "Sat" to "8 AM - 9 PM", "Sun" to "9 AM - 7 PM"),
            status = "Approved", verified = true, featured = false, planId = "silver", planExpiry = "2027-01-20",
            distanceKm = 3.1, priceRange = "₹", mapX = 0.76f, mapY = 0.30f, emoji = "❄️",
            imageRes = R.drawable.img_biz_repair, views = 870, searches = 2900, calls = 320, waClicks = 280, createdAt = "2026-10-14",
            services = listOf(ServiceOffering("Foam-Jet AC Service", "₹499"), ServiceOffering("AC Gas Refill (R32/R410)", "₹2,199"), ServiceOffering("Washing Machine Checkup", "₹299")),
            products = listOf(ServiceOffering("Heavy Duty AC Stabilizer", "₹2,499")),
            offers = listOf("Zero Visiting Charge on Repair Confirmation"),
            faqs = listOf(FaqItem("Is warranty provided?", "Yes, 90-day service warranty on all replaced spare parts.")),
            docs = listOf("GST Certificate Verified")
        ),
        BusinessItem(
            id = "biz-5", ownerId = "usr-owner-2", name = "CodeCraft IIT & Tech Academy", catId = "cat-3", subcat = "IT & Coding",
            description = "Premier coaching for JEE, NEET, Full-Stack Software Engineering & Data Science with live placement support.",
            address = "Jayanagar 4th Block, 11th Main", city = "Bengaluru", state = "Karnataka", pin = "560011",
            phone = "+91 9880112244", whatsapp = "919880112244", email = "admissions@codecraft.edu.in", website = "https://codecraft.edu.in",
            gst = "", openNow = true, hours = "8:30 AM - 8:00 PM",
            schedule = mapOf("Mon" to "8:30 AM - 8 PM", "Tue" to "8:30 AM - 8 PM", "Wed" to "8:30 AM - 8 PM", "Thu" to "8:30 AM - 8 PM", "Fri" to "8:30 AM - 8 PM", "Sat" to "9 AM - 6 PM", "Sun" to "Closed"),
            status = "Approved", verified = true, featured = true, planId = "gold", planExpiry = "2027-04-12",
            distanceKm = 4.5, priceRange = "₹₹", mapX = 0.22f, mapY = 0.75f, emoji = "🎓",
            imageRes = R.drawable.img_biz_academy, views = 1120, searches = 1940, calls = 185, waClicks = 162, createdAt = "2026-09-20",
            services = listOf(ServiceOffering("Full Stack Bootcamp (6 Mo)", "₹35,000"), ServiceOffering("JEE Foundation Batch", "₹48,000")),
            products = listOf(ServiceOffering("DSA Interview Prep Kit", "₹999")),
            offers = listOf("Free 7-Day Demo Classes + Scholarship Test"),
            faqs = listOf(FaqItem("Are weekend batches available?", "Yes, dedicated weekend batches for working professionals.")),
            docs = listOf("Trust Registration Certificate")
        ),
        BusinessItem(
            id = "biz-6", ownerId = "usr-owner-3", name = "IronPulse Fitness & CrossFit", catId = "cat-13", subcat = "Gym & CrossFit",
            description = "12,000 sq.ft imported equipment gym, certified personal trainers, steam room & group Zumba classes.",
            address = "MG Road, Church Street Corner", city = "Bengaluru", state = "Karnataka", pin = "560001",
            phone = "+91 9611223344", whatsapp = "919611223344", email = "fit@ironpulse.in", website = "",
            gst = "", openNow = true, hours = "5:30 AM - 10:30 PM",
            schedule = mapOf("Mon" to "5:30 AM - 10:30 PM", "Tue" to "5:30 AM - 10:30 PM", "Wed" to "5:30 AM - 10:30 PM", "Thu" to "5:30 AM - 10:30 PM", "Fri" to "5:30 AM - 10:30 PM", "Sat" to "6 AM - 9 PM", "Sun" to "7 AM - 2 PM"),
            status = "Approved", verified = true, featured = false, planId = "silver", planExpiry = "2027-01-30",
            distanceKm = 2.9, priceRange = "₹₹", mapX = 0.40f, mapY = 0.24f, emoji = "🏋️",
            imageRes = R.drawable.img_biz_fitness, views = 740, searches = 1620, calls = 98, waClicks = 134, createdAt = "2026-10-28",
            services = listOf(ServiceOffering("Monthly Membership", "₹2,200"), ServiceOffering("Annual Transformation Plan", "₹14,999")),
            products = listOf(ServiceOffering("Whey Isolate 2kg", "₹4,499")),
            offers = listOf("3 Days Free Trial Pass"),
            faqs = listOf(FaqItem("Is trainer guidance included?", "General floor trainer is included in all plans.")),
            docs = listOf("Shop & Establishment License")
        ),
        BusinessItem(
            id = "biz-7", ownerId = "usr-owner-2", name = "GadgetZone Apple & Laptop Hub", catId = "cat-9", subcat = "Mobile Stores",
            description = "Authorized multi-brand smartphone, MacBook & accessories store with instant exchange & EMI.",
            address = "SP Road & Indiranagar 80ft Road", city = "Bengaluru", state = "Karnataka", pin = "560038",
            phone = "+91 9988776655", whatsapp = "919988776655", email = "sales@gadgetzone.in", website = "https://gadgetzone.in",
            gst = "29AADCG7788L1Z9", openNow = true, hours = "10:30 AM - 9:30 PM",
            schedule = mapOf("Mon" to "10:30 AM - 9:30 PM", "Tue" to "10:30 AM - 9:30 PM", "Wed" to "10:30 AM - 9:30 PM", "Thu" to "10:30 AM - 9:30 PM", "Fri" to "10:30 AM - 9:30 PM", "Sat" to "10:30 AM - 9:30 PM", "Sun" to "11 AM - 8 PM"),
            status = "Approved", verified = true, featured = false, planId = "free", planExpiry = "2027-11-01",
            distanceKm = 1.5, priceRange = "₹₹₹", mapX = 0.57f, mapY = 0.48f, emoji = "📱",
            imageRes = R.drawable.img_biz_gadgets, views = 610, searches = 1480, calls = 112, waClicks = 89, createdAt = "2026-11-05",
            services = listOf(ServiceOffering("Phone Screen Replacement", "₹1,999+"), ServiceOffering("Old Phone Instant Buyback", "Best Value")),
            products = listOf(ServiceOffering("MagSafe Fast Charger", "₹1,799")),
            offers = listOf("0% Down Payment on Bajaj & HDFC Cards"),
            faqs = listOf(FaqItem("Do you sell GST billed products?", "Yes, 100% genuine GST invoice with brand warranty.")),
            docs = listOf("GST Certificate Verified")
        ),
        BusinessItem(
            id = "biz-8", ownerId = "usr-owner-3", name = "UrbanNest Interiors & Modular", catId = "cat-15", subcat = "Interior Designers",
            description = "Turnkey home interiors, modular kitchens, wardrobes & 3D architectural visualization.",
            address = "Whitefield Main Road, Near ITPL", city = "Bengaluru", state = "Karnataka", pin = "560066",
            phone = "+91 9844556677", whatsapp = "919844556677", email = "design@urbannest.in", website = "https://urbannest.in",
            gst = "29AABCU5566M1Z3", openNow = false, hours = "10:00 AM - 7:00 PM",
            schedule = mapOf("Mon" to "10 AM - 7 PM", "Tue" to "10 AM - 7 PM", "Wed" to "10 AM - 7 PM", "Thu" to "10 AM - 7 PM", "Fri" to "10 AM - 7 PM", "Sat" to "10 AM - 7 PM", "Sun" to "By Appt"),
            status = "Approved", verified = true, featured = true, planId = "platinum", planExpiry = "2027-06-15",
            distanceKm = 6.2, priceRange = "₹₹₹", mapX = 0.84f, mapY = 0.50f, emoji = "🏠",
            imageRes = R.drawable.img_biz_interiors, views = 1320, searches = 2670, calls = 164, waClicks = 210, createdAt = "2026-11-12",
            services = listOf(ServiceOffering("2BHK Full Home Interior", "₹4.5 Lakh+"), ServiceOffering("Modular Kitchen Setup", "₹1.2 Lakh+")),
            products = listOf(ServiceOffering("Custom Study Workstation", "₹24,000")),
            offers = listOf("Free 3D Home Design Consultation"),
            faqs = listOf(FaqItem("What is the delivery timeline?", "45 days guaranteed handover after design sign-off.")),
            docs = listOf("GST & ISO 9001 Certified")
        ),
        BusinessItem(
            id = "biz-9", ownerId = "usr-owner-1", name = "SwiftWheels Multi-Car Garage", catId = "cat-6", subcat = "Car Service",
            description = "Periodic car servicing, denting-painting, ceramic coating & 24hr roadside assistance.",
            address = "Outer Ring Road, Marathahalli", city = "Bengaluru", state = "Karnataka", pin = "560037",
            phone = "+91 9739001122", whatsapp = "919739001122", email = "service@swiftwheels.in", website = "",
            gst = "", openNow = true, hours = "8:30 AM - 8:30 PM",
            schedule = mapOf("Mon" to "8:30 AM - 8:30 PM", "Tue" to "8:30 AM - 8:30 PM", "Wed" to "8:30 AM - 8:30 PM", "Thu" to "8:30 AM - 8:30 PM", "Fri" to "8:30 AM - 8:30 PM", "Sat" to "8:30 AM - 8:30 PM", "Sun" to "9 AM - 5 PM"),
            status = "Pending", verified = false, featured = false, planId = "free", planExpiry = "2027-11-25",
            distanceKm = 5.0, priceRange = "₹₹", mapX = 0.70f, mapY = 0.82f, emoji = "🚗",
            imageRes = R.drawable.img_biz_garage, views = 42, searches = 110, calls = 4, waClicks = 2, createdAt = "2026-11-26",
            services = listOf(ServiceOffering("Periodic Car Service", "₹2,499"), ServiceOffering("3M Ceramic Coating", "₹11,999")),
            offers = listOf("Free Pickup & Drop"),
            faqs = listOf(FaqItem("Do you use OEM spare parts?", "Yes, 100% genuine OES/OEM spares.")),
            docs = listOf("Trade License Uploaded (Awaiting Review)")
        ),
        BusinessItem(
            id = "biz-10", ownerId = "usr-owner-2", name = "Royal Banquet & Wedding Co.", catId = "cat-12", subcat = "Wedding Planners",
            description = "AC banquet halls for 500 guests, floral decor, live DJ & bespoke wedding planning services.",
            address = "Sadashivanagar Palace Road", city = "Bengaluru", state = "Karnataka", pin = "560080",
            phone = "+91 9845998877", whatsapp = "919845998877", email = "events@royalbanquet.in", website = "",
            gst = "", openNow = true, hours = "9:00 AM - 10:00 PM",
            schedule = mapOf("Mon" to "9 AM - 10 PM", "Tue" to "9 AM - 10 PM", "Wed" to "9 AM - 10 PM", "Thu" to "9 AM - 10 PM", "Fri" to "9 AM - 10 PM", "Sat" to "9 AM - 10 PM", "Sun" to "9 AM - 10 PM"),
            status = "Pending", verified = false, featured = false, planId = "silver", planExpiry = "2027-02-28",
            distanceKm = 5.8, priceRange = "₹₹₹", mapX = 0.18f, mapY = 0.32f, emoji = "🎉",
            imageRes = R.drawable.img_biz_banquet, views = 15, searches = 40, calls = 1, waClicks = 1, createdAt = "2026-11-27",
            services = listOf(ServiceOffering("Full Day Banquet Package", "₹1,25,000")),
            offers = listOf("10% Early Bird Booking Discount"),
            docs = listOf("Fire NOC & GST Uploaded")
        )
    )

    val users = listOf(
        UserAccount("usr-cust-1", "Aarav Sharma", "9876543210", "aarav@gmail.com", role = "customer", city = "Bengaluru", addresses = listOf("Flat 402, Palm Grove, Indiranagar", "WeWork Galaxy, Residency Road"), referralCode = "AARAV500", rewards = 250),
        UserAccount("usr-cust-2", "Priya Nair", "9876500011", "priya.nair@yahoo.com", role = "customer", city = "Bengaluru", addresses = listOf("Koramangala 6th Block"), referralCode = "PRIYA200", rewards = 100),
        UserAccount("usr-owner-1", "Vikram Malhotra", "9845011223", "owner@spicegarden.in", "owner123", role = "owner", city = "Bengaluru"),
        UserAccount("usr-owner-2", "Dr. Kavita Rao", "9845022334", "care@apollocarelocal.in", "owner123", role = "owner", city = "Bengaluru"),
        UserAccount("usr-owner-3", "Rohan Verma", "9741234567", "support@cooltechrepair.in", "owner123", role = "owner", city = "Bengaluru"),
        UserAccount("usr-admin-1", "Super Admin", "9000000000", "admin@localhub.in", "admin123", role = "admin", city = "Bengaluru")
    )

    val reviews = listOf(
        ReviewItem("rev-1", "biz-1", "usr-cust-1", "Aarav Sharma", 5, "Amazing butter chicken and rooftop ambience! Staff was super courteous.", "2026-11-18", hasPhoto = true),
        ReviewItem("rev-2", "biz-1", "usr-cust-2", "Priya Nair", 4, "Great live music on Friday night. Slightly crowded after 9 PM.", "2026-11-10"),
        ReviewItem("rev-3", "biz-2", "usr-cust-1", "Aarav Sharma", 5, "Very clean clinic, got full body checkup done in under 45 minutes.", "2026-11-02"),
        ReviewItem("rev-4", "biz-3", "usr-cust-2", "Priya Nair", 5, "Best keratin treatment in Koramangala! Totally worth it.", "2026-11-14", hasPhoto = true),
        ReviewItem("rev-5", "biz-4", "usr-cust-1", "Aarav Sharma", 4, "Technician arrived within 2 hours and fixed AC cooling issue.", "2026-11-20", reported = true)
    )

    val enquiries = listOf(
        EnquiryItem("enq-1", "biz-1", "Spice Garden Kitchen & Bar", "usr-cust-1", "Aarav Sharma", "9876543210", "Private Party Catering", "Looking for dinner buffet for 25 guests this Saturday.", "Indiranagar", "2026-11-24", "New"),
        EnquiryItem("enq-2", "biz-2", "Apollo Care Multi-Specialty Clinic", "usr-cust-1", "Aarav Sharma", "9876543210", "Full Body Health Checkup", "Need morning home sample collection slot.", "Indiranagar", "2026-11-21", "Contacted", "Called patient, slot booked for 7:30 AM."),
        EnquiryItem("enq-3", "biz-4", "CoolTech AC & Appliance Repair", "usr-cust-2", "Priya Nair", "9876500011", "Foam-Jet AC Service", "2 Split ACs need servicing before summer.", "Koramangala", "2026-11-19", "Completed", "Technician Ramesh completed job. Paid ₹998.")
    )

    val payments = listOf(
        PaymentItem("pay-9001", "pay_RZP_882190", "biz-1", "Spice Garden Kitchen & Bar", "Platinum Plan", 4999, "Subscription", "Success", "2026-11-01"),
        PaymentItem("pay-9002", "pay_RZP_882411", "biz-2", "Apollo Care Multi-Specialty Clinic", "Gold Plan", 2499, "Subscription", "Success", "2026-11-09"),
        PaymentItem("pay-9003", "pay_RZP_882690", "biz-3", "Aura Luxe Salon & Spa", "Gold Plan", 2499, "Subscription", "Success", "2026-11-15"),
        PaymentItem("pay-9004", "pay_RZP_882995", "biz-8", "UrbanNest Interiors & Modular", "Platinum Plan", 4999, "Subscription", "Success", "2026-11-18"),
        PaymentItem("pay-9005", "pay_RZP_883102", "biz-4", "CoolTech AC & Appliance Repair", "Silver Plan", 999, "Subscription", "Success", "2026-11-22"),
        PaymentItem("pay-9006", "pay_RZP_883450", "biz-1", "Spice Garden Kitchen & Bar", "Home Banner Ad", 1500, "Advertisement", "Success", "2026-11-25")
    )

    val ads = listOf(
        AdCampaign("ad-1", "Festive Dining Carnival", "biz-1", "Spice Garden Kitchen & Bar", "Home Page Banner", "Bengaluru", 5000, "Active", "Flat 20% OFF on Rooftop Dining & Parties!", "Explore Menu"),
        AdCampaign("ad-2", "Winter Full Body Checkup", "biz-2", "Apollo Care Multi-Specialty Clinic", "Featured Business", "Bengaluru", 3500, "Active", "Preventive Health Checkup starting ₹999", "Book Slot")
    )

    val coupons = listOf(
        CouponItem("cpn-1", "LOCAL20", 20, 1000, "Subscriptions & Ads", true),
        CouponItem("cpn-2", "WELCOME500", 15, 500, "First Business Upgrade", true)
    )

    val notifications = listOf(
        AppNotification("ntf-1", "all", "Flat 20% OFF at Spice Garden!", "Weekend rooftop dining offer live in Indiranagar.", "2h ago", false),
        AppNotification("ntf-2", "customer", "Enquiry Update: Apollo Care", "Your health checkup enquiry was marked Contacted.", "1d ago", false),
        AppNotification("ntf-3", "owner", "New Enquiry Received", "Aarav Sharma requested Private Party Catering.", "3h ago", false)
    )

    val tickets = listOf(
        SupportTicket("tkt-101", "Aarav Sharma", "Customer", "Unable to upload second review photo", "Open", "2026-11-26"),
        SupportTicket("tkt-102", "Vikram Malhotra", "Business Owner", "Need GST invoice PDF for Platinum upgrade", "Resolved", "2026-11-20")
    )

    val cms = CmsContent(
        about = "LOCALHUB is India’s unified local business discovery and digital growth platform connecting millions of customers with verified neighborhood shops, doctors, restaurants, and service experts.",
        privacy = "We respect your privacy. Phone numbers and enquiries are shared only with the businesses you explicitly contact. Payment credentials are processed securely via Razorpay webhooks.",
        terms = "Businesses listed on LOCALHUB undergo verification checks. Fake reviews or spam enquiries are strictly prohibited and subject to account suspension."
    )
}
