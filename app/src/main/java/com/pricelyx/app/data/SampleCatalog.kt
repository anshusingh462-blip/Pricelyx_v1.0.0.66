package com.pricelyx.app.data

import com.pricelyx.app.model.*

object SampleCatalog {
    val everydayVerticals = listOf(
        EverydayVertical("Ride Compare", "SAVE", listOf("Namma Yatri" to 340.0, "Rapido Cab" to 355.0, "Uber Go" to 389.0, "Ola Mini" to 405.0)),
        EverydayVertical("Flight Compare", "HOT", listOf("Ixigo" to 4150.0, "Cleartrip" to 4210.0, "Skyscanner" to 4290.0, "MakeMyTrip" to 4380.0)),
        EverydayVertical("Hotel Compare", "DEAL", listOf("Agoda" to 2850.0, "Goibibo" to 3090.0, "Booking.com" to 3190.0, "MakeMyTrip" to 3250.0)),
        EverydayVertical("Bus Compare", "ROUTE", listOf("RedBus" to 690.0, "AbhiBus" to 720.0, "Ixigo Bus" to 745.0, "MakeMyTrip" to 780.0)),
        EverydayVertical("Train Compare", "RAIL", listOf("ConfirmTkt" to 540.0, "Ixigo Trains" to 540.0, "RailYatri" to 555.0, "MakeMyTrip" to 565.0)),
        EverydayVertical("Car Rental", "TRIP", listOf("Zoomcar" to 1890.0, "Savaari" to 2150.0, "Revv" to 2290.0, "Uber Intercity" to 2490.0)),
        EverydayVertical("Grocery Compare", "BETA", listOf("BigBasket" to 389.0, "Zepto" to 398.0, "Blinkit" to 412.0, "Instamart" to 425.0)),
        EverydayVertical("Food Compare", "NEW", listOf("ONDC" to 210.0, "EatClub" to 235.0, "Zomato" to 265.0, "Swiggy" to 272.0)),
        EverydayVertical("Gift Card", "OFF", listOf("Amazon Pay (2% off)" to 980.0, "Flipkart (3% off)" to 970.0, "Myntra (5% off)" to 950.0))
    )

    val trendingCategories = listOf(
        "Mobiles & Tablets", "TVs & Appliances", "Electronics",
        "Fashion", "Home & Kitchen", "Beauty & Toys"
    )

    val trendingGroceryItems = listOf("Milk", "Curd", "Paneer", "Eggs", "Bread", "Atta", "Rice", "Ghee", "Tea", "Coffee", "Detergent")
    val popularGroceryBrands = listOf("Amul", "Mother Dairy", "Aashirvaad", "Tata Sampann", "Heritage", "Visakha Dairy")

