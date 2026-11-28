package com.example.data

import com.example.model.CmykColor
import com.example.model.ColorFamily
import com.example.model.PantoneSeries
import com.example.model.PantoneSwatch
import com.example.model.RgbColor

object PantoneCatalog {

    private fun swatch(
        code: String,
        shortCode: String,
        nameEn: String,
        nameRu: String,
        series: PantoneSeries,
        family: ColorFamily,
        hex: String,
        c: Int,
        m: Int,
        y: Int,
        k: Int,
        descriptionRu: String,
    ): PantoneSwatch {
        val rgb = ColorMath.parseHex(hex) ?: RgbColor(0, 0, 0)
        val normalizedHex = ColorMath.rgbToHex(rgb)
        val id = shortCode.replace(" ", "_").uppercase()
        return PantoneSwatch(
            id = id,
            code = code,
            shortCode = shortCode,
            nameEn = nameEn,
            nameRu = nameRu,
            series = series,
            family = family,
            hex = normalizedHex,
            rgb = rgb,
            cmykCoated = CmykColor(c, m, y, k),
            descriptionRu = descriptionRu,
        )
    }

    val allSwatches: List<PantoneSwatch> = listOf(
        // --- REDS ---
        swatch("PANTONE 185 C", "185 C", "Bright Red", "Яркий красный", PantoneSeries.COATED, ColorFamily.RED, "#E4002B", 0, 93, 79, 0, "Классический сигнальный красный для акцентов и логотипов"),
        swatch("PANTONE 186 C", "186 C", "Crimson Flag", "Карминно-красный", PantoneSeries.COATED, ColorFamily.RED, "#C8102E", 2, 100, 85, 6, "Насыщенный глубокий красный — стандарт полиграфии и флагов"),
        swatch("PANTONE 1795 C", "1795 C", "Flame Scarlet", "Алый пламенный", PantoneSeries.COATED, ColorFamily.RED, "#D22630", 0, 94, 86, 0, "Тёплый алый оттенок с высокой заметностью на белом"),
        swatch("PANTONE 485 C", "485 C", "Vermilion Red", "Киноварь", PantoneSeries.COATED, ColorFamily.RED, "#DA291C", 0, 95, 100, 0, "Плотный тёплый красный без синего подтона"),
        swatch("PANTONE 199 C", "199 C", "Ruby Red", "Рубиновый", PantoneSeries.COATED, ColorFamily.RED, "#D50032", 0, 100, 72, 0, "Холодный рубиново-красный для премиальной упаковки"),
        swatch("PANTONE 200 C", "200 C", "Deep Crimson", "Глубокий кармин", PantoneSeries.COATED, ColorFamily.RED, "#BA0C2F", 3, 100, 70, 12, "Благородный винно-красный оттенок"),
        swatch("PANTONE 202 C", "202 C", "Burgundy Wine", "Бордовый", PantoneSeries.COATED, ColorFamily.RED, "#862633", 8, 92, 62, 42, "Строгий бордо для редакционного дизайна и винных этикеток"),
        swatch("PANTONE 7621 C", "7621 C", "Terracotta Red", "Терракотово-красный", PantoneSeries.COATED, ColorFamily.RED, "#AB2328", 12, 95, 86, 18, "Приглушённый тёплый красный для крафтовой полиграфии"),
        swatch("PANTONE 032 C", "032 C", "Red 032", "Красный 032", PantoneSeries.COATED, ColorFamily.RED, "#EF3340", 0, 88, 75, 0, "Базовый чистый красный из палитры Formula Guide"),
        swatch("PANTONE Warm Red C", "Warm Red C", "Warm Red", "Тёплый красный", PantoneSeries.COATED, ColorFamily.RED, "#F9423A", 0, 83, 80, 0, "Свежий тёплый кораллово-красный пигмент"),
        swatch("PANTONE Rubine Red C", "Rubine Red C", "Rubine Red", "Рубиновый базовый", PantoneSeries.COATED, ColorFamily.RED, "#CE0058", 0, 100, 38, 3, "Интенсивный пурпурно-рубиновый базовый пигмент"),
        swatch("PANTONE 19-1664 TCX", "19-1664", "True Red", "Истинный красный", PantoneSeries.COATED, ColorFamily.RED, "#BF1932", 14, 98, 76, 4, "Сбалансированный брендовый красный"),

        // --- ORANGES & CORALS ---
        swatch("PANTONE 021 C", "021 C", "Orange 021", "Оранжевый 021", PantoneSeries.COATED, ColorFamily.ORANGE, "#FE5000", 0, 72, 100, 0, "Эталонный яркий промышленный оранжевый"),
        swatch("PANTONE 165 C", "165 C", "Tangerine", "Мандариновый", PantoneSeries.COATED, ColorFamily.ORANGE, "#FF671F", 0, 70, 95, 0, "Энергичный цитрусовый оттенок для UI-акцентов"),
        swatch("PANTONE 1655 C", "1655 C", "Signal Orange", "Сигнальный оранжевый", PantoneSeries.COATED, ColorFamily.ORANGE, "#FC4C02", 0, 77, 100, 0, "Максимально насыщенный красно-оранжевый"),
        swatch("PANTONE 172 C", "172 C", "Flame Orange", "Пламенно-оранжевый", PantoneSeries.COATED, ColorFamily.ORANGE, "#FA4616", 0, 80, 96, 0, "Яркий огненный акцент с красным подтоном"),
        swatch("PANTONE 1585 C", "1585 C", "Amber Blaze", "Янтарный огонь", PantoneSeries.COATED, ColorFamily.ORANGE, "#FF6A13", 0, 66, 98, 0, "Светящийся тёплый оранжевый для спортивных брендов"),
        swatch("PANTONE 1505 C", "1505 C", "Marigold Orange", "Календула", PantoneSeries.COATED, ColorFamily.ORANGE, "#FF6900", 0, 64, 100, 0, "Солнечный чистый оранжевый без примеси чёрного"),
        swatch("PANTONE 1375 C", "1375 C", "Saffron Gold", "Шафрановый", PantoneSeries.COATED, ColorFamily.ORANGE, "#FF9E1B", 0, 42, 95, 0, "Тёплый золотисто-оранжевый"),
        swatch("PANTONE 16-1546 C", "16-1546", "Living Coral", "Живой коралл", PantoneSeries.COATED, ColorFamily.ORANGE, "#FF6F61", 0, 68, 61, 0, "Цвет года 2019 — мягкий жизнерадостный коралловый"),
        swatch("PANTONE 13-1023 C", "13-1023", "Peach Fuzz", "Персиковый пух", PantoneSeries.COATED, ColorFamily.ORANGE, "#FFBE98", 0, 31, 41, 0, "Цвет года 2024 — бархатистый нежный персик"),
        swatch("PANTONE 1665 C", "1665 C", "Copper Rust", "Медная ржавчина", PantoneSeries.COATED, ColorFamily.ORANGE, "#DC4405", 0, 79, 100, 5, "Глубокий жжёный оранжевый"),

        // --- YELLOWS & GOLDS ---
        swatch("PANTONE Yellow C", "Yellow C", "Process Yellow", "Жёлтый базовый", PantoneSeries.COATED, ColorFamily.YELLOW, "#FEDD00", 0, 4, 96, 0, "Чистый базовый жёлтый для смешения триадных красок"),
        swatch("PANTONE 102 C", "102 C", "Lemon Electric", "Лимонный яркий", PantoneSeries.COATED, ColorFamily.YELLOW, "#FCE300", 1, 2, 98, 0, "Кислотно-чистый лимонно-жёлтый с холодным свечением"),
        swatch("PANTONE 109 C", "109 C", "Canary Yellow", "Канареечный", PantoneSeries.COATED, ColorFamily.YELLOW, "#FFD100", 0, 12, 100, 0, "Тёплый насыщенный жёлтый для плакатов и маркировки"),
        swatch("PANTONE 116 C", "116 C", "Solar Yellow", "Солнечный жёлтый", PantoneSeries.COATED, ColorFamily.YELLOW, "#FFCD00", 0, 16, 100, 0, "Один из самых популярных корпоративных жёлтых оттенков"),
        swatch("PANTONE 123 C", "123 C", "Honey Gold", "Медовое золото", PantoneSeries.COATED, ColorFamily.YELLOW, "#FFC72C", 0, 21, 90, 0, "Тёплый золотисто-жёлтый для дружелюбных интерфейсов"),
        swatch("PANTONE 1235 C", "1235 C", "Warm Amber", "Тёплый янтарь", PantoneSeries.COATED, ColorFamily.YELLOW, "#FFB81C", 0, 29, 96, 0, "Сочный горчично-золотой"),
        swatch("PANTONE 130 C", "130 C", "Marigold", "Бархатцы", PantoneSeries.COATED, ColorFamily.YELLOW, "#F2A900", 0, 34, 100, 0, "Плотное жёлтое золото с отличной читаемостью"),
        swatch("PANTONE 7548 C", "7548 C", "Sunburst", "Солнечный луч", PantoneSeries.COATED, ColorFamily.YELLOW, "#FFC600", 0, 22, 100, 0, "Универсальный жёлтый для упаковки продуктов"),
        swatch("PANTONE 7408 C", "7408 C", "Ochre Gold", "Охра золотая", PantoneSeries.COATED, ColorFamily.YELLOW, "#F0B323", 2, 32, 95, 0, "Благородная тёплая охра"),
        swatch("PANTONE 13-0647 C", "13-0647", "Illuminating", "Озаряющий жёлтый", PantoneSeries.COATED, ColorFamily.YELLOW, "#F5DF4D", 4, 6, 80, 0, "Цвет года 2021 — мягкий оптимистичный жёлтый"),

        // --- GREENS ---
        swatch("PANTONE 347 C", "347 C", "Kelly Green", "Изумрудно-зелёный", PantoneSeries.COATED, ColorFamily.GREEN, "#009A44", 88, 0, 88, 0, "Классический сбалансированный зелёный для эко-брендов"),
        swatch("PANTONE 348 C", "348 C", "Forest Pine", "Хвойный зелёный", PantoneSeries.COATED, ColorFamily.GREEN, "#00843D", 94, 0, 93, 10, "Глубокий надёжный зелёный для финтеха и упаковки"),
        swatch("PANTONE 354 C", "354 C", "Vibrant Green", "Сочный зелёный", PantoneSeries.COATED, ColorFamily.GREEN, "#00B140", 81, 0, 92, 0, "Яркий свежий зелёный для статусов успеха в UI"),
        swatch("PANTONE 355 C", "355 C", "Grass Green", "Травяной", PantoneSeries.COATED, ColorFamily.GREEN, "#009639", 87, 0, 95, 0, "Естественный зелёный оттенок свежей листвы"),
        swatch("PANTONE 361 C", "361 C", "Apple Green", "Яблочный зелёный", PantoneSeries.COATED, ColorFamily.GREEN, "#43B02A", 72, 0, 96, 0, "Дружелюбный яркий салатово-зелёный"),
        swatch("PANTONE 368 C", "368 C", "Lime Leaf", "Лаймовый лист", PantoneSeries.COATED, ColorFamily.GREEN, "#78BE20", 57, 0, 100, 0, "Энергичный лаймовый для современной графики"),
        swatch("PANTONE 375 C", "375 C", "Spring Lime", "Весенний лайм", PantoneSeries.COATED, ColorFamily.GREEN, "#97D700", 42, 0, 100, 0, "Светлый кислотно-салатовый акцент"),
        swatch("PANTONE 340 C", "340 C", "Emerald", "Изумруд", PantoneSeries.COATED, ColorFamily.GREEN, "#00965E", 88, 0, 68, 0, "Холодный изумрудный с благородным голубым подтоном"),
        swatch("PANTONE 5535 C", "5535 C", "British Racing", "Тёмный малахит", PantoneSeries.COATED, ColorFamily.GREEN, "#1B362C", 82, 40, 74, 58, "Глубокий тёмно-зелёный для люксовой упаковки"),
        swatch("PANTONE 562 C", "562 C", "Sage Spruce", "Хвойно-бирюзовый", PantoneSeries.COATED, ColorFamily.GREEN, "#00685E", 92, 24, 62, 28, "Сдержанный глубокий сине-зелёный"),
        swatch("PANTONE 7481 C", "7481 C", "Meadow Green", "Луговой", PantoneSeries.COATED, ColorFamily.GREEN, "#00B74F", 78, 0, 82, 0, "Чистый весенний зелёный для диджитал-брендов"),
        swatch("PANTONE 15-0343 C", "15-0343", "Greenery", "Свежая зелень", PantoneSeries.COATED, ColorFamily.GREEN, "#88B04B", 49, 8, 84, 0, "Цвет года 2017 — природный тёплый зелёный"),

        // --- CYAN & TEAL ---
        swatch("PANTONE 3272 C", "3272 C", "Tropical Teal", "Тропический тил", PantoneSeries.COATED, ColorFamily.CYAN_TEAL, "#00A398", 85, 0, 48, 0, "Свежий морской бирюзовый для интерфейсов и медицины"),
        swatch("PANTONE 3262 C", "3262 C", "Aqua Mint", "Аква-мята", PantoneSeries.COATED, ColorFamily.CYAN_TEAL, "#00BFB3", 78, 0, 40, 0, "Яркий мятно-бирюзовый акцент"),
        swatch("PANTONE 320 C", "320 C", "Ocean Teal", "Океанский бирюзовый", PantoneSeries.COATED, ColorFamily.CYAN_TEAL, "#009CA6", 91, 4, 34, 0, "Глубокий чистый бирюзовый для технологических брендов"),
        swatch("PANTONE 3125 C", "3125 C", "Lagoon Cyan", "Голубая лагуна", PantoneSeries.COATED, ColorFamily.CYAN_TEAL, "#00AEC7", 82, 0, 20, 0, "Светящийся цианово-бирюзовый"),
        swatch("PANTONE 339 C", "339 C", "Seafoam Mint", "Морская мята", PantoneSeries.COATED, ColorFamily.CYAN_TEAL, "#00B388", 80, 0, 58, 0, "Сбалансированный мятно-зелёный"),
        swatch("PANTONE 3385 C", "3385 C", "Mint Breeze", "Мятный бриз", PantoneSeries.COATED, ColorFamily.CYAN_TEAL, "#3CD5AF", 62, 0, 42, 0, "Светлый освежающий мятный оттенок"),
        swatch("PANTONE 311 C", "311 C", "Clear Cyan", "Чистый циан", PantoneSeries.COATED, ColorFamily.CYAN_TEAL, "#00C1D5", 74, 0, 14, 0, "Чистый небесно-бирюзовый для инфографики"),
        swatch("PANTONE 3292 C", "3292 C", "Deep Petrol", "Глубокий петроль", PantoneSeries.COATED, ColorFamily.CYAN_TEAL, "#004F59", 97, 38, 46, 44, "Тёмный насыщенный петроль для деловых презентаций"),

        // --- BLUES & NAVIES ---
        swatch("PANTONE Process Blue C", "Process Blue C", "Process Blue", "Триадный голубой", PantoneSeries.COATED, ColorFamily.BLUE, "#0085CA", 100, 14, 0, 0, "Эталонный полиграфический голубой высокой чистоты"),
        swatch("PANTONE Reflex Blue C", "Reflex Blue C", "Reflex Blue", "Рефлексный синий", PantoneSeries.COATED, ColorFamily.BLUE, "#001489", 100, 88, 0, 5, "Культовый ультрамариново-синий, лидер корпоративного дизайна"),
        swatch("PANTONE 286 C", "286 C", "Royal Blue", "Королевский синий", PantoneSeries.COATED, ColorFamily.BLUE, "#0033A0", 100, 75, 0, 0, "Классический насыщенный синий для логотипов и банков"),
        swatch("PANTONE 285 C", "285 C", "Azure Blue", "Лазурный синий", PantoneSeries.COATED, ColorFamily.BLUE, "#0072CE", 92, 44, 0, 0, "Яркий универсальный синий для UI-кнопок и ссылок"),
        swatch("PANTONE 287 C", "287 C", "Cobalt Navy", "Кобальтово-синий", PantoneSeries.COATED, ColorFamily.BLUE, "#003087", 100, 76, 6, 12, "Строгий тёмный кобальт"),
        swatch("PANTONE 289 C", "289 C", "Midnight Navy", "Полуночный синий", PantoneSeries.COATED, ColorFamily.BLUE, "#0C2340", 100, 78, 30, 62, "Глубокий тёмно-синий для фонов и строгих шрифтов"),
        swatch("PANTONE 293 C", "293 C", "Electric Cobalt", "Электрик кобальт", PantoneSeries.COATED, ColorFamily.BLUE, "#003DA5", 100, 68, 0, 2, "Чистый яркий кобальт с высокой контрастностью"),
        swatch("PANTONE 299 C", "299 C", "Sky Cerulean", "Небесно-голубой", PantoneSeries.COATED, ColorFamily.BLUE, "#00A3E0", 86, 12, 0, 0, "Лёгкий открытый голубой для цифровых продуктов"),
        swatch("PANTONE 300 C", "300 C", "Ocean Blue", "Морской синий", PantoneSeries.COATED, ColorFamily.BLUE, "#005EB8", 99, 51, 0, 0, "Сбалансированный синий с отличным переводом в CMYK"),
        swatch("PANTONE 306 C", "306 C", "Cyan Sky", "Яркий небесный", PantoneSeries.COATED, ColorFamily.BLUE, "#00B5E2", 79, 0, 5, 0, "Свежий светло-голубой для иллюстраций"),
        swatch("PANTONE 2728 C", "2728 C", "Ultramarine", "Ультрамарин", PantoneSeries.COATED, ColorFamily.BLUE, "#0047BB", 98, 69, 0, 0, "Интенсивный диджитал-синий с фиолетовым оттенком"),
        swatch("PANTONE 279 C", "279 C", "Cornflower", "Васильковый", PantoneSeries.COATED, ColorFamily.BLUE, "#418FDE", 70, 32, 0, 0, "Мягкий васильково-голубой"),
        swatch("PANTONE 540 C", "540 C", "Deep Marine", "Тёмный марин", PantoneSeries.COATED, ColorFamily.BLUE, "#003057", 100, 66, 22, 54, "Архитектурный тёмно-синий для премиальной полиграфии"),
        swatch("PANTONE 7687 C", "7687 C", "Corporate Blue", "Деловой синий", PantoneSeries.COATED, ColorFamily.BLUE, "#1D428A", 100, 74, 8, 12, "Спокойный уверенный корпоративный синий"),
        swatch("PANTONE 19-4052 C", "19-4052", "Classic Blue", "Классический синий", PantoneSeries.COATED, ColorFamily.BLUE, "#0F4C81", 100, 66, 16, 24, "Цвет года 2020 — вневременной глубокий синий"),

        // --- PURPLES & VIOLETS ---
        swatch("PANTONE Violet C", "Violet C", "Pure Violet", "Фиолетовый базовый", PantoneSeries.COATED, ColorFamily.PURPLE, "#440099", 88, 98, 0, 0, "Насыщенный базовый фиолетовый для сложных градиентов"),
        swatch("PANTONE 2685 C", "2685 C", "Royal Purple", "Королевский пурпур", PantoneSeries.COATED, ColorFamily.PURPLE, "#330072", 95, 100, 0, 22, "Глубокий царственный фиолетовый"),
        swatch("PANTONE 267 C", "267 C", "Imperial Violet", "Имперский фиолетовый", PantoneSeries.COATED, ColorFamily.PURPLE, "#5F259F", 80, 96, 0, 0, "Яркий выразительный фиолетовый"),
        swatch("PANTONE 266 C", "266 C", "Amethyst", "Аметистовый", PantoneSeries.COATED, ColorFamily.PURPLE, "#753BBD", 68, 84, 0, 0, "Чистый современный аметист для креативных брендов"),
        swatch("PANTONE 2607 C", "2607 C", "Plum Velvet", "Сливовый бархат", PantoneSeries.COATED, ColorFamily.PURPLE, "#500778", 80, 100, 0, 20, "Богатый тёмно-сливовый оттенок"),
        swatch("PANTONE 2592 C", "2592 C", "Orchid Purple", "Фиолетовая орхидея", PantoneSeries.COATED, ColorFamily.PURPLE, "#9B26B6", 46, 90, 0, 0, "Тёплый сиренево-пурпурный"),
        swatch("PANTONE 253 C", "253 C", "Bright Lilac", "Яркая сирень", PantoneSeries.COATED, ColorFamily.PURPLE, "#AF1685", 34, 98, 0, 0, "Сочный красно-фиолетовый"),
        swatch("PANTONE 2096 C", "2096 C", "Ultra Violet", "Ультрафиолет", PantoneSeries.COATED, ColorFamily.PURPLE, "#5F4B8B", 72, 76, 6, 4, "Цвет года 2018 — мистический глубокий ультрафиолет"),
        swatch("PANTONE 17-3938 C", "17-3938", "Very Peri", "Барвинок (Very Peri)", PantoneSeries.COATED, ColorFamily.PURPLE, "#6667AB", 68, 62, 0, 0, "Цвет года 2022 — гибрид синего и фиолетово-красного"),
        swatch("PANTONE 527 C", "527 C", "Iris Indigo", "Ирисовый индиго", PantoneSeries.COATED, ColorFamily.PURPLE, "#702F8A", 66, 92, 0, 8, "Сбалансированный индиго-фиолетовый"),

        // --- PINKS & MAGENTAS ---
        swatch("PANTONE Rhodamine Red C", "Rhodamine C", "Rhodamine Red", "Родамин пурпурный", PantoneSeries.COATED, ColorFamily.PINK, "#E10098", 2, 98, 0, 0, "Ультраяркий неоново-розовый базовый пигмент"),
        swatch("PANTONE 219 C", "219 C", "Bubblegum Pink", "Ярко-розовый", PantoneSeries.COATED, ColorFamily.PINK, "#DA1884", 4, 96, 12, 0, "Культовый насыщенный розовый для моды и дизайна"),
        swatch("PANTONE 226 C", "226 C", "Hot Magenta", "Жгучая маджента", PantoneSeries.COATED, ColorFamily.PINK, "#D0006F", 4, 100, 18, 0, "Мощный акцентный розовый для постеров"),
        swatch("PANTONE 213 C", "213 C", "Raspberry Pink", "Малиновый", PantoneSeries.COATED, ColorFamily.PINK, "#E31C79", 0, 94, 24, 0, "Свежий малиново-розовый оттенок"),
        swatch("PANTONE 2395 C", "2395 C", "Fuchsia Pop", "Фуксия поп", PantoneSeries.COATED, ColorFamily.PINK, "#C800A1", 20, 98, 0, 0, "Смелая фуксия для цифровой графики"),
        swatch("PANTONE 1905 C", "1905 C", "Blush Rose", "Нежная роза", PantoneSeries.COATED, ColorFamily.PINK, "#F49AC1", 0, 48, 8, 0, "Мягкий пастельно-розовый для косметических брендов"),
        swatch("PANTONE 701 C", "701 C", "Dusty Rose", "Пыльная роза", PantoneSeries.COATED, ColorFamily.PINK, "#E56D85", 4, 68, 28, 0, "Элегантный приглушённый розовый"),
        swatch("PANTONE 18-1750 C", "18-1750", "Viva Magenta", "Вива Маджента", PantoneSeries.COATED, ColorFamily.PINK, "#BB2649", 12, 92, 54, 4, "Цвет года 2023 — вибрирующий карминово-малиновый"),
        swatch("PANTONE 698 C", "698 C", "Rose Quartz", "Розовый кварц", PantoneSeries.COATED, ColorFamily.PINK, "#F7CED7", 0, 22, 8, 0, "Деликатный пудрово-розовый для люксовой упаковки"),

        // --- NEUTRALS, BROWNS, GRAYS & BLACKS ---
        swatch("PANTONE 469 C", "469 C", "Espresso Brown", "Эспрессо", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#693F23", 28, 66, 86, 52, "Тёплый кофейно-шоколадный оттенок"),
        swatch("PANTONE 476 C", "476 C", "Dark Roast", "Тёмный шоколад", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#4E3629", 40, 64, 72, 62, "Глубокий древесно-шоколадный для крафт-упаковки"),
        swatch("PANTONE 7504 C", "7504 C", "Sandstone", "Песчаник", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#9B8772", 22, 32, 46, 18, "Универсальный тёплый бежево-коричневый"),
        swatch("PANTONE 7527 C", "7527 C", "Warm Chalk", "Тёплый мел", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#D6D2C4", 8, 8, 16, 4, "Чистый светлый фон цвета дизайнерской бумаги"),
        swatch("PANTONE 17-1230 C", "17-1230", "Mocha Mousse", "Мокко Мусс", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#A47864", 26, 48, 54, 14, "Цвет года 2025 — тёплый шоколадно-кофейный мусс"),
        swatch("PANTONE Warm Gray 1 C", "Warm Gray 1 C", "Warm Gray 1", "Тёплый серый 1", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#D7D2CB", 8, 9, 13, 6, "Светлейший тёплый серый для фонов"),
        swatch("PANTONE Warm Gray 5 C", "Warm Gray 5 C", "Warm Gray 5", "Тёплый серый 5", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#ACA39A", 20, 24, 29, 16, "Сбалансированный тёплый нейтральный серый"),
        swatch("PANTONE Warm Gray 9 C", "Warm Gray 9 C", "Warm Gray 9", "Тёплый серый 9", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#83786F", 34, 40, 46, 36, "Тёмный тёплый графит"),
        swatch("PANTONE Cool Gray 1 C", "Cool Gray 1 C", "Cool Gray 1", "Холодный серый 1", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#D9D9D6", 12, 8, 9, 3, "Лёгкий технический серый для сеток и разделителей"),
        swatch("PANTONE Cool Gray 4 C", "Cool Gray 4 C", "Cool Gray 4", "Холодный серый 4", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#BBBCBC", 20, 14, 14, 12, "Стандартный полиграфический серый средней светлоты"),
        swatch("PANTONE Cool Gray 8 C", "Cool Gray 8 C", "Cool Gray 8", "Холодный серый 8", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#888B8D", 32, 24, 22, 34, "Серебристо-стальной нейтральный для вторичного текста"),
        swatch("PANTONE Cool Gray 11 C", "Cool Gray 11 C", "Cool Gray 11", "Холодный серый 11", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#53565A", 48, 38, 34, 62, "Глубокий угольный серый, мягче чистого чёрного"),
        swatch("PANTONE 432 C", "432 C", "Slate Charcoal", "Сланцевый антрацит", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#333F48", 68, 48, 38, 66, "Холодный сине-серый антрацит для тёмных тем"),
        swatch("PANTONE Black 6 C", "Black 6 C", "Rich Black 6", "Глубокий чёрный 6", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#101820", 86, 68, 52, 92, "Составной глубокий чёрный с холодным благородным оттенком"),
        swatch("PANTONE Black C", "Black C", "Process Black", "Чёрный базовый", PantoneSeries.COATED, ColorFamily.NEUTRAL, "#2D2926", 54, 52, 54, 88, "Нейтральный типографский чёрный Pantone"),

        // --- UNCOATED (U) ---
        swatch("PANTONE 186 U", "186 U", "Crimson Uncoated", "Кармин (немелов.)", PantoneSeries.UNCOATED, ColorFamily.RED, "#CE364B", 4, 92, 74, 4, "Версия 186 для офсетной бумаги с мягкой фактурой"),
        swatch("PANTONE 021 U", "021 U", "Orange 021 Uncoated", "Оранжевый 021 (немелов.)", PantoneSeries.UNCOATED, ColorFamily.ORANGE, "#FA6B39", 0, 68, 88, 0, "Тёплый матовый оранжевый на немелованной бумаге"),
        swatch("PANTONE 116 U", "116 U", "Solar Yellow Uncoated", "Солнечный (немелов.)", PantoneSeries.UNCOATED, ColorFamily.YELLOW, "#F5CE3A", 0, 14, 88, 0, "Мягкий жёлтый для бланков и визиток на дизайнерском картоне"),
        swatch("PANTONE 347 U", "347 U", "Kelly Green Uncoated", "Зелёный 347 (немелов.)", PantoneSeries.UNCOATED, ColorFamily.GREEN, "#319B62", 78, 8, 76, 0, "Спокойный зелёный для эколистовок"),
        swatch("PANTONE 320 U", "320 U", "Ocean Teal Uncoated", "Бирюзовый 320 (немелов.)", PantoneSeries.UNCOATED, ColorFamily.CYAN_TEAL, "#2F9BA3", 80, 12, 32, 0, "Мягкий бирюзовый для фирменных бланков"),
        swatch("PANTONE 286 U", "286 U", "Royal Blue Uncoated", "Синий 286 (немелов.)", PantoneSeries.UNCOATED, ColorFamily.BLUE, "#33549F", 94, 68, 4, 2, "Классический синий на офсетной бумаге"),
        swatch("PANTONE 300 U", "300 U", "Ocean Blue Uncoated", "Синий 300 (немелов.)", PantoneSeries.UNCOATED, ColorFamily.BLUE, "#2C6BB3", 88, 46, 2, 0, "Чистый синий для бланков и конвертов"),
        swatch("PANTONE 268 U", "268 U", "Purple 268 Uncoated", "Фиолетовый 268 (немелов.)", PantoneSeries.UNCOATED, ColorFamily.PURPLE, "#6D4B8C", 68, 76, 8, 4, "Приглушённый фиолетовый на матовой бумаге"),
        swatch("PANTONE Cool Gray 7 U", "Cool Gray 7 U", "Cool Gray 7 Uncoated", "Холодный серый 7 (немелов.)", PantoneSeries.UNCOATED, ColorFamily.NEUTRAL, "#9A9D9E", 26, 20, 20, 24, "Нейтральный серый для типографского текста"),
        swatch("PANTONE Warm Gray 5 U", "Warm Gray 5 U", "Warm Gray 5 Uncoated", "Тёплый серый 5 (немелов.)", PantoneSeries.UNCOATED, ColorFamily.NEUTRAL, "#B0A8A0", 18, 22, 26, 14, "Тёплый бумажный серый оттенок"),

        // --- PASTELS ---
        swatch("PANTONE 9043 C", "9043 C", "Vanilla Cream", "Ванильный крем", PantoneSeries.PASTELS, ColorFamily.YELLOW, "#F5EEDB", 2, 4, 14, 0, "Нежный сливочный оттенок для фонов и свадебной полиграфии"),
        swatch("PANTONE 9120 C", "9120 C", "Blush Peach", "Персиковая пастель", PantoneSeries.PASTELS, ColorFamily.ORANGE, "#F9D6C8", 0, 18, 18, 0, "Мягкий пастельный персик"),
        swatch("PANTONE 9183 C", "9183 C", "Cotton Candy", "Сахарная вата", PantoneSeries.PASTELS, ColorFamily.PINK, "#F4D0DC", 2, 22, 6, 0, "Воздушный светло-розовый оттенок"),
        swatch("PANTONE 9240 C", "9240 C", "Lavender Mist", "Лавандовая дымка", PantoneSeries.PASTELS, ColorFamily.PURPLE, "#DDD4EC", 14, 18, 0, 0, "Прохладная светлая лаванда"),
        swatch("PANTONE 9360 C", "9360 C", "Glacier Blue", "Ледниковый голубой", PantoneSeries.PASTELS, ColorFamily.BLUE, "#CDE3EE", 20, 4, 2, 0, "Чистый ледяной голубой для минималистичных интерфейсов"),
        swatch("PANTONE 9420 C", "9420 C", "Ice Mint", "Ледяная мята", PantoneSeries.PASTELS, ColorFamily.CYAN_TEAL, "#CCEAE2", 22, 0, 12, 0, "Свежий пастельный мятный"),
        swatch("PANTONE 7457 C", "7457 C", "Powder Blue", "Пудровый голубой", PantoneSeries.PASTELS, ColorFamily.BLUE, "#B9D9EB", 28, 6, 2, 0, "Мягкий небесный оттенок для детских и wellness-брендов"),
        swatch("PANTONE 7444 C", "7444 C", "Soft Lilac", "Мягкая сирень", PantoneSeries.PASTELS, ColorFamily.PURPLE, "#D9C8E4", 16, 24, 0, 0, "Спокойный пастельный сиреневый"),
        swatch("PANTONE 7485 C", "7485 C", "Pistachio Milk", "Фисташковое молоко", PantoneSeries.PASTELS, ColorFamily.GREEN, "#D2E8C8", 18, 0, 24, 0, "Нежный светло-зелёный для натуральной косметики"),

        // --- NEONS ---
        swatch("PANTONE 801 C", "801 C", "Neon Cyan", "Неоновый голубой", PantoneSeries.NEONS, ColorFamily.CYAN_TEAL, "#00A9E0", 85, 6, 0, 0, "Электрический флуоресцентный голубой для афиш"),
        swatch("PANTONE 802 C", "802 C", "Neon Green", "Неоновый зелёный", PantoneSeries.NEONS, ColorFamily.GREEN, "#44D62C", 68, 0, 96, 0, "Сверхъяркий кислотно-зелёный флуоресцент"),
        swatch("PANTONE 803 C", "803 C", "Neon Yellow", "Неоновый жёлтый", PantoneSeries.NEONS, ColorFamily.YELLOW, "#FFE900", 0, 2, 100, 0, "Флуоресцентный маркерно-жёлтый"),
        swatch("PANTONE 804 C", "804 C", "Neon Orange", "Неоновый оранжевый", PantoneSeries.NEONS, ColorFamily.ORANGE, "#FF8200", 0, 56, 100, 0, "Светящийся оранжевый для спортивной экипировки"),
        swatch("PANTONE 805 C", "805 C", "Neon Coral", "Неоновый коралл", PantoneSeries.NEONS, ColorFamily.ORANGE, "#FF5E5B", 0, 74, 62, 0, "Флуоресцентный красно-коралловый"),
        swatch("PANTONE 806 C", "806 C", "Neon Magenta", "Неоновый розовый", PantoneSeries.NEONS, ColorFamily.PINK, "#FF3EB5", 0, 82, 4, 0, "Кислотно-розовый флуоресцент для молодёжных брендов"),
        swatch("PANTONE 807 C", "807 C", "Neon Violet", "Неоновая орхидея", PantoneSeries.NEONS, ColorFamily.PURPLE, "#CC29A3", 24, 88, 0, 0, "Яркий неоново-пурпурный оттенок"),
        swatch("PANTONE 811 C", "811 C", "Neon Tangerine", "Неоновый мандарин", PantoneSeries.NEONS, ColorFamily.ORANGE, "#FF6D3A", 0, 66, 82, 0, "Энергичный светящийся мандариновый"),
        swatch("PANTONE 812 C", "812 C", "Neon Laser Pink", "Лазерный розовый", PantoneSeries.NEONS, ColorFamily.PINK, "#FF4E86", 0, 78, 28, 0, "Насыщенный лазерно-розовый для постеров и стикеров"),
        swatch("PANTONE 814 C", "814 C", "Neon Electric Purple", "Неоновый фиолетовый", PantoneSeries.NEONS, ColorFamily.PURPLE, "#8E44AD", 56, 78, 0, 0, "Яркий электрический фиолетовый"),
    )

    fun findById(id: String): PantoneSwatch? = allSwatches.firstOrNull { it.id == id }
}
