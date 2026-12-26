package com.example.inknotes

import android.graphics.Rect
import android.view.SurfaceView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.onyx.android.sdk.pen.RawInputCallback
import com.onyx.android.sdk.pen.TouchHelper
import kotlinx.coroutines.launch

@Composable
fun NoteScreen(callback: RawInputCallback, onUndo: () -> Unit, onSave: suspend () -> Unit) {
    var showPens by remember { mutableStateOf(false) }
    var pen by remember { mutableStateOf("Fountain") }
    var saving by remember { mutableStateOf(false) }
    var touchHelper by remember { mutableStateOf<TouchHelper?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                scope.launch {
                    saving = true; onSave(); saving = false
                    snackbar.showSnackbar("Saved")
                }
            }) { if (saving) CircularProgressIndicator() else Text("Save") }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    SurfaceView(ctx).also { v ->
                        v.post {
                            val limit = Rect(0, 0, v.width, v.height)
                            touchHelper = TouchHelper.create(v, callback)
                                .setStrokeWidth(3f)
                                .setLimitRect(limit, emptyList())
                                .openRawDrawing()
                            touchHelper?.setRawDrawingEnabled(true)
                        }
                    }
                },
                update = { touchHelper?.setRawDrawingEnabled(true) }
            )
            Row(
                Modifier.align(Alignment.TopCenter).shadow(8.dp).background(Color.White.copy(alpha = 0.85f)).padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(pen, Modifier.clickable { showPens = !showPens }.padding(4.dp), color = Color.Gray, fontSize = 12.sp)
                Text("Undo", Modifier.clickable { onUndo() }.padding(4.dp), color = Color.Gray, fontSize = 12.sp)
            }
            AnimatedVisibility(showPens, Modifier.align(Alignment.TopCenter).padding(top = 40.dp)) {
                Column(Modifier.shadow(12.dp).background(Color.White).padding(8.dp)) {
                    listOf("Fountain", "Pencil", "Marker").forEach { p ->
                        Text(p, Modifier.clickable { pen = p; showPens = false }.padding(8.dp),
                            color = if (p == pen) Color(0xFF1A73E8) else Color.Gray)
                    }
                }
            }
        }
    }
}
