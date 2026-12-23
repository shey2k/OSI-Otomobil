    package com.osi.otomobil

    import android.content.Intent
    import android.net.Uri
    import android.os.Bundle
    import androidx.activity.ComponentActivity
    import androidx.activity.compose.setContent
    import androidx.activity.compose.rememberLauncherForActivityResult
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.LazyRow
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.layout.ContentScale
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.style.TextOverflow
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import coil.compose.AsyncImage
    import com.osi.otomobil.data.CarDao
    import com.osi.otomobil.data.CarEntity
    import com.osi.otomobil.data.FavoriteDao
    import com.osi.otomobil.data.FavoriteEntity
    import com.osi.otomobil.data.OsiDatabase
    import com.osi.otomobil.ui.theme.OSITheme
    import kotlinx.coroutines.Dispatchers
    import kotlinx.coroutines.flow.first
    import kotlinx.coroutines.launch
    import kotlinx.coroutines.withContext
    import java.io.File
    import java.io.FileOutputStream
    import java.io.IOException
    import java.text.NumberFormat
    import java.util.Locale

    private val Navy = Color(0xFF14243A)
    private val Orange = Color(0xFFFF8A32)
    private val LightBackground = Color(0xFFF4F6F9)
    private val SoftGray = Color(0xFF8792A2)
    private val White = Color.White

    data class Car(
        val brand: String,
        val model: String,
        val year: Int,
        val km: Int,
        val price: Int,
        val fuel: String,
        val transmission: String,
        val description: String,
        val imageUrl: String? = null,
        val id: Int = 0,
        val imageResId: Int? = null,
        val city: String = "",
        val district: String = "",
        val phoneNumber: String = ""
    )

    private fun carImageModel(imageUrl: String?): Any? {
        if (imageUrl.isNullOrBlank()) return null

        return if (
            imageUrl.startsWith("https://") ||
            imageUrl.startsWith("http://")
        ) imageUrl else File(imageUrl)
    }

    private fun Car.toEntity(
        isMyListing: Boolean = false,
        ownerUserId: Int? = null
    ): CarEntity {
        return CarEntity(
            id = id,
            brand = brand,
            model = model,
            year = year,
            km = km,
            price = price.toLong(),
            fuel = fuel,
            transmission = transmission,
            description = description,
            imageUrl = imageUrl,
            city = city,
            district = district,
            phoneNumber = phoneNumber,
            isFavorite = false,
            isMyListing = isMyListing,
            ownerUserId = ownerUserId
        )
    }

    private fun CarEntity.toCar(): Car {
        return Car(
            brand = brand,
            model = model,
            year = year,
            km = km,
            price = price.toInt(),
            fuel = fuel,
            transmission = transmission,
            description = description,
            imageUrl = imageUrl,
            id = id,
            city = city,
            district = district,
            phoneNumber = phoneNumber
        )
    }

    private fun getSampleImage(brand: String, model: String): Int? {
        return when {
            brand == "BMW" && model == "320i" -> R.drawable.bmw_320i
            brand == "BMW" && model == "520i" -> R.drawable.bmw_520i
            brand == "BMW" && model == "118i" -> R.drawable.bmw_118i
            brand == "Mercedes-Benz" && model == "C200" -> R.drawable.mercedes_c200
            brand == "Mercedes-Benz" && model == "E180" -> R.drawable.mercedes_e180
            brand == "Mercedes-Benz" && model == "A180" -> R.drawable.mercedes_a180
            brand == "Audi" && model == "A3 Sedan" -> R.drawable.audi_a3
            brand == "Audi" && model == "A4" -> R.drawable.audi_a4
            brand == "Volkswagen" && model == "Passat" -> R.drawable.vw_passat
            brand == "Volkswagen" && model == "Golf" -> R.drawable.vw_golf
            brand == "Volkswagen" && model == "Polo" -> R.drawable.vw_polo
            brand == "Renault" && model == "Megane" -> R.drawable.renault_megane
            brand == "Renault" && model == "Clio" -> R.drawable.renault_clio
            brand == "Fiat" && model == "Egea" -> R.drawable.fiat_egea
            brand == "Fiat" && model == "Egea Cross" -> R.drawable.fiat_egea_cross
            brand == "Toyota" && model == "Corolla" -> R.drawable.toyota_corolla
            brand == "Toyota" && model == "C-HR" -> R.drawable.toyota_chr
            brand == "Honda" && model == "Civic" -> R.drawable.honda_civic
            brand == "Ford" && model == "Focus" -> R.drawable.ford_focus
            brand == "Opel" && model == "Astra" -> R.drawable.opel_astra
            brand == "Peugeot" && model == "3008" -> R.drawable.peugeot_3008
            brand == "Hyundai" && model == "i20" -> R.drawable.hyundai_i20
            brand == "Kia" && model == "Sportage" -> R.drawable.kia_sportage
            brand == "Skoda" && model == "Superb" -> R.drawable.skoda_superb
            brand == "Volvo" && model == "S60" -> R.drawable.volvo_s60
            else -> null
        }
    }

    private val sampleCars = listOf(
        Car("BMW", "320i", 2021, 65000, 2150000, "Benzin", "Otomatik",
            "Sportif tasarımı, sürüş konforu ve güçlü motor karakteriyle öne çıkan BMW 320i. Günlük kullanım ve uzun yol ihtiyaçlarına hitap eden premium sedan."),
        Car("BMW", "520i", 2020, 82000, 2850000, "Benzin", "Otomatik",
            "Geniş iç hacmi, prestijli tasarımı ve konfor odaklı sürüş karakteriyle BMW 5 Serisi. Hem şehir içinde hem uzun yolculuklarda konfor arayanlara yönelik."),
        Car("BMW", "118i", 2022, 35000, 1750000, "Benzin", "Otomatik",
            "Kompakt boyutları ve dinamik tasarımıyla şehir hayatına uyum sağlayan BMW 118i. Çevik sürüş karakteri ve modern görünümüyle dikkat çekiyor."),
        Car("Mercedes-Benz", "C200", 2021, 54000, 2750000, "Benzin", "Otomatik",
            "Zarif dış tasarımı, konforlu kabini ve premium sürüş deneyimiyle Mercedes-Benz C200. Şıklık ve konforu bir arada isteyenlere hitap ediyor."),
        Car("Mercedes-Benz", "E180", 2019, 96000, 2600000, "Benzin", "Otomatik",
            "Geniş yaşam alanı ve konfor odaklı tasarımıyla Mercedes-Benz E Serisi. Uzun yolculuklarda rahatlık ve prestij arayanlar için öne çıkan bir sedan."),
        Car("Mercedes-Benz", "A180", 2022, 28000, 1950000, "Benzin", "Otomatik",
            "Modern tasarımı, kompakt gövdesi ve şehir içi kullanıma uygun yapısıyla Mercedes-Benz A180. Premium sınıfa giriş yapmak isteyenlere hitap ediyor."),
        Car("Audi", "A3 Sedan", 2021, 47000, 2050000, "Benzin", "Otomatik",
            "Keskin tasarım çizgileri, modern iç mekânı ve dengeli sürüş karakteriyle Audi A3 Sedan. Şehir içi kullanım ve günlük konfor için ideal bir sedan."),
        Car("Audi", "A4", 2020, 73000, 2450000, "Dizel", "Otomatik",
            "Zamansız tasarımı ve konforlu sürüş karakteriyle Audi A4. Geniş kullanım alanı ve uzun yol odaklı yapısıyla dikkat çeken premium sedan."),
        Car("Volkswagen", "Passat", 2020, 88000, 1850000, "Dizel", "Otomatik",
            "Geniş kabini, kullanışlı bagaj alanı ve konforlu sürüşüyle Volkswagen Passat. Aile kullanımı ve uzun yolculuklar için tercih edilen modellerden."),
        Car("Volkswagen", "Golf", 2022, 32000, 1550000, "Benzin", "Otomatik",
            "Kompakt sınıfın sevilen modellerinden Volkswagen Golf. Dengeli sürüşü, kullanışlı iç mekânı ve modern tasarımıyla günlük yaşama uyum sağlıyor."),
        Car("Volkswagen", "Polo", 2021, 41000, 1150000, "Benzin", "Otomatik",
            "Şehir içi kullanımda pratiklik sunan Volkswagen Polo. Kompakt boyutları, ekonomik kullanım hedefi ve kullanışlı yapısıyla öne çıkıyor."),
        Car("Renault", "Megane", 2022, 45000, 1250000, "Dizel", "Otomatik",
            "Modern dış tasarımı ve geniş kullanım alanıyla Renault Megane. Günlük kullanımda konfor ve pratiklik arayan sürücüler için uygun bir seçenek."),
        Car("Renault", "Clio", 1999, 305000, 250000, "Benzin", "Manuel",
            "Kompakt gövdesi ve pratik kullanımıyla Renault Clio. Şehir içi ulaşım için ekonomik bir otomobil arayanlara yönelik."),
        Car("Fiat", "Egea", 2021, 68000, 890000, "Dizel", "Manuel",
            "Geniş iç hacmi ve kullanışlı yapısıyla Fiat Egea. Aile kullanımı ve günlük ulaşım ihtiyaçları için tercih edilen modellerden."),
        Car("Fiat", "Egea Cross", 2022, 39000, 1120000, "Benzin", "Otomatik",
            "Crossover tasarımı ve yüksek sürüş pozisyonuyla Fiat Egea Cross. Geniş kullanım alanı ve şehir hayatına uygun yapısıyla öne çıkıyor."),
        Car("Toyota", "Corolla", 2022, 36000, 1650000, "Hibrit", "Otomatik",
            "Hibrit motor teknolojisi, konforlu kabini ve dengeli sürüş karakteriyle Toyota Corolla. Verimlilik ve günlük kullanım kolaylığı arayanlara hitap ediyor."),
        Car("Toyota", "C-HR", 2021, 52000, 1720000, "Hibrit", "Otomatik",
            "Dikkat çekici crossover tasarımı ve hibrit motoruyla Toyota C-HR. Şehir içi kullanımda pratiklik ve farklı bir tasarım arayanlara yönelik."),
        Car("Honda", "Civic", 2021, 61000, 1580000, "Benzin", "Otomatik",
            "Sportif görünümü, ferah kabini ve dengeli sürüşüyle Honda Civic. Sedan otomobil tercih edenler için dikkat çekici bir seçenek."),
        Car("Ford", "Focus", 2020, 79000, 1280000, "Dizel", "Otomatik",
            "Yol tutuş karakteri ve kullanışlı tasarımıyla Ford Focus. Günlük sürüş ve aile kullanımı için dengeli bir otomobil."),
        Car("Opel", "Astra", 2022, 33000, 1420000, "Benzin", "Otomatik",
            "Modern tasarım çizgileri ve kompakt yapısıyla Opel Astra. Şehir içi kullanımda pratiklik ve konfor arayanlara hitap ediyor."),
        Car("Peugeot", "3008", 2021, 58000, 1850000, "Dizel", "Otomatik",
            "SUV gövde yapısı, dikkat çekici tasarımı ve ferah iç mekânıyla Peugeot 3008. Aile kullanımı ve konforlu yolculuklar için öne çıkıyor."),
        Car("Hyundai", "i20", 2023, 19000, 1120000, "Benzin", "Otomatik",
            "Modern görünümü ve kompakt boyutlarıyla Hyundai i20. Şehir içi ulaşımda kolaylık ve pratik kullanım arayanlar için uygun."),
        Car("Kia", "Sportage", 2022, 42000, 1980000, "Benzin", "Otomatik",
            "Geniş kabini, SUV tasarımı ve yüksek oturma pozisyonuyla Kia Sportage. Aile kullanımına ve uzun yolculuklara uygun bir seçenek."),
        Car("Skoda", "Superb", 2020, 85000, 1900000, "Dizel", "Otomatik",
            "Geniş yaşam alanı, ferah arka koltukları ve konforlu sürüşüyle Skoda Superb. Geniş sedan otomobil arayanlara hitap ediyor."),
        Car("Volvo", "S60", 2021, 49000, 2350000, "Benzin", "Otomatik",
            "İskandinav tasarım anlayışı, konfor odaklı kabini ve premium karakteriyle Volvo S60. Şıklık ve sürüş konforunu bir arada sunan sedan.")
    )

    private val sampleCarsWithLocations = sampleCars.mapIndexed { index, car ->
        val locations = listOf(
            "Ankara" to "Çankaya",
            "İstanbul" to "Kadıköy",
            "İzmir" to "Karşıyaka",
            "Ankara" to "Keçiören",
            "Bursa" to "Nilüfer",
            "Antalya" to "Muratpaşa",
            "İstanbul" to "Beşiktaş",
            "Konya" to "Selçuklu",
            "Eskişehir" to "Tepebaşı",
            "Ankara" to "Yenimahalle",
            "İstanbul" to "Üsküdar",
            "İzmir" to "Bornova"
        )

        val location = locations[index % locations.size]
        car.copy(city = location.first, district = location.second)
    }

    class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)

            val database = OsiDatabase.getDatabase(applicationContext)

            setContent {
                OSITheme {
                    OsiRoot(database = database)
                }
            }
        }
    }

    @Composable
    fun OsiHomeScreen(
        dao: CarDao,
        favoriteDao: FavoriteDao,
        userId: Int
    ) {
        val scope = rememberCoroutineScope()
        val context = LocalContext.current

        val carEntities by dao.getAllCars().collectAsState(initial = emptyList())
        val favoriteIds by favoriteDao.getFavoriteCarIds(userId)
            .collectAsState(initial = emptyList())

        val cars = carEntities.map { entity ->
            val car = entity.toCar()

            if (car.imageUrl.isNullOrBlank() && entity.ownerUserId == null) {
                car.copy(imageResId = getSampleImage(entity.brand, entity.model))
            } else {
                car
            }
        }

        val favorites = cars.filter { it.id in favoriteIds }

        val myCars = cars.filter { car ->
            carEntities.firstOrNull { it.id == car.id }?.ownerUserId == userId
        }

        LaunchedEffect(dao) {
            val existingCars = dao.getAllCars().first()

            if (existingCars.isEmpty()) {
                dao.insertAllCars(sampleCarsWithLocations.map { it.toEntity() })
            } else {
                sampleCarsWithLocations.forEach { car ->
                    dao.updateSampleCarDetails(
                        brand = car.brand,
                        model = car.model,
                        year = car.year,
                        km = car.km,
                        price = car.price.toLong(),
                        fuel = car.fuel,
                        transmission = car.transmission,
                        description = car.description,
                        city = car.city,
                        district = car.district
                    )
                }
            }
        }

        var searchText by remember { mutableStateOf("") }
        var selectedBrand by remember { mutableStateOf("Tümü") }
        var showFilters by remember { mutableStateOf(false) }

        var minPrice by remember { mutableStateOf("") }
        var maxPrice by remember { mutableStateOf("") }
        var minYear by remember { mutableStateOf("") }
        var maxYear by remember { mutableStateOf("") }
        var maxKm by remember { mutableStateOf("") }
        var selectedFuel by remember { mutableStateOf("Tümü") }
        var selectedTransmission by remember { mutableStateOf("Tümü") }

        var sortOption by remember { mutableStateOf("Varsayılan sıralama") }
        var sortMenuExpanded by remember { mutableStateOf(false) }

        val activeFilterCount =
            listOf(minPrice, maxPrice, minYear, maxYear, maxKm)
                .count { it.isNotBlank() } +
                    (if (selectedFuel != "Tümü") 1 else 0) +
                    (if (selectedTransmission != "Tümü") 1 else 0)

        var selectedCar by remember { mutableStateOf<Car?>(null) }
        var showAddListing by remember { mutableStateOf(false) }
        var editingCar by remember { mutableStateOf<Car?>(null) }
        var deletingCar by remember { mutableStateOf<Car?>(null) }
        var currentScreen by remember { mutableStateOf("Ana Sayfa") }

        val brands = listOf("Tümü") + cars.map { it.brand }.distinct()

        val visibleCars = cars.filter { car ->
            val matchesBrand =
                selectedBrand == "Tümü" || car.brand == selectedBrand

            val search = searchText.trim()

            val matchesSearch =
                search.isEmpty() ||
                        car.brand.contains(search, ignoreCase = true) ||
                        car.model.contains(search, ignoreCase = true) ||
                        car.year.toString().contains(search) ||
                        car.city.contains(search, ignoreCase = true) ||
                        car.district.contains(search, ignoreCase = true)

            val minPriceValue = minPrice.toIntOrNull()
            val maxPriceValue = maxPrice.toIntOrNull()
            val minYearValue = minYear.toIntOrNull()
            val maxYearValue = maxYear.toIntOrNull()
            val maxKmValue = maxKm.toIntOrNull()

            val matchesMinPrice = minPriceValue == null || car.price >= minPriceValue
            val matchesMaxPrice = maxPriceValue == null || car.price <= maxPriceValue
            val matchesMinYear = minYearValue == null || car.year >= minYearValue
            val matchesMaxYear = maxYearValue == null || car.year <= maxYearValue
            val matchesMaxKm = maxKmValue == null || car.km <= maxKmValue
            val matchesFuel = selectedFuel == "Tümü" || car.fuel == selectedFuel
            val matchesTransmission =
                selectedTransmission == "Tümü" || car.transmission == selectedTransmission

            matchesBrand &&
                    matchesSearch &&
                    matchesMinPrice &&
                    matchesMaxPrice &&
                    matchesMinYear &&
                    matchesMaxYear &&
                    matchesMaxKm &&
                    matchesFuel &&
                    matchesTransmission
        }

        val displayedCars = when (currentScreen) {
            "Favoriler" -> favorites
            "İlanlarım" -> myCars
            else -> visibleCars
        }

        val sortedCars = if (currentScreen == "Ana Sayfa") {
            when (sortOption) {
                "En düşük fiyat" -> displayedCars.sortedBy { it.price }
                "En yüksek fiyat" -> displayedCars.sortedByDescending { it.price }
                "En yeni model yılı" -> displayedCars.sortedByDescending { it.year }
                "En düşük kilometre" -> displayedCars.sortedBy { it.km }
                "En yüksek kilometre" -> displayedCars.sortedByDescending { it.km }
                else -> displayedCars
            }
        } else {
            displayedCars
        }

        fun toggleFavorite(car: Car) {
            scope.launch {
                if (car.id in favoriteIds) {
                    favoriteDao.removeFavorite(userId, car.id)
                } else {
                    favoriteDao.addFavorite(
                        FavoriteEntity(userId = userId, carId = car.id)
                    )
                }
            }
        }

        fun openWhatsApp(phoneNumber: String, car: Car) {
            val digits = phoneNumber.filter { it.isDigit() }

            val internationalNumber = when {
                digits.startsWith("90") -> digits
                digits.startsWith("0") -> "9$digits"
                digits.length == 10 -> "90$digits"
                else -> digits
            }

            if (internationalNumber.length !in 12..13) {
                android.widget.Toast.makeText(
                    context,
                    "Telefon numarası geçerli değil.",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                return
            }

            val message = "Merhaba, OSİ uygulamasında gördüğüm ${car.brand} ${car.model} ilanınız hakkında bilgi almak istiyorum."

            val whatsappUri = Uri.parse(
                "https://wa.me/$internationalNumber?text=${Uri.encode(message)}"
            )

            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, whatsappUri)
                )
            } catch (e: Exception) {
                android.widget.Toast.makeText(
                    context,
                    "WhatsApp açılamadı. Telefonunuzda WhatsApp yüklü olmayabilir.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }

        Scaffold(
            containerColor = LightBackground,
            bottomBar = {
                Surface(
                    color = White,
                    shadowElevation = 14.dp,
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NavItem("⌂", "Ana Sayfa", currentScreen == "Ana Sayfa") {
                            currentScreen = "Ana Sayfa"
                        }

                        NavItem("♡", "Favoriler", currentScreen == "Favoriler") {
                            currentScreen = "Favoriler"
                        }

                        NavItem("＋", "İlan Ver", false, isAdd = true) {
                            editingCar = null
                            showAddListing = true
                        }

                        NavItem("▤", "İlanlarım", currentScreen == "İlanlarım") {
                            currentScreen = "İlanlarım"
                        }
                    }
                }
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Navy)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OsiLogo()

                        Column {
                            Text(
                                "OSİ",
                                color = White,
                                fontSize = 27.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.sp
                            )

                            Text(
                                "OTOMOBİLİN YENİ ADRESİ",
                                color = Orange,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Surface(
                            color = White.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "●  GÜVENİLİR İLAN",
                                color = White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 9.dp
                                )
                            )
                        }
                    }

                    if (currentScreen == "Ana Sayfa") {
                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            "Hayalindeki otomobili keşfet.",
                            color = White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Aradığın araç OSİ'de seni bekliyor.",
                            color = White.copy(alpha = 0.70f),
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(15.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(15.dp)),
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        "Marka, model, yıl veya şehir ara...",
                                        color = SoftGray,
                                        fontSize = 12.sp
                                    )
                                },
                                leadingIcon = {
                                    Text("⌕", color = Orange, fontSize = 25.sp)
                                },
                                shape = RoundedCornerShape(15.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = White,
                                    unfocusedContainerColor = White,
                                    focusedBorderColor = Orange,
                                    unfocusedBorderColor = White,
                                    focusedTextColor = Navy,
                                    unfocusedTextColor = Navy,
                                    cursorColor = Orange
                                )
                            )

                            Button(
                                onClick = { showFilters = true },
                                modifier = Modifier.height(56.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Orange
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text("☷", fontSize = 20.sp, color = White)
                                    Text(
                                        if (activeFilterCount > 0)
                                            "Filtre ($activeFilterCount)"
                                        else "Filtre",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = White
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            when (currentScreen) {
                                "Favoriler" -> "Beğendiğin otomobiller"
                                "İlanlarım" -> "İlanlarını yönet"
                                else -> "OSİ"
                            },
                            color = White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            when (currentScreen) {
                                "Favoriler" -> "Kaydettiğin araçlara buradan ulaşabilirsin."
                                "İlanlarım" -> "Yayınladığın araçları görüntüleyebilirsin."
                                else -> "Otomobilin yeni adresi"
                            },
                            color = White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }

                if (currentScreen == "Ana Sayfa") {
                    Text(
                        "Markalara göre keşfet",
                        modifier = Modifier.padding(
                            start = 18.dp,
                            top = 18.dp,
                            bottom = 10.dp
                        ),
                        color = Navy,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(brands) { brand ->
                            FilterChip(
                                selected = selectedBrand == brand,
                                onClick = { selectedBrand = brand },
                                label = {
                                    Text(
                                        brand,
                                        fontWeight = if (selectedBrand == brand)
                                            FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Navy,
                                    selectedLabelColor = White,
                                    containerColor = White,
                                    labelColor = Navy
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedBrand == brand,
                                    borderColor = Color(0xFFE1E6ED),
                                    selectedBorderColor = Navy
                                )
                            )
                        }
                    }
                }

                val heading = when (currentScreen) {
                    "Favoriler" -> "Favorilerim"
                    "İlanlarım" -> "Yayınladığım İlanlar"
                    else -> "Öne çıkan otomobiller"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            heading,
                            color = Navy,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            "Senin için seçilen ilanlar",
                            color = SoftGray,
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (currentScreen == "Ana Sayfa") {
                            Box {
                                TextButton(
                                    onClick = { sortMenuExpanded = true },
                                    contentPadding = PaddingValues(
                                        horizontal = 8.dp,
                                        vertical = 6.dp
                                    )
                                ) {
                                    Text(
                                        "⇅ Sırala",
                                        color = Navy,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                DropdownMenu(
                                    expanded = sortMenuExpanded,
                                    onDismissRequest = { sortMenuExpanded = false }
                                ) {
                                    listOf(
                                        "Varsayılan sıralama",
                                        "En düşük fiyat",
                                        "En yüksek fiyat",
                                        "En yeni model yılı",
                                        "En düşük kilometre",
                                        "En yüksek kilometre"
                                    ).forEach { option ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    option,
                                                    color = if (sortOption == option)
                                                        Orange else Navy,
                                                    fontWeight = if (sortOption == option)
                                                        FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            onClick = {
                                                sortOption = option
                                                sortMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            color = Orange.copy(alpha = 0.13f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                "${sortedCars.size} ARAÇ",
                                color = Orange,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(
                                    horizontal = 11.dp,
                                    vertical = 8.dp
                                )
                            )
                        }
                    }
                }

                if (sortedCars.isEmpty()) {
                    EmptyState(
                        title = when (currentScreen) {
                            "Favoriler" -> "Henüz favorin yok"
                            "İlanlarım" -> "Henüz ilan yayınlamadın"
                            else -> "Araç bulunamadı"
                        },
                        message = when (currentScreen) {
                            "Favoriler" ->
                                "Beğendiğin otomobilleri kalp simgesine dokunarak burada saklayabilirsin."
                            "İlanlarım" ->
                                "İlan Ver bölümünden aracını ekleyerek hemen yayınlayabilirsin."
                            else ->
                                "Arama kelimeni veya filtrelerini değiştirmeyi deneyebilirsin."
                        },
                        symbol = when (currentScreen) {
                            "Favoriler" -> "♡"
                            "İlanlarım" -> "＋"
                            else -> "⌕"
                        }
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 14.dp,
                            end = 14.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = sortedCars,
                            key = { it.id }
                        ) { car ->
                            val isOwnedByUser =
                                carEntities.firstOrNull { it.id == car.id }
                                    ?.ownerUserId == userId

                            CarCard(
                                car = car,
                                isFavorite = car.id in favoriteIds,
                                isMyListing = isOwnedByUser,
                                onClick = { selectedCar = car },
                                onToggleFavorite = { toggleFavorite(car) },
                                onEdit = { editingCar = car },
                                onDelete = { deletingCar = car }
                            )
                        }
                    }
                }
            }
        }

        if (showFilters) {
            FilterDialog(
                minPrice = minPrice,
                maxPrice = maxPrice,
                minYear = minYear,
                maxYear = maxYear,
                maxKm = maxKm,
                selectedFuel = selectedFuel,
                selectedTransmission = selectedTransmission,
                onMinPriceChange = { minPrice = it },
                onMaxPriceChange = { maxPrice = it },
                onMinYearChange = { minYear = it },
                onMaxYearChange = { maxYear = it },
                onMaxKmChange = { maxKm = it },
                onFuelChange = { selectedFuel = it },
                onTransmissionChange = { selectedTransmission = it },
                onReset = {
                    minPrice = ""
                    maxPrice = ""
                    minYear = ""
                    maxYear = ""
                    maxKm = ""
                    selectedFuel = "Tümü"
                    selectedTransmission = "Tümü"
                },
                onDismiss = { showFilters = false }
            )
        }

        selectedCar?.let { car ->
            CarDetailDialog(
                car = car,
                isFavorite = car.id in favoriteIds,
                onToggleFavorite = { toggleFavorite(car) },
                onWhatsApp = {
                    if (car.phoneNumber.isNotBlank()) {
                        openWhatsApp(car.phoneNumber, car)
                    }
                },
                onDismiss = { selectedCar = null }
            )
        }

        if (showAddListing || editingCar != null) {
            AddListingDialog(
                existingCar = editingCar,
                onDismiss = {
                    showAddListing = false
                    editingCar = null
                },
                onSave = { updatedCar ->
                    scope.launch {
                        val oldEntity = carEntities.firstOrNull {
                            it.id == updatedCar.id
                        }

                        if (oldEntity != null) {
                            if (oldEntity.ownerUserId == userId) {
                                dao.updateMyCar(
                                    carId = oldEntity.id,
                                    userId = userId,
                                    brand = updatedCar.brand,
                                    model = updatedCar.model,
                                    year = updatedCar.year,
                                    km = updatedCar.km,
                                    price = updatedCar.price.toLong(),
                                    fuel = updatedCar.fuel,
                                    transmission = updatedCar.transmission,
                                    description = updatedCar.description,
                                    imageUrl = updatedCar.imageUrl,
                                    city = updatedCar.city,
                                    district = updatedCar.district,
                                    phoneNumber = updatedCar.phoneNumber
                                )
                            }
                        } else {
                            dao.insertCar(
                                updatedCar.toEntity(
                                    isMyListing = true,
                                    ownerUserId = userId
                                )
                            )
                        }
                    }

                    selectedBrand = "Tümü"
                    searchText = ""
                    currentScreen = "İlanlarım"
                    showAddListing = false
                    editingCar = null
                }
            )
        }

        deletingCar?.let { car ->
            AlertDialog(
                onDismissRequest = { deletingCar = null },
                containerColor = White,
                title = {
                    Text(
                        "İlanı sil",
                        color = Navy,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text("${car.brand} ${car.model} ilanını silmek istediğine emin misin?")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                dao.deleteMyCar(
                                    carId = car.id,
                                    userId = userId
                                )
                            }
                            deletingCar = null
                        }
                    ) {
                        Text("Evet, Sil", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deletingCar = null }) {
                        Text("Vazgeç", color = Navy)
                    }
                }
            )
        }
    }

    @Composable
    fun FilterDialog(
        minPrice: String,
        maxPrice: String,
        minYear: String,
        maxYear: String,
        maxKm: String,
        selectedFuel: String,
        selectedTransmission: String,
        onMinPriceChange: (String) -> Unit,
        onMaxPriceChange: (String) -> Unit,
        onMinYearChange: (String) -> Unit,
        onMaxYearChange: (String) -> Unit,
        onMaxKmChange: (String) -> Unit,
        onFuelChange: (String) -> Unit,
        onTransmissionChange: (String) -> Unit,
        onReset: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val minPriceNumber = minPrice.toIntOrNull()
        val maxPriceNumber = maxPrice.toIntOrNull()
        val minYearNumber = minYear.toIntOrNull()
        val maxYearNumber = maxYear.toIntOrNull()

        val priceError =
            minPriceNumber != null &&
                    maxPriceNumber != null &&
                    minPriceNumber > maxPriceNumber

        val yearError =
            minYearNumber != null &&
                    maxYearNumber != null &&
                    minYearNumber > maxYearNumber

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = White,
            title = {
                Column {
                    Text(
                        "Gelişmiş filtreleme",
                        color = Navy,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Aradığın otomobili daha kolay bul.",
                        color = SoftGray,
                        fontSize = 12.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 490.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Fiyat aralığı (TL)", color = Navy, fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minPrice,
                            onValueChange = {
                                onMinPriceChange(it.filter { c -> c.isDigit() })
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("En az") },
                            placeholder = { Text("500000") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = maxPrice,
                            onValueChange = {
                                onMaxPriceChange(it.filter { c -> c.isDigit() })
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("En çok") },
                            placeholder = { Text("3000000") },
                            singleLine = true
                        )
                    }

                    if (priceError) {
                        Text(
                            "Minimum fiyat maksimum fiyattan büyük olamaz.",
                            color = Color.Red,
                            fontSize = 11.sp
                        )
                    }

                    HorizontalDivider(color = LightBackground)

                    Text("Model yılı", color = Navy, fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minYear,
                            onValueChange = {
                                onMinYearChange(it.filter { c -> c.isDigit() }.take(4))
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("En eski") },
                            placeholder = { Text("2018") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = maxYear,
                            onValueChange = {
                                onMaxYearChange(it.filter { c -> c.isDigit() }.take(4))
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("En yeni") },
                            placeholder = { Text("2026") },
                            singleLine = true
                        )
                    }

                    if (yearError) {
                        Text(
                            "Başlangıç yılı bitiş yılından büyük olamaz.",
                            color = Color.Red,
                            fontSize = 11.sp
                        )
                    }

                    HorizontalDivider(color = LightBackground)

                    Text("Kilometre sınırı", color = Navy, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = maxKm,
                        onValueChange = {
                            onMaxKmChange(it.filter { c -> c.isDigit() })
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("En fazla kilometre") },
                        placeholder = { Text("100000") },
                        singleLine = true
                    )

                    HorizontalDivider(color = LightBackground)

                    Text("Yakıt türü", color = Navy, fontWeight = FontWeight.Bold)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(listOf("Tümü", "Benzin", "Dizel", "Hibrit", "Elektrik")) {
                            FilterChip(
                                selected = selectedFuel == it,
                                onClick = { onFuelChange(it) },
                                label = { Text(it, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Navy,
                                    selectedLabelColor = White
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = LightBackground)

                    Text("Vites türü", color = Navy, fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tümü", "Manuel", "Otomatik").forEach {
                            FilterChip(
                                selected = selectedTransmission == it,
                                onClick = { onTransmissionChange(it) },
                                label = { Text(it) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Navy,
                                    selectedLabelColor = White
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismiss,
                    enabled = !priceError && !yearError,
                    colors = ButtonDefaults.buttonColors(containerColor = Orange),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Sonuçları göster", color = White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onReset) {
                    Text("Filtreleri temizle", color = Navy)
                }
            }
        )
    }

    @Composable
    fun OsiLogo() {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Orange),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "O",
                color = Navy,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "S",
                color = White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.offset(x = 10.dp, y = 8.dp)
            )
        }
    }

    @Composable
    fun EmptyState(
        title: String,
        message: String,
        symbol: String
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp, vertical = 45.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Navy.copy(alpha = 0.07f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    symbol,
                    color = Orange,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                title,
                color = Navy,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                message,
                color = SoftGray,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }

    @Composable
    fun NavItem(
        symbol: String,
        label: String,
        selected: Boolean,
        isAdd: Boolean = false,
        onClick: () -> Unit
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable { onClick() }
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isAdd) {
                Box(
                    modifier = Modifier
                        .size(43.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Orange),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        symbol,
                        color = White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(43.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Navy else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        symbol,
                        color = if (selected) Orange else SoftGray,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                label,
                color = if (selected || isAdd) Navy else SoftGray,
                fontSize = 10.sp,
                fontWeight = if (selected || isAdd) FontWeight.Bold else FontWeight.Medium
            )
        }
    }

    @Composable
    fun AddListingDialog(
        existingCar: Car? = null,
        onDismiss: () -> Unit,
        onSave: (Car) -> Unit
    ) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        var brand by remember(existingCar) { mutableStateOf(existingCar?.brand ?: "") }
        var model by remember(existingCar) { mutableStateOf(existingCar?.model ?: "") }
        var year by remember(existingCar) { mutableStateOf(existingCar?.year?.toString() ?: "") }
        var km by remember(existingCar) { mutableStateOf(existingCar?.km?.toString() ?: "") }
        var price by remember(existingCar) { mutableStateOf(existingCar?.price?.toString() ?: "") }
        var fuel by remember(existingCar) { mutableStateOf(existingCar?.fuel ?: "Benzin") }
        var transmission by remember(existingCar) { mutableStateOf(existingCar?.transmission ?: "Otomatik") }
        var description by remember(existingCar) { mutableStateOf(existingCar?.description ?: "") }
        var city by remember(existingCar) { mutableStateOf(existingCar?.city ?: "") }
        var district by remember(existingCar) { mutableStateOf(existingCar?.district ?: "") }
        var phoneNumber by remember(existingCar) {
            mutableStateOf(existingCar?.phoneNumber ?: "")
        }
        var imageUri by remember(existingCar) { mutableStateOf(existingCar?.imageUrl) }
        var errorMessage by remember { mutableStateOf("") }
        var isCopyingImage by remember { mutableStateOf(false) }

        val imagePicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    isCopyingImage = true
                    errorMessage = ""

                    try {
                        val savedPath = withContext(Dispatchers.IO) {
                            val imageDirectory = File(context.filesDir, "listing_images")

                            if (!imageDirectory.exists()) imageDirectory.mkdirs()

                            if (!imageDirectory.exists()) {
                                throw IOException("Fotoğraf klasörü oluşturulamadı.")
                            }

                            val mimeType = context.contentResolver.getType(uri)

                            val extension = when (mimeType) {
                                "image/png" -> "png"
                                "image/webp" -> "webp"
                                "image/gif" -> "gif"
                                else -> "jpg"
                            }

                            val destinationFile = File(
                                imageDirectory,
                                "car_${System.currentTimeMillis()}.$extension"
                            )

                            val inputStream = context.contentResolver.openInputStream(uri)
                                ?: throw IOException("Fotoğraf okunamadı.")

                            inputStream.use { input ->
                                FileOutputStream(destinationFile).use { output ->
                                    input.copyTo(output)
                                }
                            }

                            destinationFile.absolutePath
                        }

                        imageUri = savedPath
                    } catch (e: Exception) {
                        errorMessage =
                            "Fotoğraf kaydedilemedi: ${e.localizedMessage ?: "Bilinmeyen hata"}"
                    } finally {
                        isCopyingImage = false
                    }
                }
            }
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = White,
            title = {
                Column {
                    Text(
                        if (existingCar == null) "Yeni otomobil ilanı" else "İlanı düzenle",
                        color = Navy,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )

                    Text(
                        "Aracının bilgilerini eksiksiz doldur.",
                        color = SoftGray,
                        fontSize = 12.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 470.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    if (!imageUri.isNullOrBlank()) {
                        AsyncImage(
                            model = carImageModel(imageUri),
                            contentDescription = "Araç fotoğrafı",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(105.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(LightBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (isCopyingImage) "Fotoğraf kaydediliyor..." else "🚘 Araç fotoğrafı ekle",
                                color = Navy,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Button(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isCopyingImage,
                        colors = ButtonDefaults.buttonColors(containerColor = Navy),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isCopyingImage) "Kaydediliyor..." else "Galeriden fotoğraf seç")
                    }

                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Marka") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Model") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Model yılı") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = km,
                        onValueChange = { km = it.filter { c -> c.isDigit() } },
                        label = { Text("Kilometre") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter { c -> c.isDigit() } },
                        label = { Text("Fiyat (TL)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    HorizontalDivider(color = LightBackground)

                    Text(
                        "Konum bilgileri",
                        color = Navy,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("Şehir") },
                        placeholder = { Text("Örn. Ankara") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("İlçe") },
                        placeholder = { Text("Örn. Keçiören") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    HorizontalDivider(color = LightBackground)

                    Text(
                        "Satıcı iletişim bilgileri",
                        color = Navy,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = {
                            phoneNumber = it.filter { c -> c.isDigit() || c == '+' }
                                .take(15)
                        },
                        label = { Text("WhatsApp telefon numarası") },
                        placeholder = { Text("05XXXXXXXXX") },
                        supportingText = {
                            Text("Örnek: 05XX XXX XX XX")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Yakıt türü", color = Navy, fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Benzin", "Dizel", "Hibrit", "Elektrik").forEach {
                            FilterChip(
                                selected = fuel == it,
                                onClick = { fuel = it },
                                label = { Text(it, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("Vites türü", color = Navy, fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Manuel", "Otomatik").forEach {
                            FilterChip(
                                selected = transmission == it,
                                onClick = { transmission = it },
                                label = { Text(it) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("İlan açıklaması") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isCopyingImage,
                    onClick = {
                        val yearNumber = year.toIntOrNull()
                        val kmNumber = km.toIntOrNull()
                        val priceNumber = price.toIntOrNull()
                        val phoneDigits = phoneNumber.filter { it.isDigit() }

                        if (
                            brand.isBlank() ||
                            model.isBlank() ||
                            yearNumber == null ||
                            kmNumber == null ||
                            priceNumber == null ||
                            city.isBlank() ||
                            district.isBlank() ||
                            phoneDigits.length !in 10..13
                        ) {
                            errorMessage =
                                "Marka, model, yıl, kilometre, fiyat, şehir, ilçe ve geçerli telefon numarası gir."
                        } else if (
                            yearNumber !in 1900..2026 ||
                            kmNumber < 0 ||
                            priceNumber <= 0
                        ) {
                            errorMessage = "Yıl, kilometre veya fiyat geçersiz."
                        } else {
                            onSave(
                                Car(
                                    brand = brand.trim(),
                                    model = model.trim(),
                                    year = yearNumber,
                                    km = kmNumber,
                                    price = priceNumber,
                                    fuel = fuel,
                                    transmission = transmission,
                                    description = description.ifBlank {
                                        "İlan sahibi tarafından eklenmiştir."
                                    },
                                    imageUrl = imageUri,
                                    id = existingCar?.id ?: 0,
                                    city = city.trim(),
                                    district = district.trim(),
                                    phoneNumber = phoneNumber.trim()
                                )
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Orange),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        if (existingCar == null) "İlanı yayınla" else "Değişiklikleri kaydet",
                        color = White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Vazgeç", color = Navy)
                }
            }
        )
    }

    @Composable
    fun CarCard(
        car: Car,
        isFavorite: Boolean,
        isMyListing: Boolean,
        onClick: () -> Unit,
        onToggleFavorite: () -> Unit,
        onEdit: () -> Unit,
        onDelete: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .background(LightBackground)
                ) {
                    if (car.imageResId != null || !car.imageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = car.imageResId ?: carImageModel(car.imageUrl),
                            contentDescription = "${car.brand} ${car.model}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚘", fontSize = 65.sp)
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        color = Navy,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "OSİ SEÇKİSİ",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!isMyListing) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(42.dp)
                                .clickable { onToggleFavorite() },
                            color = White,
                            shape = CircleShape,
                            shadowElevation = 3.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (isFavorite) "♥" else "♡",
                                    color = if (isFavorite) Orange else Navy,
                                    fontSize = 25.sp
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.padding(15.dp)) {
                    Text(
                        "${car.brand} ${car.model}",
                        color = Navy,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        "${car.year} Model  •  ${formatKm(car.km)} km",
                        color = SoftGray,
                        fontSize = 12.sp
                    )

                    if (car.city.isNotBlank() || car.district.isNotBlank()) {
                        Spacer(modifier = Modifier.height(7.dp))

                        Text(
                            "📍 " + listOf(car.district, car.city)
                                .filter { it.isNotBlank() }
                                .joinToString(", "),
                            color = Navy,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailInfoCard(
                            title = "Yakıt",
                            value = car.fuel,
                            modifier = Modifier.weight(1f)
                        )

                        DetailInfoCard(
                            title = "Vites",
                            value = car.transmission,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(13.dp))
                    HorizontalDivider(color = LightBackground)
                    Spacer(modifier = Modifier.height(11.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "İLAN FİYATI",
                                color = SoftGray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                formatPrice(car.price),
                                color = Orange,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Text(
                            "Detayları Gör  →",
                            color = Navy,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isMyListing) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = LightBackground)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onEdit) {
                                Text("✏ Düzenle", color = Navy)
                            }

                            TextButton(onClick = onDelete) {
                                Text("Sil", color = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun CarDetailDialog(
        car: Car,
        isFavorite: Boolean,
        onToggleFavorite: () -> Unit,
        onWhatsApp: () -> Unit,
        onDismiss: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = White,
            title = {
                Column {
                    Text(
                        "${car.brand} ${car.model}",
                        color = Navy,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        "Araç ilanı ve detayları",
                        color = SoftGray,
                        fontSize = 12.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 500.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(LightBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        if (car.imageResId != null || !car.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = car.imageResId ?: carImageModel(car.imageUrl),
                                contentDescription = "${car.brand} ${car.model}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text("🚘", fontSize = 65.sp)
                        }
                    }

                    Surface(
                        color = Navy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "İLAN FİYATI",
                                color = White.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                formatPrice(car.price),
                                color = Orange,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Text(
                        "Araç özellikleri",
                        color = Navy,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailInfoCard(
                            title = "Model yılı",
                            value = car.year.toString(),
                            modifier = Modifier.weight(1f)
                        )

                        DetailInfoCard(
                            title = "Kilometre",
                            value = "${formatKm(car.km)} km",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailInfoCard(
                            title = "Yakıt",
                            value = car.fuel,
                            modifier = Modifier.weight(1f)
                        )

                        DetailInfoCard(
                            title = "Vites",
                            value = car.transmission,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (car.city.isNotBlank() || car.district.isNotBlank()) {
                        HorizontalDivider(color = LightBackground)

                        Text(
                            "📍 İlan konumu",
                            color = Navy,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = LightBackground,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(13.dp)) {
                                if (car.city.isNotBlank()) {
                                    DetailRow("Şehir", car.city)
                                }

                                if (car.district.isNotBlank()) {
                                    DetailRow("İlçe", car.district)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = LightBackground)

                    Text(
                        "İlan açıklaması",
                        color = Navy,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = car.description,
                        color = Color.DarkGray,
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    )

                    Button(
                        onClick = onToggleFavorite,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFavorite) Navy else Orange
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (isFavorite) "♥ Favorilerden çıkar" else "♡ Favorilerime ekle",
                            color = White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (car.phoneNumber.isNotBlank()) {
                        Button(
                            onClick = onWhatsApp,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF25D366)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "WhatsApp'tan Satıcıya Ulaş",
                                color = White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = LightBackground,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Bu ilanda henüz telefon numarası bulunmuyor.",
                                modifier = Modifier.padding(12.dp),
                                color = SoftGray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("Kapat", color = Navy, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    @Composable
    fun DetailInfoCard(
        title: String,
        value: String,
        modifier: Modifier = Modifier
    ) {
        Surface(
            modifier = modifier,
            color = LightBackground,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    title,
                    color = SoftGray,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    value,
                    color = Navy,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    @Composable
    fun DetailRow(label: String, value: String) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = SoftGray)
            Text(value, color = Navy, fontWeight = FontWeight.SemiBold)
        }
    }

    fun formatPrice(price: Int): String {
        return NumberFormat.getNumberInstance(Locale("tr", "TR"))
            .format(price) + " TL"
    }

    fun formatKm(km: Int): String {
        return NumberFormat.getNumberInstance(Locale("tr", "TR"))
            .format(km)
    }