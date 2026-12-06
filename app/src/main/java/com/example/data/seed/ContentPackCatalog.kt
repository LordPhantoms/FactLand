package com.example.data.seed

import com.example.data.db.ContentPackEntity
import com.example.model.FactlandCategories

object ContentPackCatalog {

    fun getBuiltInPacks(installedAt: Long = 1735689600000L): List<ContentPackEntity> = listOf(
        ContentPackEntity(
            id = "pack_iran_history",
            titleFa = "بسته تاریخ و تمدن ایران",
            descriptionFa = "شامل حقایق اسرار ایران باستان، تخت جمشید، منشور کوروش، شهر سوخته و فرهنگ ایرانی",
            packVersion = 1,
            categoryId = FactlandCategories.ANCIENT_IRAN,
            factCount = 9,
            sourceSummary = "دانشنامه ایرانیکا، یونسکو، موزه بریتانیا",
            isBuiltIn = true,
            installedAt = installedAt,
        ),
        ContentPackEntity(
            id = "pack_world_civilizations",
            titleFa = "بسته تمدن‌های جهان",
            descriptionFa = "سنگ روزتا، جاده ابریشم، سازوکار آنتیکیترا و باستان‌شناسی گوبکلی‌تپه",
            packVersion = 1,
            categoryId = FactlandCategories.WORLD_HISTORY,
            factCount = 4,
            sourceSummary = "یونسکو، بریتانیکا، موزه ملی آتن",
            isBuiltIn = true,
            installedAt = installedAt,
        ),
        ContentPackEntity(
            id = "pack_space_astronomy",
            titleFa = "بسته نجوم و فضا",
            descriptionFa = "سیاره‌های منظومه شمسی، ستاره‌های نوترونی، تلسکوپ‌های رادیویی و کاوشگر ویجر",
            packVersion = 1,
            categoryId = FactlandCategories.SPACE_ASTRONOMY,
            factCount = 4,
            sourceSummary = "ناسا (NASA)، ESA و تلسکوپ جیمز وب",
            isBuiltIn = true,
            installedAt = installedAt,
        ),
        ContentPackEntity(
            id = "pack_human_body",
            titleFa = "بسته شگفتی‌های بدن انسان",
            descriptionFa = "مصرف انرژی مغز، سیستم پاک‌سازی خواب، قرنیه چشم و پزشکی ابوعلی سینا",
            packVersion = 1,
            categoryId = FactlandCategories.HUMAN_BODY,
            factCount = 4,
            sourceSummary = "دانشکده پزشکی هاروارد، منابع فیزیولوژی و قانون ابن‌سینا",
            isBuiltIn = true,
            installedAt = installedAt,
        ),
        ContentPackEntity(
            id = "pack_strange_creatures",
            titleFa = "بسته حیوانات عجیب",
            descriptionFa = "سه قلب هشت‌پا، مقاومت خرس آبی در فضا و بازگشت سلولی عروس دریایی",
            packVersion = 1,
            categoryId = FactlandCategories.STRANGE_CREATURES,
            factCount = 3,
            sourceSummary = "نشنال جئوگرافیک و زیست‌شناسی دریایی",
            isBuiltIn = true,
            installedAt = installedAt,
        ),
        ContentPackEntity(
            id = "pack_nature_wonders",
            titleFa = "بسته شگفتی‌های طبیعت",
            descriptionFa = "دمای استثنایی بیابان لوت، گنبدهای نمکی ایران و آذرخش کاتاتومبو",
            packVersion = 1,
            categoryId = FactlandCategories.NATURE_WONDERS,
            factCount = 3,
            sourceSummary = "ناسا (MODIS)، یونسکو و زمین‌شناسی",
            isBuiltIn = true,
            installedAt = installedAt,
        ),
        ContentPackEntity(
            id = "pack_science_physics",
            titleFa = "بسته علم و فیزیک",
            descriptionFa = "اتساع زمان نسبیت، آزمایش دو شکاف کوانتومی، نقطه سه‌گانه آب و اپتیک ابن هیثم",
            packVersion = 1,
            categoryId = FactlandCategories.WEIRD_PHYSICS,
            factCount = 6,
            sourceSummary = "فیزیک مدرن، CERN و تاریخ علم",
            isBuiltIn = true,
            installedAt = installedAt,
        ),
        ContentPackEntity(
            id = "pack_historical_places",
            titleFa = "بسته مکان‌های تاریخی و مرموز",
            descriptionFa = "قنات، بادگیر یزد، سازه‌های آبی شوشتر، چغازنبیل، خطوط ناسکا و دروازه",
            packVersion = 1,
            categoryId = FactlandCategories.MYSTERIOUS_PLACES,
            factCount = 5,
            sourceSummary = "یونسکو و باستان‌شناسی بین‌المللی",
            isBuiltIn = true,
            installedAt = installedAt,
        ),
    )

    val sampleJsonTemplate: String = """
{
  "packId": "custom_persian_wonders_v1",
  "titleFa": "بسته دانستنی‌های علمی منتخب",
  "descriptionFa": "بسته نمونه برای افزودن آفلاین به کتابخانه فکت‌لند",
  "packVersion": 1,
  "defaultCategoryId": "inventions_discoveries",
  "sourceSummary": "دانشنامه علمی و تاریخی",
  "facts": [
    {
      "id": "custom_astrolabe_01",
      "title": "اسطرلاب؛ کامپیوتر آنالوگ آسمان‌شناسان ایرانی",
      "shortSummary": "دانشمندان ایرانی با اسطرلاب‌های برنجی زمان طلوع، جهت قبله، ارتفاع ستارگان و ساعت محلی را بدون برق محاسبه می‌کردند.",
      "fullText": "اسطرلاب یکی از دقیق‌ترین ابزارهای علمی جهان باستان و قرون میانه بود که در دوره تمدن ایرانی-اسلامی به اوج ظرافت ریاضی رسید.\n\nصفحات قابل تعویض اسطرلاب برای عرض‌های جغرافیایی مختلف ساخته می‌شد و با چرخاندن شبکه ستاره‌ای آن، منجم می‌توانست وضعیت آسمان را در هر ساعت از شبانه‌روز شبیه‌سازی کند.",
      "whyInteresting": "مریم اسطرلابی و منجمان سده چهارم هجری اسطرلاب‌هایی طراحی کردند که ده‌ها محاسبه نجومی را در یک صفحه فلزی جای می‌داد.",
      "additionalInfo": "برخی اسطرلاب‌های ساخت اصفهان در موزه‌های معتبر جهان نگهداری می‌شوند.",
      "categoryId": "iranian_engineering",
      "sourceName": "موزه تاریخ علم آکسفورد و دانشنامه ایرانیکا",
      "historicalPeriod": "سده چهارم تا دهم هجری",
      "keywords": ["اسطرلاب", "نجوم ایرانی", "ابزار علمی"],
      "contentType": "HISTORICAL",
      "verificationStatus": "CONFIRMED_FACT",
      "isIranPick": true
    }
  ]
}
    """.trimIndent()
}
