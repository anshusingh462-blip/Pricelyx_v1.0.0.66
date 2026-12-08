package com.pricelyx.app.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.pricelyx.app.model.SaleEvent
import com.pricelyx.app.model.StoreOffer
import java.util.Locale
import kotlin.math.roundToInt

data class ExactDeliveryLocation(
    val area: String,
    val city: String,
    val postalCode: String,
    val countryCode: String,
    val source: String
)

data class GeoRegionConfig(
    val countryCode: String,
    val countryName: String,
    val currencySymbol: String,
    val stores: List<String>,
    val regionalSales: List<SaleEvent>
)

object GlobalStoreDirectory {

    val regions: List<GeoRegionConfig> = listOf(
        GeoRegionConfig(
            countryCode = "IN",
            countryName = "India",
            currencySymbol = "₹",
            stores = listOf(
                "Amazon India", "Flipkart", "Myntra", "AJIO", "Meesho", "Nykaa",
                "Nykaa Fashion", "Croma", "Reliance Digital", "TataCLiQ", "TataCLiQ Luxury",
                "Vijay Sales", "Snapdeal", "JioMart", "BigBasket", "Blinkit",
                "Zepto", "Swiggy Instamart", "Flipkart Minutes", "Tata 1mg",
                "PharmEasy", "Netmeds", "Lenskart", "Pepperfry", "Decathlon India", "FirstCry"
            ),
            regionalSales = listOf(
                SaleEvent("Great Indian / Big Billion Days", "Amazon IN / Flipkart", 4, 7, 30),
                SaleEvent("End of Reason Fashion Sale", "Myntra / AJIO", 11, 5, 40)
            )
        ),
        GeoRegionConfig(
            countryCode = "US",
            countryName = "United States",
            currencySymbol = "$",
            stores = listOf(
                "Amazon US", "Walmart", "Target", "Best Buy", "eBay", "Newegg",
                "Costco", "Sam's Club", "The Home Depot", "Lowe's", "B&H Photo",
                "Micro Center", "Macy's", "Nordstrom", "Kohl's", "Sephora",
                "Ulta Beauty", "Chewy", "Wayfair", "Apple Store", "GameStop"
            ),
            regionalSales = listOf(
                SaleEvent("Prime Big Deal / Black Friday", "Amazon US / Best Buy", 6, 4, 28),
                SaleEvent("Target Circle Week", "Target / Walmart", 14, 7, 22)
            )
        ),
        GeoRegionConfig(
            countryCode = "GB",
            countryName = "United Kingdom",
            currencySymbol = "£",
            stores = listOf(
                "Amazon UK", "Argos", "Currys", "John Lewis", "ASOS", "Boots",
                "Very", "AO.com", "Tesco", "Sainsbury's", "Marks & Spencer",
                "Next", "Sports Direct", "Selfridges", "Overclockers UK", "Screwfix"
            ),
            regionalSales = listOf(
                SaleEvent("UK Tech & Home Clearance", "Amazon UK / Currys", 5, 5, 25),
                SaleEvent("Seasonal High-Street Drop", "Argos / John Lewis", 15, 6, 20)
            )
        ),
        GeoRegionConfig(
            countryCode = "EU",
            countryName = "Europe (DE/FR/IT/ES/NL/PL)",
            currencySymbol = "€",
            stores = listOf(
                "Amazon DE", "Amazon FR", "Amazon IT", "Amazon ES", "MediaMarkt",
                "Saturn", "Otto", "Zalando", "Cdiscount", "Fnac", "Darty",
                "Bol.com", "Coolblue", "El Corte Inglés", "Carrefour", "Allegro",
                "Decathlon EU", "IKEA", "Douglas", "Sephora EU"
            ),
            regionalSales = listOf(
                SaleEvent("EU Cyber & Tech Weeks", "Amazon EU / MediaMarkt", 7, 5, 24),
                SaleEvent("Zalando Seasonal Drop", "Zalando / Otto", 16, 7, 30)
            )
        ),
        GeoRegionConfig(
            countryCode = "JP",
            countryName = "Japan",
            currencySymbol = "¥",
            stores = listOf(
                "Amazon Japan", "Rakuten", "Yahoo! Shopping", "Yodobashi Camera",
                "Bic Camera", "Mercari", "ZOZOTOWN", "Kakaku", "Qoo10 JP",
                "Joshin", "Yamada Denki", "Uniqlo JP"
            ),
            regionalSales = listOf(
                SaleEvent("Rakuten Super Sale", "Rakuten / Amazon JP", 5, 6, 25),
                SaleEvent("Point-Back Tech Week", "Yodobashi / Bic Camera", 12, 4, 15)
            )
        ),
        GeoRegionConfig(
            countryCode = "KR",
            countryName = "South Korea",
            currencySymbol = "₩",
            stores = listOf(
                "Coupang", "Naver Shopping", "Gmarket", "11st", "SSG",
                "Auction", "Lotte ON", "Musinsa", "Olive Young", "Lotte Hi-Mart"
            ),
            regionalSales = listOf(
                SaleEvent("Korea Sale FESTA", "Coupang / Gmarket", 6, 5, 28)
            )
        ),
        GeoRegionConfig(
            countryCode = "AE",
            countryName = "UAE & Middle East",
            currencySymbol = "AED",
            stores = listOf(
                "Amazon AE", "Amazon SA", "Noon", "Carrefour UAE", "Sharaf DG",
                "Jumbo Electronics", "Namshi", "Ounass", "Lulu Hypermarket",
                "Jarir Bookstore", "eXtra Stores", "Sivvi"
            ),
            regionalSales = listOf(
                SaleEvent("White Friday / Yellow Friday", "Amazon AE / Noon", 4, 5, 35),
                SaleEvent("Dubai Electronics Fest", "Sharaf DG / Carrefour", 18, 4, 20)
            )
        ),
        GeoRegionConfig(
            countryCode = "SG",
            countryName = "Singapore & SEA",
            currencySymbol = "S$",
            stores = listOf(
                "Amazon SG", "Shopee", "Lazada", "Tokopedia", "Blibli",
                "Zalora", "Qoo10", "Challenger", "Courts", "Harvey Norman SG",
                "FairPrice", "GrabMart", "Decathlon SG", "Apple SG"
            ),
            regionalSales = listOf(
                SaleEvent("11.11 / Mega Payday Sale", "Shopee / Lazada", 3, 3, 32),
                SaleEvent("Tech Show Online", "Amazon SG / Challenger", 14, 4, 18)
            )
        ),
        GeoRegionConfig(
            countryCode = "AU",
            countryName = "Australia & NZ",
            currencySymbol = "A$",
            stores = listOf(
                "Amazon AU", "JB Hi-Fi", "Harvey Norman", "The Good Guys",
                "Officeworks", "Kogan", "Catch", "Myer", "David Jones",
                "Woolworths", "Coles", "Bunnings", "THE ICONIC", "Mighty Ape"
            ),
            regionalSales = listOf(
                SaleEvent("EOFY / Click Frenzy", "Amazon AU / JB Hi-Fi", 8, 4, 25)
            )
        ),
        GeoRegionConfig(
            countryCode = "CA",
            countryName = "Canada",
            currencySymbol = "C$",
            stores = listOf(
                "Amazon CA", "Best Buy Canada", "Walmart CA", "Canadian Tire",
                "Costco CA", "Staples CA", "Memory Express", "Canada Computers",
                "Hudson's Bay", "Shoppers Drug Mart", "Indigo", "Lululemon"
            ),
            regionalSales = listOf(
                SaleEvent("Canada Tech & Boxing Deals", "Amazon CA / Best Buy CA", 9, 5, 25)
            )
        ),
        GeoRegionConfig(
            countryCode = "BR",
            countryName = "Brazil & LATAM",
            currencySymbol = "R$",
            stores = listOf(
                "Amazon BR", "Amazon MX", "Mercado Libre", "Magazine Luiza",
                "Americanas", "Casas Bahia", "KaBuM!", "Netshoes",
                "Liverpool MX", "Coppel", "Elektra", "Walmart MX"
            ),
            regionalSales = listOf(
                SaleEvent("Buen Fin / Mega Ofertas", "Mercado Libre / Amazon", 7, 4, 30)
            )
        )
    )

