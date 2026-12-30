package com.example.gambar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { Surface { LayarGambar() } }
        }
    }
}

private class Garis(val warna: Color, val tebal: Float, awal: Offset) {
    val titik = mutableStateListOf(awal)
}

private val palet = listOf(
    Color.Black, Color.Red, Color(0xFFFF9800), Color(0xFF4CAF50),
    Color(0xFF2196F3), Color(0xFF9C27B0)
)

@Composable
fun LayarGambar() {
    val daftarGaris = remember { mutableStateListOf<Garis>() }
    var warna by remember { mutableStateOf(Color.Black) }
    var tebal by remember { mutableFloatStateOf(6f) }
    var penghapus by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
                .background(Color.White)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val sentuh = awaitFirstDown()
                        val garis = Garis(
                            warna = if (penghapus) Color.White else warna,
                            tebal = tebal.dp.toPx(),
                            awal = sentuh.position
                        )
                        daftarGaris.add(garis)
                        while (true) {
                            val perubahan = awaitPointerEvent().changes
                                .firstOrNull { it.id == sentuh.id } ?: break
                            if (!perubahan.pressed) break
                            garis.titik.add(perubahan.position)
                            perubahan.consume()
                        }
                    }
                }
        ) {
            daftarGaris.forEach { g ->
                if (g.titik.size == 1) {
                    drawCircle(g.warna, g.tebal / 2, g.titik.first())
                } else {
                    val jalur = Path().apply {
                        moveTo(g.titik.first().x, g.titik.first().y)
                        g.titik.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        jalur, g.warna,
                        style = Stroke(g.tebal, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }

        HorizontalDivider()
        Column(Modifier.padding(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                palet.forEach { c ->
                    val dipilih = !penghapus && c == warna
                    Box(
                        Modifier
                            .size(40.dp)
                            .border(
                                3.dp,
                                if (dipilih) Color.Gray else Color.Transparent,
                                CircleShape
                            )
                            .padding(6.dp)
                            .background(c, CircleShape)
                            .clickable { warna = c; penghapus = false }
                    )
                }
            }
            Slider(value = tebal, onValueChange = { tebal = it }, valueRange = 2f..40f)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = penghapus,
                    onClick = { penghapus = !penghapus },
                    label = { Text("Penghapus") }
                )
                OutlinedButton(
                    onClick = { daftarGaris.removeLastOrNullCompat() },
                    enabled = daftarGaris.isNotEmpty()
                ) { Text("Urungkan") }
                Button(
                    onClick = { daftarGaris.clear() },
                    enabled = daftarGaris.isNotEmpty()
                ) { Text("Bersihkan") }
            }
        }
    }
}

// Hindari removeLast() bawaan Java 21 yang crash di Android lama.
private fun <T> MutableList<T>.removeLastOrNullCompat() {
    if (isNotEmpty()) removeAt(lastIndex)
}