    val quickCommerceItems = listOf(
        GroceryCompareItem(
            name = "Daily Health Toned Milk (500 ml)",
            brand = "Heritage",
            quotes = listOf(
                QuickCommerceQuote("Flipkart Minutes", "6 min", 28.0, "500 ml", "5.6/100 ml"),
                QuickCommerceQuote("Amazon Now", "N/A", 29.0, "500 ml", "5.8/100 ml"),
                QuickCommerceQuote("Zepto", "16 min", 30.0, "500 ml", "6.0/100 ml"),
                QuickCommerceQuote("BigBasket", "8 min", 30.0, "500 ml", "6.0/100 ml"),
                QuickCommerceQuote("Blinkit", "8 min", 30.0, "500 ml", "6.0/100 ml"),
                QuickCommerceQuote("Swiggy Instamart", "4 min", 30.0, "500 ml", "6.0/100 ml")
            )
        ),
        GroceryCompareItem(
            name = "Pasteurised Full Cream Milk (500 ml)",
            brand = "Visakha Dairy",
            quotes = listOf(
                QuickCommerceQuote("Swiggy Instamart", "4 min", 35.0, "500 ml", "7.0/100 ml"),
                QuickCommerceQuote("BigBasket", "8 min", 35.0, "500 ml", "7.0/100 ml"),
                QuickCommerceQuote("Flipkart Minutes", "6 min", 35.0, "500 ml", "7.0/100 ml"),
                QuickCommerceQuote("Blinkit", "8 min", 36.0, "500 ml", "7.2/100 ml"),
                QuickCommerceQuote("Zepto", "16 min", 36.0, "500 ml", "7.2/100 ml")
            )
        ),
        GroceryCompareItem(
            name = "Classic Curd (400 g)",
            brand = "Mother Dairy",
            quotes = listOf(
                QuickCommerceQuote("Blinkit", "8 min", 52.0, "400 g", "13.0/100 g"),
                QuickCommerceQuote("Zepto", "10 min", 54.0, "400 g", "13.5/100 g"),
                QuickCommerceQuote("BigBasket", "12 min", 55.0, "400 g", "13.8/100 g"),
                QuickCommerceQuote("Swiggy Instamart", "7 min", 57.0, "400 g", "14.2/100 g")
            )
        ),
        GroceryCompareItem(
            name = "Fresh Paneer (200 g)",
            brand = "Milky Mist",
            quotes = listOf(
                QuickCommerceQuote("Blinkit", "8 min", 88.0, "200 g", "44.0/100 g"),
                QuickCommerceQuote("Zepto", "10 min", 90.0, "200 g", "45.0/100 g"),
                QuickCommerceQuote("BigBasket", "12 min", 92.0, "200 g", "46.0/100 g"),
                QuickCommerceQuote("Swiggy Instamart", "7 min", 95.0, "200 g", "47.5/100 g")
            )
        ),
        GroceryCompareItem(
            name = "Farm White Eggs (6 pcs)",
            brand = "Fresho",
            quotes = listOf(
                QuickCommerceQuote("BigBasket", "10 min", 46.0, "6 pcs", "7.7/pc"),
                QuickCommerceQuote("Flipkart Minutes", "9 min", 48.0, "6 pcs", "8.0/pc"),
                QuickCommerceQuote("Zepto", "11 min", 49.0, "6 pcs", "8.2/pc"),
                QuickCommerceQuote("Blinkit", "8 min", 51.0, "6 pcs", "8.5/pc")
            )
        ),
        GroceryCompareItem(
            name = "Whole Wheat Bread (400 g)",
            brand = "Britannia",
            quotes = listOf(
                QuickCommerceQuote("Zepto", "9 min", 48.0, "400 g", "12.0/100 g"),
                QuickCommerceQuote("Blinkit", "8 min", 50.0, "400 g", "12.5/100 g"),
                QuickCommerceQuote("Swiggy Instamart", "6 min", 50.0, "400 g", "12.5/100 g"),
                QuickCommerceQuote("BigBasket", "12 min", 52.0, "400 g", "13.0/100 g")
            )
        ),
        GroceryCompareItem(
            name = "Shudh Chakki Atta (5 kg)",
            brand = "Aashirvaad",
            quotes = listOf(
                QuickCommerceQuote("Flipkart Minutes", "12 min", 249.0, "5 kg", "5.0/100 g"),
                QuickCommerceQuote("Amazon Now", "15 min", 254.0, "5 kg", "5.1/100 g"),
                QuickCommerceQuote("BigBasket", "14 min", 259.0, "5 kg", "5.2/100 g"),
                QuickCommerceQuote("Blinkit", "10 min", 265.0, "5 kg", "5.3/100 g")
            )
        ),
        GroceryCompareItem(
            name = "Basmati Rice Classic (5 kg)",
            brand = "India Gate",
            quotes = listOf(
                QuickCommerceQuote("Amazon Now", "18 min", 479.0, "5 kg", "9.6/100 g"),
                QuickCommerceQuote("BigBasket", "15 min", 489.0, "5 kg", "9.8/100 g"),
                QuickCommerceQuote("Zepto", "14 min", 495.0, "5 kg", "9.9/100 g"),
                QuickCommerceQuote("Blinkit", "12 min", 499.0, "5 kg", "10.0/100 g")
            )
        ),
        GroceryCompareItem(
            name = "Pure Cow Ghee (500 ml)",
            brand = "Amul",
            quotes = listOf(
                QuickCommerceQuote("BigBasket", "11 min", 315.0, "500 ml", "63.0/100 ml"),
                QuickCommerceQuote("Flipkart Minutes", "10 min", 319.0, "500 ml", "63.8/100 ml"),
                QuickCommerceQuote("Zepto", "12 min", 325.0, "500 ml", "65.0/100 ml"),
                QuickCommerceQuote("Swiggy Instamart", "9 min", 329.0, "500 ml", "65.8/100 ml")
            )
        ),
        GroceryCompareItem(
            name = "Natural Care Tea (500 g)",
            brand = "Red Label",
            quotes = listOf(
                QuickCommerceQuote("Blinkit", "9 min", 268.0, "500 g", "53.6/100 g"),
                QuickCommerceQuote("Amazon Now", "14 min", 272.0, "500 g", "54.4/100 g"),
                QuickCommerceQuote("Zepto", "11 min", 275.0, "500 g", "55.0/100 g"),
                QuickCommerceQuote("BigBasket", "13 min", 280.0, "500 g", "56.0/100 g")
            )
        ),
        GroceryCompareItem(
            name = "Instant Coffee Jar (200 g)",
            brand = "Bru",
            quotes = listOf(
                QuickCommerceQuote("Zepto", "10 min", 335.0, "200 g", "167.5/100 g"),
                QuickCommerceQuote("Blinkit", "8 min", 342.0, "200 g", "171.0/100 g"),
                QuickCommerceQuote("BigBasket", "12 min", 349.0, "200 g", "174.5/100 g"),
                QuickCommerceQuote("Swiggy Instamart", "9 min", 355.0, "200 g", "177.5/100 g")
            )
        ),
        GroceryCompareItem(
            name = "Easy Wash Detergent (1 kg)",
            brand = "Surf Excel",
            quotes = listOf(
                QuickCommerceQuote("Flipkart Minutes", "10 min", 118.0, "1 kg", "11.8/100 g"),
                QuickCommerceQuote("Amazon Now", "15 min", 122.0, "1 kg", "12.2/100 g"),
                QuickCommerceQuote("Blinkit", "9 min", 125.0, "1 kg", "12.5/100 g"),
                QuickCommerceQuote("Zepto", "11 min", 128.0, "1 kg", "12.8/100 g")
            )
        )
    )

