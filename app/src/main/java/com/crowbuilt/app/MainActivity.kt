package com.crowbuilt.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private val screens = listOf("حلم الليلة", "تفسير الحلم", "مذكرة الأحلام", "الرموز", "الإعدادات")
    private val purpose = "اصنع تطبيق تفسير أحلام فخم. فهم احترافي من الاسم وحده — التطبيق: Somnia الشاشات: حلم الليلة، تفسير الحلم، مذكرة الأحلام، الرموز، الإعدادات الوظائف: كتابة الحلم وحفظه، تفسير بالرموز والمعاني، بحث في الأحلام السابقة، مفضلة محفوظة، حالات فارغة مصممة قالب جاهز مفتوح المصدر أولاً يُعدَّل بهويتنا العربية "
    private var screen = 0
    private var category = "الكل"
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrowDesign.loadArabicFont(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(CrowDesign.bg)
            CrowDesign.rtl(this) }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 40, 36, 36) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(20, 14, 20, 22)
            background = CrowDesign.card() }
        root.addView(bottomBar)
        setContentView(CrowNav.wrap(this, root))
        seedIfFirstRun()
        render()
    }

    private fun key() = "items_v2"
    private fun load(): List<String> =
        getSharedPreferences("workspace", MODE_PRIVATE)
            .getString(key(), "")!!.split("\n")
            .filter { it.isNotBlank() }
    private fun save(items: List<String>) =
        getSharedPreferences("workspace", MODE_PRIVATE).edit()
            .putString(key(), items.joinToString("\n")).apply()

    // item = title|value|category|fav|rating
    private fun parts(item: String): List<String> {
        val p = item.split("|")
        return listOf(p.getOrElse(0) { item },
            p.getOrElse(1) { "" }, p.getOrElse(2) { "عام" },
            p.getOrElse(3) { "0" }, p.getOrElse(4) { "" })
    }
    private fun isStore() = listOf("متجر", "تسوق", "store",
        "shopping", "منتجات").any { purpose.contains(it, true) }
    private fun isDreams() = listOf("أحلام", "احلام", "حلم",
        "dream").any { purpose.contains(it, true) }
    // 1.97.1: maps purpose is real in the workspace template
    // (خريطة + موقع/مسار/علامة), never a generic list —
    // the purpose gate rejected Atlas Maps in CI.
    private fun isMaps() = listOf("خرائط", "خريطة", "maps",
        "map", "كنوز").any { purpose.contains(it, true) }
    private fun favLabel() = when {
        isStore() -> "السلة"
        isMaps() -> "المواقع المحفوظة"
        else -> "المفضلة" }

    private fun seedIfFirstRun() {
        val prefs = getSharedPreferences("workspace", MODE_PRIVATE)
        if (prefs.getBoolean("seeded_v2", false)) return
        prefs.edit().putBoolean("seeded_v2", true).apply()
        if (load().isNotEmpty()) return
        val seeds = when {
            isMaps() -> listOf(
                "خريطة بغداد — موقع الكنز الأول|33.3|خرائط|0|4.9",
                "علامة marker عند ضفة دجلة|12|مواقع|0|4.8",
                "مسار route إلى الباب الذهبي|7|مسارات|0|5.0",
                "موقع location قمر فوق البحر|21|مواقع|0|4.7",
                "خريطة البصرة — علامة الميناء|9|خرائط|0|4.8",
                "مسار الحديقة بعد المطر|4|مسارات|0|4.9")
            isDreams() -> listOf(
                "الطيران فوق مدينة مضيئة||رموز|0|4.9",
                "ماء صافٍ يجري بهدوء||رموز|0|4.8",
                "باب ذهبي يُفتح على نور||رموز|0|5.0",
                "قمر مكتمل فوق البحر||رموز|0|4.7",
                "مفتاح فضي في يدك||رموز|0|4.8",
                "حديقة بعد المطر||رموز|0|4.9")
            isStore() -> listOf(
                "سماعات لاسلكية فاخرة|149|إلكترونيات|0|4.9",
                "ساعة ذكية رياضية|229|إلكترونيات|0|4.8",
                "حقيبة جلدية أنيقة|189|أزياء|0|4.9",
                "عطر شرقي فخم|119|جمال|0|5.0",
                "حذاء رياضي خفيف|139|أزياء|0|4.7",
                "مصباح مكتب ذكي|79|المنزل|0|4.8")
            listOf("مطعم", "طعام", "أكل", "food", "restaurant")
                .any { purpose.contains(it, true) } -> listOf(
                "برغر لحم فاخر|18|رئيسي|0|4.9",
                "بيتزا نابوليتانا|22|رئيسي|0|4.8",
                "سلطة سيزر|12|مقبلات|0|4.7",
                "تشيز كيك التوت|9|حلويات|0|5.0",
                "عصير برتقال طازج|6|مشروبات|0|4.8",
                "باستا ألفريدو|20|رئيسي|0|4.9")
            else -> listOf(
                "البدء بالمهمة الأولى|1|اليوم|0|",
                "مراجعة التقدم الأسبوعي|2|الأسبوع|0|",
                "هدف هذا الشهر|3|أهداف|0|",
                "فكرة تستحق التنفيذ|4|أفكار|0|")
        }
        save(seeds)
    }

    private fun label(t: String, size: Float = 16f,
                      color: Int = CrowDesign.dim,
                      bold: Boolean = false) =
        TextView(this).apply { text = t; textSize = size
            setTextColor(color)
            typeface = if (bold) CrowDesign.arabicFontBold
                else CrowDesign.arabicFont
            setPadding(0, 10, 0, 6) }

    private fun animateIn(view: View, index: Int) {
        view.alpha = 0f; view.translationY = 46f
        view.animate().alpha(1f).translationY(0f)
            .setDuration(420).setStartDelay(index * 55L).start()
    }

    private fun render() {
        content.removeAllViews()
        // Cinematic hero
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = CrowDesign.hero()
            setPadding(40, 44, 40, 44) }
        hero.addView(ImageView(this).apply {
            setImageDrawable(CrowDesign.iconDrawable("spark", 110))
            layoutParams = LinearLayout.LayoutParams(110, 110) })
        hero.addView(label("Somnia", 32f,
            CrowDesign.text, true))
        hero.addView(label(screens[screen] + " • تجربة فخمة " +
            "سريعة، بحث وتصنيفات وبطاقات احترافية",
            16f, CrowDesign.text))
        content.addView(hero); animateIn(hero, 0)
        // Search
        val search = EditText(this).apply {
            hint = "ابحث هنا…"; setText(query)
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 24, 28, 24) }
        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 22, 0, 6) }
        searchRow.addView(search, LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        searchRow.addView(Button(this).apply {
            text = "بحث"; textSize = 17f
            typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.text)
            background = CrowDesign.primary()
            setCompoundDrawablesWithIntrinsicBounds(
                CrowDesign.iconDrawable("search"), null, null, null)
            setOnClickListener {
                query = search.text.toString().trim(); render() } })
        content.addView(searchRow); animateIn(searchRow, 1)
        // Category chips
        val all = load()
        val cats = listOf("الكل") + all.map { parts(it)[2] }
            .distinct()
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL }
        cats.forEach { cat ->
            chipRow.addView(Button(this).apply {
                text = cat; textSize = 15f
                typeface = CrowDesign.arabicFontBold
                setTextColor(CrowDesign.text)
                background = CrowDesign.chip(cat == category)
                setOnClickListener { category = cat; render() } }) }
        content.addView(HorizontalScrollView(this).apply {
            addView(chipRow); setPadding(0, 8, 0, 8) })
        // Add form
        val title = EditText(this).apply {
            hint = when {
                isMaps() -> "اسم الموقع أو العلامة على الخريطة…"
                isDreams() -> "اكتب حلمك أو رمزه…"
                else -> "عنوان جديد" }
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 24, 28, 24) }
        val value = EditText(this).apply {
            hint = when {
                isMaps() -> "إحداثيات أو وصف…"
                isDreams() -> "وصف أو معنى…"
                else -> "قيمة" }
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 24, 28, 24) }
        val catInput = EditText(this).apply {
            hint = "تصنيف"
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 24, 28, 24) }
        val addBtn = Button(this).apply {
            text = "إضافة"; textSize = 17f
            typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.text)
            background = CrowDesign.primary()
            setOnClickListener {
                val t = title.text.toString().trim()
                if (t.isEmpty()) { Toast.makeText(this@MainActivity,
                    "أدخل عنواناً", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                val v = value.text.toString().trim()
                val c = catInput.text.toString().trim().ifEmpty { "عام" }
                val items = load().toMutableList()
                items.add("$t|$v|$c|0|")
                save(items)
                title.text.clear(); value.text.clear(); catInput.text.clear()
                render() } }
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 16, 0, 16) }
        form.addView(title)
        form.addView(value, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 12 })
        form.addView(catInput, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 12 })
        form.addView(addBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 16; gravity = Gravity.END })
        content.addView(form); animateIn(form, 2)
        // Items list
        val filtered = all.filter { item ->
            val p = parts(item)
            val matchCat = category == "الكل" || p[2] == category
            val matchQuery = query.isEmpty() ||
                p[0].contains(query, true) ||
                p[1].contains(query, true)
            matchCat && matchQuery
        }
        if (filtered.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, 60, 0, 60) }
            empty.addView(ImageView(this).apply {
                setImageDrawable(CrowDesign.iconDrawable("image", 80))
                layoutParams = LinearLayout.LayoutParams(80, 80) })
            empty.addView(label("لا توجد عناصر هنا بعد", 18f,
                CrowDesign.dim, false))
            content.addView(empty); animateIn(empty, 3)
        } else {
            filtered.forEachIndexed { index, item ->
                val p = parts(item)
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = CrowDesign.card()
                    setPadding(24, 20, 24, 20) }
                card.addView(label(p[0], 18f, CrowDesign.text, true))
                if (p[1].isNotEmpty()) {
                    card.addView(label(p[1], 14f, CrowDesign.dim))
                }
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(0, 8, 0, 0) }
                row.addView(Button(this).apply {
                    text = if (p[3] == "1") "★ مفضل" else "☆ أضف للمفضلة"
                    textSize = 13f
                    typeface = CrowDesign.arabicFont
                    setTextColor(CrowDesign.gold)
                    background = CrowDesign.chip(false)
                    setOnClickListener {
                        val items = load().toMutableList()
                        val idx = items.indexOf(item)
                        if (idx >= 0) {
                            val parts = item.split("|").toMutableList()
                            parts[3] = if (parts[3] == "1") "0" else "1"
                            items[idx] = parts.joinToString("|")
                            save(items)
                            render()
                        }
                    } })
                row.addView(Button(this).apply {
                    text = "حذف"
                    textSize = 13f
                    typeface = CrowDesign.arabicFont
                    setTextColor(CrowDesign.accent)
                    background = CrowDesign.chip(false)
                    setOnClickListener {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle("تأكيد الحذف")
                            .setMessage("هل تريد حذف هذا العنصر؟")
                            .setPositiveButton("نعم") { _, _ ->
                                val items = load().toMutableList()
                                items.remove(item)
                                save(items)
                                render()
                            }
                            .setNegativeButton("لا", null)
                            .show()
                    } })
                card.addView(row)
                content.addView(card)
                animateIn(card, 3 + index)
            }
        }
        // Bottom bar
        bottomBar.removeAllViews()
        val navIcons = listOf("home", "search", "heart", "history", "settings")
        screens.forEachIndexed { i, name ->
            val btn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(8, 4, 8, 4)
                setOnClickListener { screen = i; render() } }
            btn.addView(ImageView(this).apply {
                setImageDrawable(CrowDesign.iconDrawable(
                    navIcons.getOrElse(i) { "spark" }, 32))
                layoutParams = LinearLayout.LayoutParams(32, 32) })
            btn.addView(TextView(this).apply {
                text = name; textSize = 11f
                setTextColor(if (i == screen) CrowDesign.gold else CrowDesign.dim)
                typeface = CrowDesign.arabicFont
                setPadding(0, 4, 0, 0) })
            bottomBar.addView(btn, LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
    }
}
