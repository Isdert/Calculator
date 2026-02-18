package com.isdert.calculator

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import android.widget.LinearLayout

class AboutActivity : AppCompatActivity() {
    companion object {
        private const val PREFS_NAME = "CalculatorPrefs"
        private const val THEME_KEY = "app_theme_index"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        applySavedTheme()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        // 设置Toolbar返回按钮
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }


        // 新闻点击跳转
        findViewById<View>(R.id.btn_news).setOnClickListener {
            openUrl("https://isdert.me") // 替换为你的新闻链接
        }

        // GitHub点击跳转
        findViewById<View>(R.id.btn_github).setOnClickListener {
            openUrl("https://github.com/Isdert") // 替换为你的GitHub链接
        }
        findViewById<LinearLayout>(R.id.ll_license).setOnClickListener {
            val intent = Intent(this, LicenseActivity::class.java)
            startActivity(intent)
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

    // 打开链接的通用方法
    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }
}