    val trendingSearches = listOf(
        "OnePlus 13R", "iPhone 17 Pro", "Samsung Galaxy S25", "Sony WH-1000XM5", "Dell 15 Laptop", "Mivi One 5G"
    )

    val curatedDeals = listOf(
        CuratedDealItem("d1", "Realme P4 Lite 5G (64GB)", "Mobiles & Tablets", "Flipkart", 8999.0, 12999.0, 94, 4.3, "PRICELYX STEAL", "26 mins", true, false),
        CuratedDealItem("d2", "ASICS Men Running Shoes", "Fashion", "Amazon India", 3778.0, 5869.0, 100, 4.3, "PRICELYX STEAL", "44 sec", true, false),
        CuratedDealItem("d3", "Philips Wireless Over-Ear ANC", "Electronics", "Flipkart", 1199.0, 1331.0, 96, 4.2, "HOT DEAL", "2 hrs", true, false),
        CuratedDealItem("d4", "French Accent Analog Watch", "Fashion", "AJIO", 272.0, 569.0, 100, 4.1, "PRICELYX STEAL", "6 mins", true, false),
        CuratedDealItem("d5", "Dot & Key SuperGlow Gel Wash", "Beauty & Toys", "Myntra", 181.0, 211.0, 94, 4.6, "VERIFIED DEAL", "12 mins", true, false),
        CuratedDealItem("d6", "Detangling Hair Brush Pro", "Beauty & Toys", "Flipkart", 88.0, 899.0, 99, 4.0, "FLASH DROP", "16 mins", true, true)
    )

    val saleEvents = listOf(
        SaleEvent("Mega Electronics Fest", "Amazon / Flipkart", daysUntilStart = 4, durationDays = 5, expectedDiscountPct = 18),
        SaleEvent("End of Season Fashion", "Myntra / Ajio", daysUntilStart = 11, durationDays = 7, expectedDiscountPct = 35)
    )

    val cardCaps = listOf(
        CardCap("HDFC Millennia", monthlyLimit = 3000.0, usedThisMonth = 1500.0, statementDay = 18),
        CardCap("SBI Cashback", monthlyLimit = 5000.0, usedThisMonth = 4200.0, statementDay = 5)
    )

