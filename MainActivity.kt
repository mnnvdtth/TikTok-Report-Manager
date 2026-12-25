package com.dotbhai.reportmanager

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("reports", Context.MODE_PRIVATE) }
    private lateinit var list: LinearLayout
    private lateinit var username: EditText
    private lateinit var profile: EditText
    private lateinit var notes: EditText
    private lateinit var type: Spinner
    private lateinit var resultBox: TextView

    private val categories = listOf(
        "اختر نوع المخالفة",
        "انتحال شخصية",
        "مضايقة أو تنمّر",
        "خطاب كراهية",
        "احتيال أو تضليل",
        "محتوى ضار",
        "مخالفة أخرى"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(Color.rgb(18, 18, 18))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        scroll.addView(content)

        content.addView(text("مدير البلاغات", 26, Color.WHITE, true))
        content.addView(text("منظّم البلاغات الرسمية لتيك توك", 16, Color.LTGRAY))
        content.addView(text(
            "يساعدك التطبيق على تنظيم بيانات البلاغ وفحص اكتمالها. النتيجة تقيس اكتمال المعلومات فقط، ولا تتنبأ بقرار تيك توك أو تضمن حظر الحساب.",
            13, Color.rgb(255, 190, 190)
        ))

        username = edit("اسم المستخدم مثل @username")
        profile = edit("رابط الحساب")
        type = Spinner(this).apply {
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, categories)
        }
        notes = edit("اكتب وصفاً واضحاً للمخالفة والدليل")
        content.addView(label("نوع المخالفة"))
        content.addView(type)
        content.addView(label("اسم المستخدم"))
        content.addView(username)
        content.addView(label("رابط الحساب"))
        content.addView(profile)
        content.addView(label("وصف المخالفة والدليل"))
        content.addView(notes)

        resultBox = text("نتيجة الفحص ستظهر هنا.", 15, Color.WHITE, true).apply {
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.rgb(38, 38, 38))
        }
        content.addView(resultBox)

        val check = button("فحص البلاغ")
        check.setOnClickListener { checkReport() }
        content.addView(check)

        val add = button("حفظ البلاغ")
        add.setOnClickListener { saveReport() }
        content.addView(add)

        content.addView(label("البلاغات المحفوظة"))
        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        content.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        refresh()
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.RIGHT
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(8), 0, dp(8))
        }

    private fun label(value: String) = text(value, 14, Color.LTGRAY, true)

    private fun edit(hintText: String) = EditText(this).apply {
        hint = hintText
        textDirection = View.TEXT_DIRECTION_RTL
        textAlignment = View.TEXT_ALIGNMENT_VIEW_START
        setHintTextColor(Color.GRAY)
        setTextColor(Color.WHITE)
        textSize = 15f
        setSingleLine(hintText != "اكتب وصفاً واضحاً للمخالفة والدليل")
        setPadding(dp(12), dp(10), dp(12), dp(10))
        setBackgroundColor(Color.rgb(38, 38, 38))
    }

    private fun button(value: String) = Button(this).apply {
        text = value
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(183, 28, 28))
        isAllCaps = false
    }

    private data class CheckResult(val score: Int, val missing: List<String>)

    private fun evaluate(): CheckResult {
        val missing = mutableListOf<String>()
        var score = 0
        if (username.text.toString().trim().isNotBlank()) score += 30
        else missing.add("اسم المستخدم")

        if (profile.text.toString().trim().startsWith("https://") ||
            profile.text.toString().trim().startsWith("http://")) score += 20
        else missing.add("رابط الحساب الصحيح")

        if (type.selectedItemPosition > 0) score += 20
        else missing.add("نوع المخالفة")

        if (notes.text.toString().trim().length >= 20) score += 30
        else missing.add("وصف واضح للمخالفة والدليل (20 حرفاً على الأقل)")

        return CheckResult(score, missing)
    }

    private fun checkReport() {
        val result = evaluate()
        val status = when {
            result.score == 100 -> "مكتمل من ناحية البيانات"
            result.score >= 70 -> "جيد، لكن يحتاج بعض المعلومات"
            result.score >= 40 -> "ناقص ويحتاج إلى استكمال"
            else -> "غير مكتمل"
        }
        val missingText = if (result.missing.isEmpty()) {
            "لا توجد خانات أساسية ناقصة."
        } else {
            "المطلوب استكماله:\n• " + result.missing.joinToString("\n• ")
        }
        resultBox.text = "نتيجة فحص اكتمال البيانات: ${result.score}/100\nالحالة: $status\n$missingText\n\nتنبيه: هذه ليست نسبة قبول البلاغ أو احتمال حظر الحساب."
    }

    private fun saveReport() {
        val user = username.text.toString().trim()
        if (user.isBlank()) {
            Toast.makeText(this, "اكتب اسم المستخدم أولاً", Toast.LENGTH_SHORT).show()
            return
        }
        val id = System.currentTimeMillis().toString()
        val entry = listOf(
            user,
            profile.text.toString().trim(),
            if (type.selectedItemPosition > 0) type.selectedItem.toString() else "غير محدد",
            notes.text.toString().trim(),
            evaluate().score.toString()
        ).joinToString("¦")
        val all = prefs.getStringSet("items", emptySet())!!.toMutableSet()
        all.add("$id§$entry")
        prefs.edit().putStringSet("items", all).apply()
        username.text.clear()
        profile.text.clear()
        notes.text.clear()
        type.setSelection(0)
        resultBox.text = "تم حفظ البلاغ. افحصه قبل الإرسال للتأكد من اكتمال البيانات."
        Toast.makeText(this, "تم حفظ البلاغ على جهازك", Toast.LENGTH_SHORT).show()
        refresh()
    }

    private fun refresh() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        val entries = prefs.getStringSet("items", emptySet())!!.toList().sortedDescending()
        if (entries.isEmpty()) {
            list.addView(text("لا توجد بلاغات محفوظة حالياً.", 14, Color.GRAY))
            return
        }
        entries.forEach { raw ->
            val parts = raw.split("§", limit = 2)
            val fields = parts.getOrNull(1)?.split("¦") ?: return@forEach
            val user = fields.getOrNull(0) ?: ""
            val url = fields.getOrNull(1) ?: ""
            val category = fields.getOrNull(2) ?: ""
            val note = fields.getOrNull(3) ?: ""
            val score = fields.getOrNull(4) ?: "—"
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutDirection = View.LAYOUT_DIRECTION_RTL
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setBackgroundColor(Color.rgb(35, 35, 35))
            }
            card.addView(text("$user  •  $category", 16, Color.WHITE, true))
            card.addView(text("اكتمال البيانات عند الحفظ: $score/100", 13, Color.rgb(255, 210, 120)))
            if (url.isNotBlank()) card.addView(text(url, 13, Color.LTGRAY))
            if (note.isNotBlank()) card.addView(text(note, 13, Color.LTGRAY))
            val actions = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutDirection = View.LAYOUT_DIRECTION_RTL
            }
            val copy = Button(this).apply {
                text = "نسخ نص البلاغ"
                isAllCaps = false
                setOnClickListener { copyTemplate(user, url, category, note) }
            }
            val delete = Button(this).apply {
                text = "حذف"
                isAllCaps = false
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setMessage("هل تريد حذف هذا السجل؟")
                        .setNegativeButton("إلغاء", null)
                        .setPositiveButton("حذف") { _, _ ->
                            val set = prefs.getStringSet("items", emptySet())!!.toMutableSet()
                            set.remove(raw)
                            prefs.edit().putStringSet("items", set).apply()
                            refresh()
                        }.show()
                }
            }
            actions.addView(copy)
            actions.addView(delete)
            card.addView(actions)
            val lp = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }
            list.addView(card, lp)
        }
    }

    private fun copyTemplate(user: String, url: String, category: String, note: String) {
        val report = """مرحباً فريق دعم تيك توك،

أرغب بالإبلاغ عن الحساب التالي لمراجعته:
اسم المستخدم: $user
رابط الحساب: ${url.ifBlank { "غير متوفر" }}
نوع المخالفة المشتبه بها: $category
تفاصيل إضافية: ${note.ifBlank { "يرجى مراجعة الحساب والأدلة المتاحة." }}

أرجو مراجعة المعلومات والتحقق مما إذا كان الحساب يخالف إرشادات المجتمع، واتخاذ الإجراء المناسب وفقاً لسياساتكم.

شكراً لكم."""
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("نص البلاغ", report))
        Toast.makeText(this, "تم نسخ نص البلاغ. راجعه قبل إرساله.", Toast.LENGTH_LONG).show()
    }
}
