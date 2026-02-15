package com.isdert.calculator

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Resources
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.util.TypedValue
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.view.animation.DecelerateInterpolator
import android.widget.ImageButton
import android.widget.ArrayAdapter
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import kotlin.math.floor
import kotlin.math.sqrt
import android.view.animation.AccelerateInterpolator
import android.animation.ArgbEvaluator
import androidx.core.content.ContextCompat



class MainActivity : AppCompatActivity() {
    companion object {
        private const val PREFS_NAME = "CalculatorPrefs"
        private const val HISTORY_KEY = "calculation_history"
        private const val THEME_KEY = "app_theme_index"
    }

    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView
    private lateinit var scientificPanel: View
    private val historyList = mutableListOf<String>()

    // 科学面板展开动画
    private fun openPanel(view: View) {
        view.visibility = View.VISIBLE
        view.alpha = 0f
        view.scaleY = 0.95f
        view.animate()
            .alpha(1f)
            .scaleY(1f)
            .setDuration(200)
            .start()
    }

    // 科学面板关闭动画
    private fun closePanel(view: View) {
        view.animate()
            .alpha(0f)
            .scaleY(0.95f)
            .setDuration(200)
            .withEndAction {
                view.visibility = View.GONE
            }
            .start()
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        applySavedTheme()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvExpression = findViewById(R.id.tv_expression)
        tvResult = findViewById(R.id.tv_result)
        scientificPanel = findViewById(R.id.scientific_panel)

        initAllButtons()
        loadHistory()

        findViewById<View>(R.id.btn_history).setOnClickListener {
            showHistoryDialog()
        }

        findViewById<ImageButton>(R.id.btn_more).setOnClickListener {
            showMoreOptionsDialog()
        }

        findViewById<View>(R.id.btn_toggle).setOnClickListener {
            if (scientificPanel.visibility == View.VISIBLE) {
                closePanel(scientificPanel)
            } else {
                openPanel(scientificPanel)
            }
        }
    }