    val initialPurchases = listOf(
        PurchaseRecord("pur1", "p1", "OnePlus 13R 5G (12GB / 256GB)", 40499.0, returnDaysLeft = 6, warrantyMonths = 12, serialOrNote = "SN-OP13R-9921")
    )

    val initialMediaItems = listOf(
        MediaReceiptItem("m1", "OnePlus_Invoice_Dec2026.jpg", durationSec = 0, isRedacted = true, cropRatio = "4:3"),
        MediaReceiptItem("m2", "Product_Unboxing_Preview.mp4", durationSec = 42, isRedacted = false, cropRatio = "16:9")
    )

    val initialSpend = listOf(
        SpendRecord(AppProfile.PERSONAL, "Amazon", 48200.0, 7950.0, 24),
        SpendRecord(AppProfile.PERSONAL, "Flipkart", 31500.0, 5100.0, 14),
        SpendRecord(AppProfile.BUSINESS, "Amazon Business", 62000.0, 11200.0, 9)
    )

    val products = listOf(
        ProductItem(
            id = "p1",
            title = "OnePlus 13R 5G (12GB / 256GB)",
            category = "Smartphones",
            barcode = "8901234567890",
            mrp = 44999.0,
            history = listOf(
                PricePoint(0, 42999.0, 42999.0),
                PricePoint(30, 41999.0, 42999.0),
                PricePoint(60, 41999.0, 43999.0),
                PricePoint(82, 43999.0, 44999.0),
                PricePoint(90, 38999.0, 44999.0)
            ),
            offers = listOf(
                StoreOffer("Amazon", "Appario Retail", 39999.0, 0.0, 500.0, 1000.0, 4.7, ItemCondition.NEW, 7, true, true, true),
                StoreOffer("Flipkart", "SuperComNet", 40499.0, 49.0, 0.0, 1000.0, 4.5, ItemCondition.NEW, 7, true, true, false),
                StoreOffer("Local Dealer", "Vizag Mobile Hub", 39200.0, 0.0, 0.0, 0.0, 4.6, ItemCondition.NEW, 3, true, true, false)
            ),
            specs = GadgetSpecs(8.6, 12, 256, 6000, 120, 8.4),
            attributes = setOf("5g", "amoled", "120hz", "snapdragon"),
            targetAlertPrice = 37500.0
        ),
        ProductItem(
            id = "p2",
            title = "Sony WH-1000XM5 ANC Headphones",
            category = "Audio",
            barcode = "4548736132580",
            mrp = 34990.0,
            history = listOf(
                PricePoint(0, 29990.0, 34990.0),
                PricePoint(45, 26990.0, 34990.0),
                PricePoint(90, 25990.0, 34990.0)
            ),
            offers = listOf(
                StoreOffer("Amazon", "Electronics Bazaar", 26990.0, 0.0, 0.0, 1000.0, 4.6, ItemCondition.NEW, 7, true, true, true),
                StoreOffer("TataCLiQ", "Sony Center", 27990.0, 0.0, 1500.0, 0.0, 4.7, ItemCondition.NEW, 7, true, true, false)
            ),
            attributes = setOf("anc", "wireless", "headphones"),
            targetAlertPrice = 24990.0
        )
    )

    data class CategoryFinderItem(
        val id: String,
        val vertical: String, // "Mobiles", "Laptops", "Cars"
        val brand: String,
        val name: String,
        val price: Double,
        val specsSummary: String,
        val badge: String, // "NEW", "RUMORED", "TOP RATED"
        val features: Set<String>
    )

    val finderBrands = mapOf(
        "Mobiles" to listOf("All", "Vivo", "Samsung", "Motorola", "OPPO", "Realme", "Xiaomi"),
        "Laptops" to listOf("All", "Lenovo", "HP", "Asus", "Dell", "Acer", "MSI"),
        "Cars" to listOf("All", "Maruti", "Tata", "Mahindra", "Hyundai", "Toyota", "Kia")
    )

    val finderFeatures = mapOf(
        "Mobiles" to listOf("All", "5G", "Android", "256GB", "Foldable"),
        "Laptops" to listOf("All", "Gaming", "OLED", "16GB RAM", "Ultrabook"),
        "Cars" to listOf("All", "SUV", "EV", "Sedan", "Hatchback")
    )

