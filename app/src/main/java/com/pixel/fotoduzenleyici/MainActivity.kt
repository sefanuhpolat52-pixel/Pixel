package com.pixel.fotoduzenleyici

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pixel.fotoduzenleyici.ui.Bg
import com.pixel.fotoduzenleyici.ui.EditorScreen
import com.pixel.fotoduzenleyici.ui.PixelTheme
import com.pixel.fotoduzenleyici.ui.ProjectListScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PixelTheme {
                var openProjectId by remember { mutableStateOf<String?>(null) }
                androidx.compose.foundation.layout.Box(
                    Modifier.fillMaxSize().background(Bg)
                ) {
                    val id = openProjectId
                    if (id == null) {
                        ProjectListScreen(onOpen = { openProjectId = it })
                    } else {
                        val vm: EditorViewModel = viewModel(key = id)
                        EditorScreen(
                            projectId = id,
                            vm = vm,
                            onBack = { openProjectId = null }
                        )
                    }
                }
            }
        }
    }
}