    private val euCountries = setOf("DE", "FR", "IT", "ES", "NL", "BE", "AT", "PL", "SE", "PT", "IE", "FI")
    private val seaCountries = setOf("SG", "MY", "ID", "PH", "TH", "VN")
    private val meCountries = setOf("AE", "SA", "QA", "KW", "BH", "OM")
    private val latamCountries = setOf("BR", "MX", "AR", "CL", "CO")

    fun detectDeviceRegion(context: Context): GeoRegionConfig {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val netIso = tm?.networkCountryIso?.uppercase(Locale.US)?.takeIf { it.length == 2 }
        val localeIso = Locale.getDefault().country.uppercase(Locale.US)
        val iso = netIso ?: localeIso
        val mapped = when {
            iso in euCountries -> "EU"
            iso in seaCountries -> "SG"
            iso in meCountries -> "AE"
            iso in latamCountries -> "BR"
            iso == "UK" -> "GB"
            iso == "NZ" -> "AU"
            else -> iso
        }
        return regions.firstOrNull { it.countryCode == mapped } ?: regions.first()
    }

    fun isAccessoryQuery(query: String): Boolean {
        val low = query.lowercase(Locale.US)
        return listOf("case", "cover", "glass", "protector", "charger", "cable", "strap", "skin", "holder").any { it in low }
    }