    val finderItems = listOf(
        CategoryFinderItem("cf1", "Mobiles", "Vivo", "Vivo V90 5G", 29999.0, "6.78-in AMOLED • 50MP OIS • 5500mAh", "RUMORED", setOf("5G", "Android", "256GB")),
        CategoryFinderItem("cf2", "Mobiles", "Samsung", "Samsung Galaxy A56 5G", 34999.0, "120Hz sAMOLED • IP67 • 256GB", "NEW", setOf("5G", "Android", "256GB")),
        CategoryFinderItem("cf3", "Mobiles", "Motorola", "Motorola Razr 50", 49999.0, "pOLED Foldable • 50MP • 5G", "TOP RATED", setOf("5G", "Android", "Foldable", "256GB")),
        CategoryFinderItem("cf4", "Mobiles", "Realme", "Realme Narzo 80 5G", 14499.0, "120Hz • 5000mAh • 5G", "NEW", setOf("5G", "Android")),
        CategoryFinderItem("cf5", "Laptops", "Lenovo", "Lenovo IdeaPad Slim 5", 54990.0, "Core Ultra 5 • 16GB • 512GB SSD", "TOP RATED", setOf("16GB RAM", "Ultrabook")),
        CategoryFinderItem("cf6", "Laptops", "Asus", "Asus Vivobook 16 OLED", 58990.0, "OLED Display • 16GB • Ryzen 7", "NEW", setOf("OLED", "16GB RAM", "Ultrabook")),
        CategoryFinderItem("cf7", "Laptops", "HP", "HP Victus Gaming", 62990.0, "RTX 3050 • 144Hz • 16GB RAM", "TOP RATED", setOf("Gaming", "16GB RAM")),
        CategoryFinderItem("cf8", "Cars", "Tata", "Tata Harrier EV", 2150000.0, "500km Range • ADAS L2 • Panoramic", "NEW", setOf("SUV", "EV")),
        CategoryFinderItem("cf9", "Cars", "Maruti", "Maruti Swift 2026", 649000.0, "25 km/l • 6 Airbags • 9-in Display", "TOP RATED", setOf("Hatchback")),
        CategoryFinderItem("cf10", "Cars", "Hyundai", "Hyundai Creta", 1100000.0, "SUV • Sunroof • Connected Tech", "TOP RATED", setOf("SUV"))
    )

    data class TechNewsItem(
        val id: String,
        val kind: String, // "News" or "Reviews"
        val title: String,
        val summary: String,
        val timeAgo: String
    )

    val techNewsItems = listOf(
        TechNewsItem("n1", "News", "OS 17 December Rollout Schedule: Supported Devices", "Flagship and upper-midrange phones receive security & battery optimizations this week.", "2h ago"),
        TechNewsItem("n2", "Reviews", "Compact Flagship Hands-On: Camera & Thermal Test", "Sustained 4K60 recording stays under 41°C with improved telephoto stabilization.", "5h ago"),
        TechNewsItem("n3", "News", "EV SUV Battery Warranty Standards Updated", "8-year / 160,000 km coverage becomes standard across major domestic launches.", "1d ago"),
        TechNewsItem("n4", "Reviews", "OLED Ultrabook 14 Review: 13-Hour Real Battery", "Silent fan profile under office workloads with anti-glare 120Hz panel.", "2d ago")
    )

    data class BankCouponOffer(
        val id: String,
        val storeName: String,
        val title: String,
        val subtitle: String,
        val bankTag: String,
        val code: String?, // null = "No code needed"
        val cashbackBadge: String
    )

    val bankCoupons = listOf(
        BankCouponOffer("bc1", "Amazon India", "Up to 1,316 EMI interest savings", "Instant bank discount on No-Cost EMI orders", "ICICI Bank", null, "5.1% back"),
        BankCouponOffer("bc2", "Amazon India", "Up to 2,772 cashback as Pay Balance", "Valid on electronics & appliances above 15,000", "ICICI Bank", null, "Up to 8.5% back"),
        BankCouponOffer("bc3", "Flipkart", "Flat 10% Instant Discount + 5% Cashback", "Eligible on Axis & HDFC Credit Cards", "HDFC / Axis", "PRICELYX10", "Up to 10% back"),
        BankCouponOffer("bc4", "Dell", "5.1% Card-Cap Cashback + Extra 5% Off", "Apply code on laptops & monitors", "All Cards", "WOW5", "5.1% back"),
        BankCouponOffer("bc5", "Myntra", "Up to 8.5% Rewards + Extra 300 Off", "Fashion & footwear minimum spend 1,999", "SBI Card", "STYLE300", "Up to 8.5% back"),
        BankCouponOffer("bc6", "Cleartrip", "Up to 150 Flat Off on Domestic Flights", "Zero convenience fee on Tuesday bookings", "HDFC Bank", "CTFLY150", "Flat 150 back")
    )

