package com.example.data.seed

import com.example.model.FactlandCategories
import com.example.model.InfographicItem
import com.example.model.InfographicType
import com.example.util.PersianTextNormalizer

object InfographicSeedData {
    val items: List<InfographicItem> = listOf(
        InfographicItem(
            id = "info_planet_scale",
            titleFa = "مقایسه اندازه سیاره‌های منظومه شمسی",
            subtitleFa = "از عطاردِ کوچک تا مشتریِ غول‌پیکر در یک مقیاس نسبی",
            categoryId = FactlandCategories.SPACE_ASTRONOMY,
            type = InfographicType.PLANET_SCALE,
            keyTakeaways = listOf(
                "قطر مشتری نزدیک به ۱۱ برابر زمین و حدود ۲۸ برابر عطارد است.",
                "چهار سیاره درونی سنگی و کوچک‌اند، در حالی که چهار سیاره بیرونی غول‌های گازی و یخی هستند.",
                "اگر زمین را به اندازه یک تیله تصور کنیم، مشتری به اندازه یک توپ بسکتبال خواهد بود.",
            ),
            sourceName = "ناسا (NASA Planetary Fact Sheet)",
            linkedFactIds = listOf("space_venus_day", "space_voyager_golden"),
        ),
        InfographicItem(
            id = "info_animal_scale",
            titleFa = "مقایسه جثه و شگفتی موجودات زنده",
            subtitleFa = "از خرس آبی میکروسکوپی تا نهنگ آبی و هشت‌پای اقیانوسی",
            categoryId = FactlandCategories.STRANGE_CREATURES,
            type = InfographicType.ANIMAL_SCALE,
            keyTakeaways = listOf(
                "نهنگ آبی با طول حدود ۳۰ متر و وزن نزدیک به ۱۷۰ تن بزرگ‌ترین جانور شناخته‌شده تاریخ زمین است.",
                "خرس آبی (تاردیگراد) تنها نیم میلی‌متر طول دارد، اما تابش فضایی و خلاء را تحمل می‌کند.",
                "عروس دریایی نامیرا در ابعاد چند میلی‌متر توان بازگرداندن چرخه سلولی خود را دارد.",
            ),
            sourceName = "دایرةالمعارف زیست‌شناسی و نشنال جئوگرافیک",
            linkedFactIds = listOf("creature_tardigrade", "creature_octopus_hearts", "creature_immortal_jellyfish"),
        ),
        InfographicItem(
            id = "info_human_body_energy",
            titleFa = "نقشه مصرف انرژی و شگفتی‌های بدن انسان",
            subtitleFa = "مغز تنها ۲ درصد وزن بدن است اما ۲۰ درصد انرژی روزانه را مصرف می‌کند",
            categoryId = FactlandCategories.HUMAN_BODY,
            type = InfographicType.HUMAN_BODY_ENERGY,
            keyTakeaways = listOf(
                "مغز حدود ۲۰ درصد اکسیژن و گلوکز بدن را صرف پردازش اطلاعات و ترمیم در خواب می‌کند.",
                "قلب در طول یک روز حدود ۱۰۰ هزار بار می‌تپد و هزاران لیتر خون را پمپاژ می‌کند.",
                "قرنیه چشم فاقد رگ خونی است و اکسیژن را مستقیم از هوا و اشک جذب می‌کند.",
            ),
            sourceName = "دانشکده پزشکی هاروارد و پژوهش‌های فیزیولوژی",
            linkedFactIds = listOf("body_brain_energy", "body_sleep_cleaning", "body_cornea_oxygen"),
        ),
        InfographicItem(
            id = "info_qanat_cycle",
            titleFa = "چرخه مهندسی قنات ایرانی در کویر",
            subtitleFa = "استخراج آب زیرزمینی با نیروی ثقل و بدون نیاز به پمپ یا برق",
            categoryId = FactlandCategories.IRANIAN_ENGINEERING,
            type = InfographicType.QANAT_CYCLE,
            keyTakeaways = listOf(
                "مادرچاه در دامنه‌های کوهستانی حفر می‌شود تا به سفره آب زیرزمینی برسد.",
                "کانال زیرزمینی با شیب ملایم و دقیق (۱ تا ۲ در هزار) آب را کیلومترها در زیر زمین و دور از تبخیر هدایت می‌کند.",
                "چاه‌های عمودی (میله) برای تهویه هوا، لایروبی و دسترسی مهندسی در طول مسیر قرار دارند.",
            ),
            sourceName = "میراث جهانی قنات ایرانی در یونسکو",
            linkedFactIds = listOf("eng_qanat_system", "eng_shushtar_hydraulics"),
        ),
        InfographicItem(
            id = "info_iran_dynasties",
            titleFa = "خط زمانی دوره‌های مهم تاریخ ایران",
            subtitleFa = "از شهر سوخته و عیلام تا هخامنشیان، اشکانیان، ساسانیان و عصر زرین دانش",
            categoryId = FactlandCategories.ANCIENT_IRAN,
            type = InfographicType.IRAN_DYNASTIES,
            keyTakeaways = listOf(
                "تمدن‌های عیلام و شهر سوخته بیش از ۴٬۵۰۰ سال پیش شبکه‌های شهری و بازرگانی پیشرفته داشتند.",
                "دوره‌های هخامنشی، اشکانی و ساسانی بیش از هزار و صد سال استمرار دولت‌سازی و مهندسی را رقم زدند.",
                "در قرون میانه، دانشمندان ایرانی ستون‌های پزشکی، جبر، نجوم و اپتیک جهان را بنا نهادند.",
            ),
            sourceName = "دانشنامه ایرانیکا و تاریخ کمبریج ایران",
            linkedFactIds = listOf("iran_persepolis_tablets", "iran_cyrus_cylinder", "arch_chogha_zanbil"),
        ),
        InfographicItem(
            id = "info_persepolis_garden",
            titleFa = "هندسه چهارباغ ایرانی و آبرسانی هوشمند",
            subtitleFa = "الگوی طراحی چهارگانه باغ ایرانی که در معماری جهان الگوبرداری شد",
            categoryId = FactlandCategories.IRANIAN_CULTURE,
            type = InfographicType.PERSEPOLIS_GARDEN,
            keyTakeaways = listOf(
                "دو جوی آب متعامد، باغ را به چهار بخش متقارن (چهارباغ) تقسیم می‌کند.",
                "کوشک مرکزی در محل تلاقی آب‌ها و سایه درختان، دمای محیط را به‌طور طبیعی خنک نگه می‌دارد.",
                "این الگو از پاسارگاد هخامنشی تا باغ‌های فین کاشان و باغ‌های هند و اندلس گسترش یافت.",
            ),
            sourceName = "پرونده جهانی باغ ایرانی در یونسکو",
            linkedFactIds = listOf("culture_persian_garden", "eng_yazd_badgir"),
        ),
        InfographicItem(
            id = "info_star_lifecycle",
            titleFa = "چرخه تولد تا پایان عمر ستاره‌ها",
            subtitleFa = "مسیر تحول ستاره‌های هم‌اندازه خورشید در برابر ابرغول‌های کیهانی",
            categoryId = FactlandCategories.SPACE_ASTRONOMY,
            type = InfographicType.STAR_LIFECYCLE,
            keyTakeaways = listOf(
                "تمام ستاره‌ها در سحابی‌های متراکم گاز و غبار متولد می‌شوند.",
                "ستاره‌های متوسط مانند خورشید در پایان عمر به غول سرخ و سپس کوتوله سفید تبدیل می‌شوند.",
                "ستاره‌های بسیار پرجرم با انفجار ابرنواختری به ستاره نوترونی یا سیاه‌چاله می‌انجامند.",
            ),
            sourceName = "ناسا و رصدخانه چاندرا",
            linkedFactIds = listOf("space_neutron_star", "inv_radio_telescopes"),
        ),
        InfographicItem(
            id = "info_ancient_civilizations",
            titleFa = "مقایسه کانون‌های بزرگ تمدن باستان",
            subtitleFa = "دستاوردهای شاخص ایران، میان‌رودان، مصر، دره سند، چین و یونان",
            categoryId = FactlandCategories.WORLD_HISTORY,
            type = InfographicType.ANCIENT_CIVILIZATIONS,
            keyTakeaways = listOf(
                "اختراع خط، چرخ، قوانین مکتوب، قنات، محاسبه محیط زمین و راه شاهی حاصل تبادل تمدنی باستان است.",
                "جاده ابریشم پیوند میان تمدن‌های شرق و غرب آسیا و مدیترانه را برقرار می‌کرد.",
            ),
            sourceName = "تاریخ تمدن و میراث جهانی یونسکو",
            linkedFactIds = listOf("world_silk_road", "world_rosetta_stone", "world_antikythera"),
        ),
        InfographicItem(
            id = "info_knowledge_inventions",
            titleFa = "اختراعات و جهش‌های علمی تاریخ بشر",
            subtitleFa = "از رصد اپتیک ابن هیثم و محاسبه بیرونی تا چاپ و تلسکوپ‌های رادیویی",
            categoryId = FactlandCategories.INVENTIONS_DISCOVERIES,
            type = InfographicType.KNOWLEDGE_INVENTIONS,
            keyTakeaways = listOf(
                "روش آزمایشی ابن هیثم پایه علم اپتیک مدرن و عکاسی شد.",
                "محاسبه شعاع زمین توسط ابوریحان بیرونی با مثلثات و ارتفاع کوه نمونه‌ای برجسته از علم تجربی است.",
                "انفجار اطلاعات از چاپ متحرک تا امواج رادیویی و تلسکوپ‌های کیهانی ادامه یافت.",
            ),
            sourceName = "تاریخ علم استنفورد و آکادمی علوم",
            linkedFactIds = listOf("inv_biruni_earth", "inv_ibn_haytham_optics", "inv_printing_press"),
        ),
        InfographicItem(
            id = "info_iran_nature_wonders",
            titleFa = "نقشه اقلیم و شگفتی‌های طبیعی ایران",
            subtitleFa = "تضاد اقلیمی کم‌نظیر از گرم‌ترین نقطه ثبت‌شده زمین در لوت تا جنگل‌های هیرکانی",
            categoryId = FactlandCategories.NATURE_WONDERS,
            type = InfographicType.IRAN_NATURE_WONDERS,
            keyTakeaways = listOf(
                "گندم‌بریان در بیابان لوت یکی از بالاترین دماهای سطح زمین (بیش از ۷۰ درجه در اندازه‌گیری ماهواره‌ای) را ثبت کرده است.",
                "جنگل‌های هیرکانی در شمال ایران بازمانده دوره‌های زمین‌شناسی میلیون‌ها سال پیش‌اند.",
                "گنبدهای نمکی، بادگیرهای کویری و کویر مرنجاب تنوع زمین‌شناختی ایران را برجسته می‌کنند.",
            ),
            sourceName = "داده‌های ماهواره‌ای ناسا و سازمان حفاظت محیط زیست",
            linkedFactIds = listOf("nature_lut_heat", "nature_kavir_salt"),
        ),
    )

    fun findById(id: String): InfographicItem? = items.firstOrNull { it.id == id }

    fun search(query: String): List<InfographicItem> {
        if (query.isBlank()) return items
        return items.filter { item ->
            val blob = PersianTextNormalizer.buildSearchBlob(
                item.titleFa,
                item.subtitleFa,
                item.keyTakeaways.joinToString(" "),
                item.sourceName,
            )
            PersianTextNormalizer.matches(blob, query)
        }
    }
}
