package com.isdert.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import androidx.compose.material.icons.automirrored.filled.ArrowBack

class LicenseActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        // 如果你的项目有全局的主题，记得包裹在你的 Theme {} 中
        setContent {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("开源许可证") },
                        navigationIcon = {
                            IconButton(onClick = { finish() }) { // 点击返回
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "返回"
                                )
                            }
                        }
                    )
                }
            ) { paddingValues ->
                // 调用 AboutLibraries 提供的自动列表组件
                LibrariesContainer(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
        }
    }
}