    fun isMobileQuery(query: String): Boolean {
        val low = query.lowercase(Locale.US)
        return !isAccessoryQuery(query) && listOf(
            "iphone", "galaxy", "samsung", "pixel", "oneplus", "realme", "vivo", "oppo",
            "xiaomi", "redmi", "poco", "motorola", "iqoo", "nothing phone", "5g", "smartphone", "mobile"
        ).any { it in low }
    }

    fun isElectronicsQuery(query: String): Boolean {
        val low = query.lowercase(Locale.US)
        return isMobileQuery(query) || (!isAccessoryQuery(query) && listOf(
            "laptop", "macbook", "ipad", "tablet", "dell", "hp ", "asus", "lenovo", "acer",
            "tv", "television", "sony", "headphone", "airpods", "earbuds", "watch", "monitor", "camera", "electronics"
        ).any { it in low })
    }

    fun estimateRouteDistanceKm(context: Context, fromText: String, toText: String): Double {
        val f = fromText.trim()
        val t = toText.trim()
        if (f.isBlank() || t.isBlank()) return 8.5
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val fromRes = geocoder.getFromLocationName(f, 1)
            @Suppress("DEPRECATION")
            val toRes = geocoder.getFromLocationName(t, 1)
            if (!fromRes.isNullOrEmpty() && !toRes.isNullOrEmpty()) {
                val results = FloatArray(1)
                Location.distanceBetween(
                    fromRes[0].latitude, fromRes[0].longitude,
                    toRes[0].latitude, toRes[0].longitude,
                    results
                )
                val roadKm = (results[0] / 1000.0) * 1.25
                if (roadKm in 0.5..3500.0) return (roadKm * 10.0).roundToInt() / 10.0
            }
        } catch (_: Exception) { }
        val h = kotlin.math.abs((f.lowercase() + "->" + t.lowercase()).hashCode())
        return 4.0 + (h % 24) + ((h % 9) * 0.1)
    }

    fun buildVerticalProviderUrl(
        verticalTitle: String,
        provider: String,
        fromText: String,
        toText: String,
        dateText: String = "",
        guests: Int = 1,
        travelClass: String = "",
        returnDateText: String = "",
        rooms: Int = 1
    ): String {
        val f = android.net.Uri.encode(fromText.trim())
        val t = android.net.Uri.encode(toText.trim())
        val pLow = provider.lowercase(Locale.US)
        return when {
            "uber" in pLow -> "https://m.uber.com/looking?pickup=$f&drop=$t"
            "ola" in pLow -> "https://book.olacabs.com/"
            "rapido" in pLow -> "https://www.rapido.bike/"
            "namma" in pLow -> "https://nammayatri.in/"
            "skyscanner" in pLow -> "https://www.skyscanner.co.in/transport/flights/$f/$t/?adults=$guests&cabinclass=${android.net.Uri.encode(travelClass.lowercase())}"
            "ixigo" in pLow && verticalTitle == "Train Compare" -> "https://www.ixigo.com/trains"
            "ixigo" in pLow && verticalTitle == "Bus Compare" -> "https://www.ixigo.com/buses"
            "ixigo" in pLow -> "https://www.ixigo.com/flights"
            "makemytrip" in pLow && verticalTitle == "Flight Compare" -> "https://www.makemytrip.com/flights/"
            "makemytrip" in pLow && verticalTitle == "Bus Compare" -> "https://www.makemytrip.com/bus-tickets/"
            "makemytrip" in pLow && verticalTitle == "Train Compare" -> "https://www.makemytrip.com/railways/"
            "cleartrip" in pLow -> "https://www.cleartrip.com/flights"
            "redbus" in pLow -> "https://www.redbus.in/bus-tickets/$f-to-$t"
            "abhibus" in pLow -> "https://www.abhibus.com/"
            "confirmtkt" in pLow -> "https://www.confirmtkt.com/trains/$f-to-$t"
            "railyatri" in pLow -> "https://www.railyatri.in/train-ticket"
            "zoomcar" in pLow -> "https://www.zoomcar.com/"
            "savaari" in pLow -> "https://www.savaari.com/"
            "revv" in pLow -> "https://www.revv.co.in/"
            "booking" in pLow -> "https://www.booking.com/searchresults.html?ss=$t&checkin=${android.net.Uri.encode(dateText)}&checkout=${android.net.Uri.encode(returnDateText)}&group_adults=$guests&no_rooms=$rooms"
            "agoda" in pLow -> "https://www.agoda.com/search?textToSearch=$t&checkIn=${android.net.Uri.encode(dateText)}&checkOut=${android.net.Uri.encode(returnDateText)}&adults=$guests&rooms=$rooms"
            "goibibo" in pLow -> "https://www.goibibo.com/hotels/"
            "makemytrip" in pLow -> "https://www.makemytrip.com/hotels/"
            "swiggy" in pLow -> "https://www.swiggy.com/search?query=$t"
            "zomato" in pLow -> "https://www.zomato.com/search?q=$t"
            "eatclub" in pLow -> "https://eatclub.in/"
            "magicpin" in pLow -> "https://magicpin.in/"
            "gyftr" in pLow -> "https://www.gyftr.com/"
            "woohoo" in pLow -> "https://www.woohoo.in/"
            "amazon" in pLow -> "https://www.amazon.in/s?k=$t"
            else -> "https://www.google.com/search?q=$pLow+$t"
        }
    }

    fun estimateModelAnchor(query: String, region: GeoRegionConfig): Double {
        val qLower = query.trim().lowercase(Locale.US)
        if (qLower.isBlank()) return if (region.countryCode == "IN") 24999.0 else 299.0

        val tierWords = listOf("pro", "max", "ultra", "plus", "mini", "air")
        val catalogHit = SampleCatalog.categoryStoreCatalog
            .firstOrNull { it.name.equals(query.trim(), ignoreCase = true) }
            ?: SampleCatalog.categoryStoreCatalog
                .filter { item ->
                    val itemLow = item.name.lowercase(Locale.US)
                    qLower.split(" ").filter { t -> t.length >= 2 }.all { t -> itemLow.contains(t) } &&
                        tierWords.none { tw -> itemLow.contains(tw) && !qLower.contains(tw) }
                }
                .minByOrNull { it.name.length }
        if (catalogHit != null) {
            return if (region.countryCode == "IN") catalogHit.price else (catalogHit.price / 83.0).roundToInt().toDouble()
        }

        val numMatch = Regex("[0-9]{1,3}").findAll(qLower).mapNotNull { it.value.toIntOrNull() }.toList()
        val firstNum = numMatch.firstOrNull { it !in setOf(5, 4, 128, 256, 512) } ?: numMatch.firstOrNull()

        var inrPrice = when {
            "iphone" in qLower -> {
                val gen = firstNum ?: 16
                val genBase = when {
                    gen >= 18 -> 84900.0
                    gen == 17 -> 79900.0
                    gen == 16 -> 69900.0
                    gen == 15 -> 59900.0
                    gen == 14 -> 52900.0
                    gen == 13 -> 44900.0
                    gen == 12 -> 36900.0
                    gen == 11 -> 29900.0
                    else -> 14900.0 + (gen.coerceIn(1, 10) * 1400.0)
                }
                val tierMult = when {
                    "pro max" in qLower -> 1.65
                    "pro" in qLower -> 1.45
                    "plus" in qLower || "air" in qLower -> 1.12
                    "mini" in qLower || "se" in qLower || "16e" in qLower || "17e" in qLower -> 0.72
                    else -> 1.0
                }
                val storageAdd = when {
                    "1tb" in qLower -> 40000.0
                    "512" in qLower -> 20000.0
                    "256" in qLower -> 10000.0
                    else -> 0.0
                }
                genBase * tierMult + storageAdd
            }
            "galaxy" in qLower || "samsung" in qLower -> {
                val gen = firstNum ?: 25
                val base = when {
                    "fold" in qLower -> 154999.0
                    "flip" in qLower -> 99999.0
                    "s26" in qLower -> 79999.0
                    "s25" in qLower -> 74999.0
                    "s24" in qLower -> 62999.0
                    "s23" in qLower -> 48999.0
                    "a5" in qLower || "a3" in qLower -> 31999.0
                    "m" in qLower -> 14999.0
                    else -> 24999.0 + ((gen % 30) * 1500.0)
                }
                when {
                    "ultra" in qLower -> base * 1.62
                    "plus" in qLower || "+" in qLower -> base * 1.24
                    "fe" in qLower -> base * 0.72
                    else -> base
                }
            }
            "macbook" in qLower -> {
                val base = if ("pro" in qLower) 169900.0 else 99900.0
                when {
                    "m4" in qLower -> base + 15000.0
                    "m3" in qLower -> base
                    "m2" in qLower -> base - 15000.0
                    "m1" in qLower -> base - 30000.0
                    else -> base
                }
            }
            "oneplus" in qLower || "pixel" in qLower || "realme" in qLower || "vivo" in qLower || "oppo" in qLower || "redmi" in qLower || "poco" in qLower || "iqoo" in qLower || "motorola" in qLower -> {
                val gen = firstNum ?: 13
                var base = when {
                    "lite" in qLower || "c" in qLower.split(" ") -> 10999.0
                    "nord" in qLower || "ce" in qLower -> 24999.0
                    "pro" in qLower || "ultra" in qLower -> 54999.0
                    else -> 29999.0
                }
                base += (gen % 20) * 900.0
                base
            }
            "laptop" in qLower || "thinkpad" in qLower || "inspiron" in qLower || "vivobook" in qLower -> {
                when {
                    "i9" in qLower || "rtx" in qLower -> 109990.0
                    "i7" in qLower -> 74990.0
                    "i5" in qLower -> 54990.0
                    "i3" in qLower -> 36990.0
                    else -> 49990.0 + ((firstNum ?: 14) % 10) * 1200.0
                }
            }
            "watch" in qLower || "buds" in qLower || "airpods" in qLower -> {
                12900.0 + ((firstNum ?: 2) % 10) * 1500.0
            }
            else -> {
                val hashOffset = (kotlin.math.abs(qLower.hashCode()) % 25) * 450.0
                14999.0 + hashOffset + ((firstNum ?: 0) % 20) * 350.0
            }
        }
        return if (region.countryCode == "IN") inrPrice.roundToInt().toDouble()
        else (inrPrice / 83.0).roundToInt().toDouble().coerceAtLeast(19.0)
    }

    fun estimateImportLandedCost(
        foreignPrice: Double,
        fromCountry: String,
        toRegion: GeoRegionConfig
    ): Triple<Double, Double, Double> {
        val fxToUsd = when (fromCountry) {
            "UK" -> 1.27
            "JP" -> 0.0066
            "AE" -> 0.272
            "DE", "FR", "IT", "ES" -> 1.08
            else -> 1.0
        }
        val usdVal = foreignPrice * fxToUsd
        val toFxFromUsd = when (toRegion.countryCode) {
            "IN" -> 84.5
            "UK" -> 0.79
            "JP" -> 151.0
            "AE" -> 3.67
            "DE", "FR", "IT", "ES" -> 0.92
            else -> 1.0
        }
        val convertedBase = usdVal * toFxFromUsd
        val dutyRate = if (toRegion.countryCode == "IN") 0.28 else 0.12
        val shippingLocal = if (toRegion.countryCode == "IN") 1850.0 else 22.0
        val dutyAmt = convertedBase * dutyRate
        val totalLanded = convertedBase + dutyAmt + shippingLocal
        return Triple(convertedBase, dutyAmt + shippingLocal, totalLanded)
    }

    fun filterStoresForCategory(allStores: List<String>, query: String, category: String): List<String> {
        if (category == "All") return filterStoresForQuery(allStores, query)
        val filtered = when (category) {
            "Mobiles", "Laptops", "Electronics", "TV & Appliances" -> {
                val excluded = setOf(
                    "nykaa", "nykaa fashion", "myntra", "ajio", "meesho", "netmeds", "pharmeasy",
                    "1mg", "tata 1mg", "pepperfry", "urban ladder", "lenskart", "firstcry",
                    "purplle", "tira", "zepto", "blinkit", "bigbasket", "swiggy instamart",
                    "tatacliq luxury", "snapdeal", "decathlon india", "decathlon eu", "decathlon sg",
                    "ikea", "douglas", "sephora eu", "fairprice", "grabmart"
                )
                allStores.filter { it.lowercase(Locale.US) !in excluded }
            }
            "Fashion" -> {
                val fashion = setOf("myntra", "ajio", "nykaa fashion", "decathlon", "meesho", "tatacliq", "amazon", "flipkart", "asos", "zalando")
                allStores.filter { st -> fashion.any { it in st.lowercase(Locale.US) } }
            }
            "Grocery" -> {
                val grocery = setOf("flipkart minutes", "amazon now", "blinkit", "zepto", "bigbasket", "swiggy instamart", "jiomart", "instacart", "walmart", "target", "amazon fresh", "fairprice", "grabmart")
                allStores.filter { st -> grocery.any { it in st.lowercase(Locale.US) } }
            }
            "Home & Kitchen" -> {
                val home = setOf("amazon", "flipkart", "pepperfry", "urban ladder", "ikea", "tatacliq", "jiomart", "croma", "walmart", "target")
                allStores.filter { st -> home.any { it in st.lowercase(Locale.US) } }
            }
            "Beauty & Toys" -> {
                val beauty = setOf("nykaa", "tira", "purplle", "firstcry", "amazon", "flipkart", "myntra", "sephora", "douglas")
                allStores.filter { st -> beauty.any { it in st.lowercase(Locale.US) } }
            }
            else -> filterStoresForQuery(allStores, query)
        }
        return if (filtered.isNotEmpty()) filtered else filterStoresForQuery(allStores, query)
    }

    fun filterStoresForQuery(allStores: List<String>, query: String): List<String> {
        val low = query.lowercase(Locale.US)
        val filtered = when {
            isElectronicsQuery(query) -> {
                val excluded = setOf(
                    "nykaa", "nykaa fashion", "myntra", "ajio", "meesho", "netmeds", "pharmeasy",
                    "1mg", "tata 1mg", "pepperfry", "urban ladder", "lenskart", "firstcry",
                    "purplle", "tira", "zepto", "blinkit", "bigbasket", "swiggy instamart",
                    "tatacliq luxury", "snapdeal", "decathlon india", "decathlon eu", "decathlon sg",
                    "ikea", "douglas", "sephora eu", "fairprice", "grabmart"
                )
                allStores.filter { it.lowercase(Locale.US) !in excluded }
            }
            listOf("milk", "curd", "paneer", "egg", "bread", "atta", "rice", "ghee", "tea", "coffee", "detergent", "grocery").any { it in low } -> {
                val grocery = setOf("flipkart minutes", "amazon now", "blinkit", "zepto", "bigbasket", "swiggy instamart", "jiomart", "instacart", "walmart", "target", "amazon fresh")
                allStores.filter { st -> grocery.any { it in st.lowercase(Locale.US) } }
            }
            listOf("shoe", "shirt", "dress", "jeans", "kurta", "fashion", "sneaker", "apparel").any { it in low } -> {
                val excluded = setOf("netmeds", "pharmeasy", "1mg", "tata 1mg", "pepperfry", "bigbasket", "blinkit", "zepto", "swiggy instamart")
                allStores.filter { it.lowercase(Locale.US) !in excluded }
            }
            else -> allStores
        }
        return if (filtered.isNotEmpty()) filtered else allStores
    }

    fun buildStoreSearchUrl(storeName: String, query: String): String {
        val cleanQ = query.trim()
        val exactQ = if (isElectronicsQuery(cleanQ)) "$cleanQ -case -cover -tempered -protector" else cleanQ
        val q = android.net.Uri.encode(cleanQ)
        val eq = android.net.Uri.encode(exactQ)
        val s = storeName.lowercase(Locale.US)
        val isMobile = isMobileQuery(cleanQ)
        val isElec = isElectronicsQuery(cleanQ)
        return when {
            s == "amazon india" -> if (isElec) "https://www.amazon.in/s?k=$eq&i=electronics" else "https://www.amazon.in/s?k=$q"
            s == "flipkart" || s == "flipkart minutes" -> when {
                isMobile -> "https://www.flipkart.com/search?q=$q&sid=tyy%2C4io"
                isElec -> "https://www.flipkart.com/search?q=$q&sid=6bo"
                else -> "https://www.flipkart.com/search?q=$q"
            }
            s == "myntra" -> "https://www.myntra.com/$q"
            s == "ajio" -> "https://www.ajio.com/search/?text=$q"
            s == "meesho" -> "https://www.meesho.com/search?q=$q"
            s == "nykaa" || s == "nykaa fashion" -> "https://www.nykaa.com/search/result/?q=$q"
            s == "croma" -> "https://www.croma.com/searchB?q=${q}%3Arelevance&text=${q}"
            s == "reliance digital" -> "https://www.reliancedigital.in/products?q=${q}&search_term=${q}"
            s.startsWith("tatacliq") -> if (isElec) "https://www.tatacliq.com/search/?searchCategory=electronics&text=$q" else "https://www.tatacliq.com/search/?searchCategory=all&text=$q"
            s == "vijay sales" -> if (isMobile && "iphone" in cleanQ.lowercase(Locale.US)) "https://www.vijaysales.com/c/iphones" else "https://www.vijaysales.com/catalogsearch/result/?q=$q"
            s == "snapdeal" -> "https://www.snapdeal.com/search?keyword=$q"
            s == "jiomart" -> "https://www.jiomart.com/search/$q"
            s == "decathlon india" -> "https://www.decathlon.in/search?query=$q"
            s == "decathlon eu" -> "https://www.decathlon.co.uk/search?Ntt=$q"
            s == "decathlon sg" -> "https://www.decathlon.sg/search?query=$q"
            s == "bigbasket" -> "https://www.bigbasket.com/ps/?q=$q"
            s == "blinkit" -> "https://blinkit.com/s/?q=$q"
            s == "zepto" -> "https://www.zeptonow.com/search?query=$q"
            s == "amazon us" -> if (isElec) "https://www.amazon.com/s?k=$eq&i=electronics" else "https://www.amazon.com/s?k=$q"
            s == "walmart" -> "https://www.walmart.com/search?q=$q"
            s == "best buy" -> "https://www.bestbuy.com/site/searchpage.jsp?st=$q"
            s == "target" -> "https://www.target.com/s?searchTerm=$q"
            s == "ebay" -> "https://www.ebay.com/sch/i.html?_nkw=$q"
            s == "amazon uk" -> if (isElec) "https://www.amazon.co.uk/s?k=$eq&i=electronics" else "https://www.amazon.co.uk/s?k=$q"
            s == "argos" -> "https://www.argos.co.uk/search/$q/"
            s == "currys" -> "https://www.currys.co.uk/search?q=$q"
            s == "amazon de" -> "https://www.amazon.de/s?k=$q"
            s == "amazon fr" -> "https://www.amazon.fr/s?k=$q"
            s == "amazon it" -> "https://www.amazon.it/s?k=$q"
            s == "amazon es" -> "https://www.amazon.es/s?k=$q"
            s == "amazon japan" -> "https://www.amazon.co.jp/s?k=$q"
            s == "amazon ae" -> "https://www.amazon.ae/s?k=$q"
            s == "noon" -> "https://www.noon.com/uae-en/search/?q=$q"
            s == "amazon sg" -> "https://www.amazon.sg/s?k=$q"
            s == "shopee" -> "https://shopee.sg/search?keyword=$q"
            s == "lazada" -> "https://www.lazada.sg/catalog/?q=$q"
            s == "amazon au" -> "https://www.amazon.com.au/s?k=$q"
            s == "amazon ca" -> "https://www.amazon.ca/s?k=$q"
            s == "amazon br" -> "https://www.amazon.com.br/s?k=$q"
            s == "amazon mx" -> "https://www.amazon.com.mx/s?k=$q"
            else -> "https://www.amazon.in/s?k=$q"
        }
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    fun detectExactLocation(context: Context, fallbackRegion: GeoRegionConfig): ExactDeliveryLocation {
        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            runCatching {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                val providers = listOfNotNull(
                    if (fineGranted) LocationManager.GPS_PROVIDER else null,
                    LocationManager.NETWORK_PROVIDER,
                    LocationManager.PASSIVE_PROVIDER
                )
                var bestLoc: Location? = null
                for (p in providers) {
                    val loc = runCatching { lm?.getLastKnownLocation(p) }.getOrNull()
                    if (loc != null && (bestLoc == null || loc.time > bestLoc.time)) {
                        bestLoc = loc
                    }
                }
                if (bestLoc != null) {
                    val geo = Geocoder(context, Locale.getDefault())
                    val addrs = geo.getFromLocation(bestLoc.latitude, bestLoc.longitude, 1)
                    val addr = addrs?.firstOrNull()
                    if (addr != null) {
                        val area = addr.subLocality ?: addr.thoroughfare ?: addr.featureName ?: "Current Area"
                        val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: fallbackRegion.countryName
                        val pin = addr.postalCode ?: ""
                        val cc = addr.countryCode ?: fallbackRegion.countryCode
                        return ExactDeliveryLocation(area, city, pin, cc, "GPS Exact")
                    }
                }
            }
        }
        return if (fallbackRegion.countryCode == "IN") {
            ExactDeliveryLocation("Local Area", "Visakhapatnam", "530044", "IN", "Region Default")
        } else {
            ExactDeliveryLocation("Local Area", fallbackRegion.countryName, "10001", fallbackRegion.countryCode, "Region Default")
        }
    }

    fun filterDeliverableStores(stores: List<String>, location: ExactDeliveryLocation, hiddenStores: Set<String> = emptySet()): List<String> {
        val visible = if (hiddenStores.isEmpty()) stores else stores.filter { st -> hiddenStores.none { h -> h.equals(st.trim(), ignoreCase = true) } }
        val pool = visible.ifEmpty { stores }
        val pin = location.postalCode.trim()
        val quickComm = setOf("flipkart minutes", "amazon now", "blinkit", "zepto", "bigbasket", "swiggy instamart", "instacart", "amazon fresh")
        val remotePinPrefixes = setOf("79", "744", "194", "995", "996", "997")
        val isRemote = remotePinPrefixes.any { pin.startsWith(it) }
        val filtered = stores.filter { st ->
            val low = st.lowercase(Locale.US)
            if (isRemote && low in quickComm) false
            else true
        }
        return if (filtered.isNotEmpty()) filtered else stores
    }

    fun isOfferDeliverable(offer: StoreOffer, location: ExactDeliveryLocation): Boolean {
        val pin = location.postalCode.trim()
        val remotePinPrefixes = setOf("79", "744", "194", "995", "996", "997")
        val isRemote = remotePinPrefixes.any { pin.startsWith(it) }
        if (offer.storeName.equals("Local Dealer", ignoreCase = true)) {
            return offer.sellerName.contains(location.city, ignoreCase = true) ||
                location.city.contains("Visakhapatnam", ignoreCase = true) ||
                location.city.contains("Vizag", ignoreCase = true)
        }
        if (isRemote && offer.storeName.lowercase(Locale.US) in setOf("flipkart minutes", "amazon now", "blinkit", "zepto", "bigbasket", "swiggy instamart")) {
            return false
        }
        return offer.inStock
    }
}
