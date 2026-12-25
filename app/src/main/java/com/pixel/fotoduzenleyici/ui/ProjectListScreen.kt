package com.pixel.fotoduzenleyici.ui

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.fotoduzenleyici.data.Project
import com.pixel.fotoduzenleyici.data.ProjectStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProjectListScreen(onOpen: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var projects by remember { mutableStateOf<List<Project>>(emptyList()) }
    var showName by remember { mutableStateOf(false) }
    var pendingUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var nameInput by remember { mutableStateOf("") }

    fun reload() {
        scope.launch {
            projects = withContext(Dispatchers.IO) { ProjectStore.list(context) }
        }
    }

    LaunchedEffect(Unit) { reload() }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingUri = uri
            nameInput = "Proje " + (projects.size + 1)
            showName = true
        }
    }

    Box(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(16.dp)) {
                PixelText("PIXEL", block = 5f, color = TextMain)
                Spacer(Modifier.height(6.dp))
                Text("Fotoğrafına piksel yazı ekle", color = TextDim, fontSize = 13.sp)
            }

            if (projects.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Henüz proje yok.\nSağ alttaki + ile başla.",
                        color = TextDim,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(projects, key = { it.id }) { project ->
                        ProjectRow(
                            project = project,
                            onOpen = { onOpen(project.id) },
                            onDelete = {
                                scope.launch(Dispatchers.IO) {
                                    ProjectStore.delete(context, project.id)
                                    reload()
                                }
                            }
                        )
                    }
                }
            }
        }

        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Accent)
                .clickable {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, "Yeni proje", tint = Color(0xFF04120E))
        }
    }

    if (showName && pendingUri != null) {
        AlertDialog(
            onDismissRequest = { showName = false },
            title = { Text("Proje adı", color = TextMain) },
            text = {
                androidx.compose.foundation.text.BasicTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextMain, fontSize = 16.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface2, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val uri = pendingUri ?: return@TextButton
                    showName = false
                    scope.launch {
                        val created = withContext(Dispatchers.IO) {
                            ProjectStore.create(context, uri, nameInput.ifBlank { "Proje" })
                        }
                        if (created != null) onOpen(created.id) else reload()
                    }
                }) { Text("Oluştur", color = Accent) }
            },
            dismissButton = {
                TextButton(onClick = { showName = false }) { Text("İptal", color = TextDim) }
            },
            containerColor = Surface1
        )
    }
}

@Composable
private fun ProjectRow(project: Project, onOpen: () -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    var thumb by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(project.id) {
        thumb = withContext(Dispatchers.IO) {
            runCatching { ProjectStore.loadPhoto(context, project.id, 320) }.getOrNull()
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface1)
            .border(1.dp, StrokeC, RoundedCornerShape(12.dp))
            .clickable { onOpen() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Surface2),
            contentAlignment = Alignment.Center
        ) {
            thumb?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(project.name, color = TextMain, fontSize = 15.sp)
            Spacer(Modifier.height(3.dp))
            Text(
                "${project.photoWidth}x${project.photoHeight} · ${project.layers.size} yazı",
                color = TextDim,
                fontSize = 12.sp
            )
        }
        Icon(
            Icons.Filled.Delete,
            "Sil",
            tint = Danger,
            modifier = Modifier.size(20.dp).clickable { onDelete() }
        )
    }
}