    val monthlyDrops = listOf(
        "Jul" to 2,
        "Aug" to 4,
        "Sept" to 3,
        "Oct" to 7,
        "Nov" to 9,
        "Dec" to 6
    )

    data class CategoryStoreProduct(
        val id: String,
        val category: String,
        val brand: String,
        val name: String,
        val price: Double,
        val mrp: Double,
        val rating: Double,
        val bankOffer: String
    )

    val categoryStoreCatalog = listOf(
        CategoryStoreProduct("cs1", "Mobiles & Tablets", "Apple", "iPhone 17 Pro (256GB)", 119900.0, 129900.0, 4.8, "ICICI/HDFC -5,000"),
        CategoryStoreProduct("cs2", "Mobiles & Tablets", "Samsung", "Samsung Galaxy S25 5G", 74999.0, 84999.0, 4.7, "HDFC -4,000"),
        CategoryStoreProduct("cs3", "Mobiles & Tablets", "OnePlus", "OnePlus 13R 5G (12GB)", 38499.0, 44999.0, 4.6, "ICICI -2,500"),
        CategoryStoreProduct("cs4", "Mobiles & Tablets", "Realme", "Realme P4 Lite 5G", 8999.0, 12999.0, 4.3, "Axis -500"),
        CategoryStoreProduct("cs5", "TVs & Appliances", "LG", "LG 55-in 4K OLED Smart TV", 89990.0, 129990.0, 4.7, "SBI -5,000"),
        CategoryStoreProduct("cs6", "TVs & Appliances", "Samsung", "Samsung 43-in Crystal 4K TV", 28990.0, 45900.0, 4.5, "HDFC -2,000"),
        CategoryStoreProduct("cs7", "TVs & Appliances", "LG", "LG 7kg Front Load Washer", 27490.0, 38990.0, 4.6, "ICICI -1,500"),
        CategoryStoreProduct("cs8", "Electronics", "Dell", "Dell 15 Core i5 Laptop", 54990.0, 68990.0, 4.5, "HDFC -3,500"),
        CategoryStoreProduct("cs9", "Electronics", "Sony", "Sony WH-1000XM5 ANC", 25990.0, 34990.0, 4.7, "SBI -1,500"),
        CategoryStoreProduct("cs10", "Electronics", "Apple", "Apple AirPods 5 ANC", 14900.0, 17900.0, 4.6, "ICICI -1,000"),
        CategoryStoreProduct("cs11", "Fashion", "ASICS", "ASICS Men Running Shoes", 3778.0, 5869.0, 4.3, "Myntra/HDFC -350"),
        CategoryStoreProduct("cs12", "Fashion", "Tommy Hilfiger", "Tommy Hilfiger Laptop Backpack", 1299.0, 2999.0, 4.4, "SBI -120"),
        CategoryStoreProduct("cs13", "Fashion", "U.S. Polo Assn.", "U.S. Polo Slim Fit Shirt", 1199.0, 2499.0, 4.3, "Axis -100"),
        CategoryStoreProduct("cs14", "Home & Kitchen", "Atomberg", "Atomberg Zenova Mixer Grinder", 5999.0, 10499.0, 4.5, "HDFC -500"),
        CategoryStoreProduct("cs15", "Home & Kitchen", "Philips", "Philips Digital Air Fryer 4.1L", 6499.0, 11995.0, 4.6, "ICICI -600"),
        CategoryStoreProduct("cs16", "Beauty & Toys", "Minimalist", "Minimalist SPF 50 Sunscreen", 379.0, 399.0, 4.5, "UPI -20"),
        CategoryStoreProduct("cs17", "Beauty & Toys", "LEGO", "LEGO Speed Champions Race Car", 1899.0, 2499.0, 4.8, "HDFC -150")
    )
}