    private fun applySavedTheme() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val index = prefs.getInt(THEME_KEY, -1) // -1 代表动态取色（默认）
        if (index != -1) {
            setTheme(getThemeResId(index))
        }
    }

    private fun getThemeResId(index: Int): Int {
        return when (index) {
            0 -> R.style.Theme_Calculator
            1 -> R.style.Theme_Calculator_Purple
            2 -> R.style.Theme_Calculator_Pink
            3 -> R.style.Theme_Calculator_Green
            4 -> R.style.Theme_Calculator_Orange
            else -> R.style.Theme_Calculator
        }
    }

    fun applyThemeAndRestart(index: Int) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(THEME_KEY, index).apply()
        val intent = intent
        finish()
        startActivity(intent)
    }

    private fun initAllButtons() {
        val numberButtons = listOf<MaterialButton>(
            findViewById(R.id.btn_0), findViewById(R.id.btn_1), findViewById(R.id.btn_2),
            findViewById(R.id.btn_3), findViewById(R.id.btn_4), findViewById(R.id.btn_5),
            findViewById(R.id.btn_6), findViewById(R.id.btn_7), findViewById(R.id.btn_8), findViewById(R.id.btn_9)
        )
        numberButtons.forEach { btn ->
            btn.setOnClickListener {
                resetResultAnimation()
                tvExpression.append(btn.text.toString())
                updateResult()
            }
        }

        val operatorButtons = listOf<MaterialButton>(
            findViewById(R.id.btn_add), findViewById(R.id.btn_sub),
            findViewById(R.id.btn_mul), findViewById(R.id.btn_div)
        )
        operatorButtons.forEach { btn ->
            btn.setOnClickListener {
                resetResultAnimation()
                tvExpression.append(btn.text.toString())
                updateResult()
            }
        }

        findViewById<MaterialButton>(R.id.btn_ac).setOnClickListener {
            resetResultAnimation()
            tvExpression.text = ""
            tvResult.text = ""
        }

        findViewById<MaterialButton>(R.id.btn_del).setOnClickListener {
            resetResultAnimation()
            val text = tvExpression.text.toString()
            if (text.isNotEmpty()) {
                tvExpression.text = text.substring(0, text.length - 1)
                updateResult()
            }
        }

        findViewById<MaterialButton>(R.id.btn_eq).setOnClickListener {
            onEqualsClick()
        }

        findViewById<MaterialButton>(R.id.btn_dot).setOnClickListener {
            resetResultAnimation()
            tvExpression.append(".")
            updateResult()
        }

        findViewById<MaterialButton>(R.id.btn_paren).setOnClickListener {
            resetResultAnimation()
            val current = tvExpression.text.toString()
            val openCount = current.count { it == '(' }
            val closeCount = current.count { it == ')' }
            if (openCount > closeCount) {
                tvExpression.append(")")
            } else {
                tvExpression.append("(")
            }
            updateResult()
        }

        findViewById<MaterialButton>(R.id.btn_percent).setOnClickListener {
            resetResultAnimation()
            tvExpression.append("%")
            updateResult()
        }

        val scientificButtons = listOf<MaterialButton>(
            findViewById(R.id.btn_sqrt), findViewById(R.id.btn_pi), findViewById(R.id.btn_pow),
            findViewById(R.id.btn_fact), findViewById(R.id.btn_sin), findViewById(R.id.btn_cos),
            findViewById(R.id.btn_tan), findViewById(R.id.btn_ln), findViewById(R.id.btn_log),
            findViewById(R.id.btn_e)
        )

        fun getScientificText(btn: MaterialButton): String {
            return when (btn.id) {
                R.id.btn_sqrt, R.id.btn_sin, R.id.btn_cos, R.id.btn_tan, R.id.btn_ln, R.id.btn_log ->
                    "${btn.text}("
                else -> btn.text.toString()
            }
        }

        scientificButtons.forEach { btn ->
            btn.setOnClickListener {
                resetResultAnimation()
                tvExpression.append(getScientificText(btn))
                updateResult()
                closePanel(scientificPanel)
            }
        }
    }

    private fun updateResult() {
        val expr = tvExpression.text.toString()
        if (expr.isBlank()) {
            tvResult.text = ""
            return
        }
        try {
            val result = evaluate(expr)
            tvResult.text = formatResult(result)
        } catch (e: Exception) {
            // 不合法时不显示错误
        }
    }

    private fun onEqualsClick() {
        val expr = tvExpression.text.toString()
        if (expr.isBlank()) return
        try {
            val result = evaluate(expr)
            val formatted = formatResult(result)
            tvResult.text = formatted
            historyList.add("$expr = $formatted")
            saveHistory()

            tvResult.post {
                resetResultAnimation()

                // 1. 保存原始颜色（用于交换）
                val originalExprColor = tvExpression.currentTextColor // 通常是黑色
                val originalResColor = tvResult.currentTextColor     // 通常是灰色

                // 2. 设置缩放锚点（保持你完美的动画方向）
                tvExpression.pivotX = tvExpression.width.toFloat()
                tvExpression.pivotY = 0f
                tvResult.pivotX = tvResult.width.toFloat()
                tvResult.pivotY = tvResult.height.toFloat()

                // 3. 缩放动画（原有逻辑，保持不变）
                val animExprScaleX = ObjectAnimator.ofFloat(tvExpression, "scaleX", 1f, 0.77f)
                val animExprScaleY = ObjectAnimator.ofFloat(tvExpression, "scaleY", 1f, 0.77f)
                val animResScaleX = ObjectAnimator.ofFloat(tvResult, "scaleX", 1f, 1.3f)
                val animResScaleY = ObjectAnimator.ofFloat(tvResult, "scaleY", 1f, 1.3f)

                // 4. 新增：颜色互换动画（核心亮点）
                val animExprColor = ObjectAnimator.ofObject(
                    tvExpression,
                    "textColor",
                    ArgbEvaluator(),
                    originalExprColor,
                    originalResColor // 表达式变灰
                )
                val animResColor = ObjectAnimator.ofObject(
                    tvResult,
                    "textColor",
                    ArgbEvaluator(),
                    originalResColor,
                    originalExprColor // 结果变黑
                )

                // 5. 组合所有动画，同时执行
                val animatorSet = AnimatorSet()
                animatorSet.playTogether(
                    animExprScaleX, animExprScaleY, animExprColor,
                    animResScaleX, animResScaleY, animResColor
                )
                animatorSet.duration = 200
                animatorSet.interpolator = DecelerateInterpolator()

                // 6. 动画结束后固化状态（防止闪烁）
                animatorSet.addListener(object : Animator.AnimatorListener {
                    override fun onAnimationEnd(animation: Animator) {
                        // 强制设置最终颜色，确保动画结束后颜色稳定
                        tvExpression.setTextColor(originalResColor)
                        tvResult.setTextColor(originalExprColor)
                    }
                    override fun onAnimationStart(animation: Animator) {}
                    override fun onAnimationCancel(animation: Animator) {}
                    override fun onAnimationRepeat(animation: Animator) {}
                })

                animatorSet.start()
            }
        } catch (e: Exception) {
            tvResult.text = "Error"
        }
    }




    private fun resetResultAnimation() {
        // 1. 保留你原有对 tvResult 的重置
        tvResult.scaleX = 1f
        tvResult.scaleY = 1f
        tvResult.translationY = 0f

        // 2. 新增：补全 tvExpression 的重置（解决动画残留）
        tvExpression.scaleX = 1f
        tvExpression.scaleY = 1f
        tvExpression.alpha = 1f
        tvExpression.setTextColor(ContextCompat.getColor(this, android.R.color.black))
        tvResult.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
    }

    private fun formatResult(result: Double): String {
        return if (result.isInteger()) result.toLong().toString() else result.toString()
    }

    private fun Double.isInteger(): Boolean {
        return this == floor(this) && !isInfinite()
    }

    // 强化版计算引擎（高容错）
    private fun evaluate(expr: String): Double {
        var s = expr
            .replace("×", "*").replace("÷", "/")
            .replace("π", Math.PI.toString())
            .replace("e", Math.E.toString())
            .replace("√(", "sqrt(").replace("√", "sqrt")
            .replace(" ", "") // 自动去空格

        // 百分号处理：只在等号时计算
        s = processPercent(s)

        // 容错：自动补全右括号
        s = autoCloseParentheses(s)

        // 容错：sin30 → sin(30)、cos 45 → cos(45)
        s = autoInsertParentheses(s)

        // 函数计算
        s = replaceSingleArgFunc(s, "sin") { Math.sin(Math.toRadians(it)) }
        s = replaceSingleArgFunc(s, "cos") { Math.cos(Math.toRadians(it)) }
        s = replaceSingleArgFunc(s, "tan") { Math.tan(Math.toRadians(it)) }
        s = replaceSingleArgFunc(s, "ln") { Math.log(it) }
        s = replaceSingleArgFunc(s, "log") { Math.log10(it) }
        s = replaceSingleArgFunc(s, "sqrt") { sqrt(it) }

        s = processFactorial(s)
        return simpleEval(s)
    }

    // 百分号：9% → 9/100
    private fun processPercent(s: String): String {
        val regex = "(\\d+(\\.\\d+)?)%".toRegex()
        return regex.replace(s) {
            val num = it.groupValues[1].toDouble()
            (num / 100).toString()
        }
    }

    // 自动补全未闭合的 )
    private fun autoCloseParentheses(s: String): String {
        val open = s.count { it == '(' }
        val close = s.count { it == ')' }
        return s + ")".repeat(maxOf(open - close, 0))
    }

    // 容错：sin30 → sin(30)
    private fun autoInsertParentheses(s: String): String {
        val funcPattern = "(sin|cos|tan|ln|log|sqrt)(\\d)".toRegex()
        return funcPattern.replace(s) { m ->
            "${m.groupValues[1]}(${m.groupValues[2]}"
        }
    }

    private fun replaceSingleArgFunc(s: String, name: String, func: (Double) -> Double): String {
        var res = s
        val regex = "$name\\(([^)]+)\\)".toRegex()
        regex.findAll(s).forEach { m ->
            val inner = simpleEval(m.groupValues[1])
            res = res.replace(m.value, func(inner).toString())
        }
        return res
    }

    private fun processFactorial(s: String): String {
        var res = s
        val factRegex = "(\\d+(\\.\\d+)?)!".toRegex()
        factRegex.findAll(s).forEach { m ->
            val n = m.groupValues[1].toDouble().toInt()
            res = res.replace(m.value, factorial(n).toString())
        }
        return res
    }

    private fun factorial(n: Int): Double {
        return if (n <= 1) 1.0 else n * factorial(n - 1)
    }

    private fun simpleEval(s: String): Double {
        val trimmed = s.trim()
        return when {
            trimmed.contains("+") -> {
                val parts = trimmed.split("+", limit = 2)
                simpleEval(parts[0]) + simpleEval(parts[1])
            }
            trimmed.contains("-") && !trimmed.startsWith("-") -> {
                val parts = trimmed.split("-", limit = 2)
                simpleEval(parts[0]) - simpleEval(parts[1])
            }
            trimmed.contains("*") -> {
                val parts = trimmed.split("*", limit = 2)
                simpleEval(parts[0]) * simpleEval(parts[1])
            }
            trimmed.contains("/") -> {
                val parts = trimmed.split("/", limit = 2)
                simpleEval(parts[0]) / simpleEval(parts[1])
            }
            else -> trimmed.toDoubleOrNull() ?: 0.0
        }
    }

    // 历史
    private fun saveHistory() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putStringSet(HISTORY_KEY, HashSet(historyList)).apply()
    }

    private fun loadHistory() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        historyList.clear()
        historyList.addAll(prefs.getStringSet(HISTORY_KEY, emptySet()) ?: emptySet())
    }

    inner class HistoryAdapter(
        private val items: List<String>,
        private val onItemClick: (String) -> Unit
    ) : RecyclerView.Adapter<HistoryAdapter.VH>() {
        inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvItem: TextView = itemView.findViewById(R.id.tv_history_item)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
            return VH(v)
        }

        override fun onBindViewHolder(holder: VH, pos: Int) {
            holder.tvItem.text = items[pos]
            holder.itemView.setOnClickListener { onItemClick(items[pos]) }
        }

        override fun getItemCount() = items.size
    }

    private fun showMoreOptionsDialog() {
        data class DialogOption(val title: String, val iconRes: Int, val onClick: () -> Unit)

        // 主菜单选项
        val mainOptions = listOf(
            DialogOption("更改主题颜色", R.drawable.baseline_color_lens_24) {
                showThemeSubMenu()
            },
            DialogOption("关于", R.drawable.baseline_info_24) {
                startActivity(Intent(this@MainActivity, AboutActivity::class.java))
            }
        )

        val mainAdapter = object : ArrayAdapter<DialogOption>(this, 0, mainOptions) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = convertView ?: layoutInflater.inflate(R.layout.dialog_list_item, parent, false)
                val option = getItem(position) ?: return view
                val icon = view.findViewById<AppCompatImageView>(R.id.icon)
                val text = view.findViewById<AppCompatTextView>(R.id.text)
                icon.setImageResource(option.iconRes)
                text.text = option.title
                return view
            }
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("更多选项")
            .setAdapter(mainAdapter) { _, which ->
                mainOptions[which].onClick()
            }
            .show()
    }

    // 主题子菜单
    private fun showThemeSubMenu() {
        data class ThemeOption(val title: String, val iconRes: Int, val index: Int)

        val themeOptions = listOf(
            ThemeOption("动态取色（默认）", R.drawable.baseline_palette_24, -1),
            ThemeOption("靛蓝主题", R.drawable.baseline_color_lens_24, 0),
            ThemeOption("紫色主题", R.drawable.baseline_color_lens_24, 1),
            ThemeOption("粉色主题", R.drawable.baseline_color_lens_24, 2),
            ThemeOption("绿色主题", R.drawable.baseline_color_lens_24, 3),
            ThemeOption("橙色主题", R.drawable.baseline_color_lens_24, 4)
        )

        val adapter = object : ArrayAdapter<ThemeOption>(this, 0, themeOptions) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = convertView ?: layoutInflater.inflate(R.layout.dialog_list_item, parent, false)
                val option = getItem(position) ?: return view
                val icon = view.findViewById<AppCompatImageView>(R.id.icon)
                val text = view.findViewById<AppCompatTextView>(R.id.text)
                icon.setImageResource(option.iconRes)
                text.text = option.title
                return view
            }
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("更改主题颜色")
            .setAdapter(adapter) { _, which ->
                val selected = themeOptions[which]
                if (selected.index == -1) {
                    // 动态取色：清除保存的主题，恢复系统默认
                    val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    prefs.edit().remove(THEME_KEY).apply()
                } else {
                    applyThemeAndRestart(selected.index)
                }
                // 应用后直接重启
                val intent = intent
                finish()
                startActivity(intent)
            }
            .show()
    }

    private fun showHistoryDialog() {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_history, null)
        val rv = v.findViewById<RecyclerView>(R.id.rv_history)
        rv.layoutManager = LinearLayoutManager(this)
        val adapter = HistoryAdapter(historyList) { item ->
            val parts = item.split(" = ")
            if (parts.size == 2) {
                resetResultAnimation()
                tvExpression.text = parts[0]
                updateResult()
            }
        }
        rv.adapter = adapter
        val dlg = MaterialAlertDialogBuilder(this)
            .setView(v)
            .setPositiveButton("清空") { _, _ ->
                historyList.clear()
                saveHistory()
                adapter.notifyDataSetChanged()
            }
            .setNegativeButton("关闭", null)
            .show()

        val posBtn = dlg.getButton(AlertDialog.BUTTON_POSITIVE) as MaterialButton
        val negBtn = dlg.getButton(AlertDialog.BUTTON_NEGATIVE) as MaterialButton

        val colorOutline = TypedValue()
        theme.resolveAttribute(com.google.android.material.R.attr.colorOutline, colorOutline, true)
        val surfaceHigh = TypedValue()
        theme.resolveAttribute(com.google.android.material.R.attr.colorSurfaceContainerHigh, surfaceHigh, true)
        val onSurface = TypedValue()
        theme.resolveAttribute(com.google.android.material.R.attr.colorOnSurface, onSurface, true)
        val primary = TypedValue()
        theme.resolveAttribute(com.google.android.material.R.attr.colorPrimary, primary, true)
        val onPrimary = TypedValue()
        theme.resolveAttribute(com.google.android.material.R.attr.colorOnPrimary, onPrimary, true)

        negBtn.strokeColor = ColorStateList.valueOf(colorOutline.data)
        negBtn.strokeWidth = 1.dpToPx()
        negBtn.cornerRadius = 24.dpToPx()
        negBtn.backgroundTintList = ColorStateList.valueOf(surfaceHigh.data)
        negBtn.setTextColor(onSurface.data)

        posBtn.backgroundTintList = ColorStateList.valueOf(primary.data)
        posBtn.setTextColor(onPrimary.data)
        posBtn.cornerRadius = 24.dpToPx()
    }

    private fun Int.dpToPx() = (this * Resources.getSystem().displayMetrics.density).toInt()
}
