package com.adhan.app
import android.content.Context

data class City(val ar: String, val en: String, val lat: Double, val lng: Double)

object Prefs {
    // اسم عربي|اسم لاتيني|خط العرض|خط الطول  (إحداثيات تقريبية لمركز المدينة)
    private const val RAW = """تاونات|Taounate|34.5367|-4.6403
فاس|Fes|34.0331|-5.0003
الرباط|Rabat|34.0209|-6.8416
سلا|Salé|34.0531|-6.7985
تمارة|Temara|33.9287|-6.9068
الصخيرات|Skhirat|33.8500|-7.0333
بوزنيقة|Bouznika|33.7894|-7.1597
بن سليمان|Benslimane|33.6167|-7.1167
الدار البيضاء|Casablanca|33.5731|-7.5898
المحمدية|Mohammedia|33.6866|-7.3830
سطات|Settat|33.0011|-7.6166
برشيد|Berrechid|33.2655|-7.5875
الجديدة|El Jadida|33.2316|-8.5007
أزمور|Azemmour|33.2870|-8.3400
سيدي بنور|Sidi Bennour|32.6500|-8.4300
آسفي|Safi|32.2994|-9.2372
اليوسفية|Youssoufia|32.2467|-8.5292
الصويرة|Essaouira|31.5085|-9.7595
مراكش|Marrakech|31.6295|-7.9811
قلعة السراغنة|Kelaat Sraghna|32.0533|-7.4064
بني ملال|Beni Mellal|32.3373|-6.3498
الفقيه بن صالح|Fquih Ben Salah|32.5000|-6.6900
أزيلال|Azilal|31.9617|-6.5719
خريبكة|Khouribga|32.8811|-6.9063
وادي زم|Oued Zem|32.8631|-6.5736
خنيفرة|Khenifra|32.9340|-5.6680
مكناس|Meknes|33.8935|-5.5473
أزرو|Azrou|33.4344|-5.2214
إفران|Ifrane|33.5228|-5.1106
الخميسات|Khemisset|33.8244|-6.0661
تيفلت|Tiflet|33.8950|-6.3060
القنيطرة|Kenitra|34.2610|-6.5802
سيدي سليمان|Sidi Slimane|34.2650|-5.9260
سيدي قاسم|Sidi Kacem|34.2214|-5.7077
القصر الكبير|Ksar el-Kebir|35.0017|-5.9039
العرائش|Larache|35.1932|-6.1557
أصيلة|Asilah|35.4650|-6.0340
وزان|Ouezzane|34.7969|-5.5780
شفشاون|Chefchaouen|35.1688|-5.2636
طنجة|Tangier|35.7595|-5.8340
تطوان|Tetouan|35.5785|-5.3684
مرتيل|Martil|35.6167|-5.2750
المضيق|M'diq|35.6850|-5.3250
الفنيدق|Fnideq|35.8489|-5.3578
الحسيمة|Al Hoceima|35.2517|-3.9372
بني بوعياش|Driouch|34.9800|-3.3900
ميضار|Midar|34.9400|-3.5400
الناظور|Nador|35.1681|-2.9335
بركان|Berkane|34.9200|-2.3200
وجدة|Oujda|34.6814|-1.9086
تاوريرت|Taourirt|34.4056|-2.8978
جرادة|Jerada|34.3100|-2.1600
فكيك|Figuig|32.1090|-1.2290
بوعرفة|Bouarfa|32.5300|-1.9600
تازة|Taza|34.2100|-4.0100
كرسيف|Guercif|34.2272|-3.3544
صفرو|Sefrou|33.8300|-4.8300
مولاي يعقوب|Moulay Yacoub|34.0833|-5.1833
بولمان|Boulemane|33.3600|-4.7300
ميدلت|Midelt|32.6852|-4.7345
الراشيدية|Errachidia|31.9314|-4.4244
تنغير|Tinghir|31.5147|-5.5328
ورزازات|Ouarzazate|30.9189|-6.8934
زاكورة|Zagora|30.3324|-5.8384
أكادير|Agadir|30.4278|-9.5981
إنزكان|Inezgane|30.3553|-9.5361
آيت ملول|Ait Melloul|30.3341|-9.4972
تارودانت|Taroudant|30.4703|-8.8770
تيزنيت|Tiznit|29.6974|-9.7316
سيدي إفني|Sidi Ifni|29.3797|-10.1730
كلميم|Guelmim|28.9870|-10.0574
طانطان|Tan-Tan|28.4380|-11.1030
العيون|Laayoune|27.1253|-13.1625
السمارة|Smara|26.7384|-11.6719
بوجدور|Boujdour|26.1270|-14.4840
الداخلة|Dakhla|23.6848|-15.9580
مكة المكرمة|Makkah|21.3891|39.8579
المدينة المنورة|Madinah|24.4686|39.6142"""
    val cities: List<City> = RAW.lines().map { l -> l.split("|").let { City(it[0], it[1], it[2].toDouble(), it[3].toDouble()) } }
    val muezzins = listOf("الصوت الافتراضي" to "", "مشاري العفاسي" to "adhan_afasy", "عبد الباسط عبد الصمد" to "adhan_basit",
        "الحرم المكي" to "adhan_makkah", "الحرم النبوي" to "adhan_madina")
    private fun p(c: Context) = c.getSharedPreferences("p", Context.MODE_PRIVATE)
    fun cityIdx(c: Context) = p(c).getInt("city", 0).coerceIn(0, cities.size - 1)
    fun city(c: Context) = cities[cityIdx(c)]
    fun muezzinIdx(c: Context) = p(c).getInt("mz", 0)
    fun raw(c: Context) = muezzins[muezzinIdx(c)].second
    fun tz(c: Context) = p(c).getInt("tz", 0)
    fun madhhab(c: Context) = p(c).getInt("madhhab", 0)   // 0 = ظل المثل (مالكي/شافعي/حنبلي) ، 1 = ظل المثلين (حنفي)
    fun lang(c: Context) = p(c).getString("lang", "ar")!!
    fun enabled(c: Context, i: Int) = p(c).getBoolean("on$i", true)
    fun set(c: Context, k: String, v: Any) = p(c).edit().apply { when (v) { is Int -> putInt(k, v); is String -> putString(k, v); is Boolean -> putBoolean(k, v) } }.apply()
}
