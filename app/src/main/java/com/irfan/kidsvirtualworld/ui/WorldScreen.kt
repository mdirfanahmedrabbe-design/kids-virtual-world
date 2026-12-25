package com.irfan.kidsvirtualworld.ui

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irfan.kidsvirtualworld.engine.ScenePainter
import com.irfan.kidsvirtualworld.ui.theme.Ink
import com.irfan.kidsvirtualworld.ui.theme.InkSoft
import com.irfan.kidsvirtualworld.ui.theme.Orange
import com.irfan.kidsvirtualworld.world.Place
import com.irfan.kidsvirtualworld.world.Places
import kotlinx.coroutines.delay

@Composable
fun WorldScreen() {
    var clock by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = SystemClock.elapsedRealtime()
        while (true) {
            clock = (SystemClock.elapsedRealtime() - start) / 1000f
            delay(60)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("রঙধনু গ্রাম", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "ছোট্ট একটা কার্টুন গ্রাম। এখানেই টমি, লিলি, মায়া আর তাদের বন্ধুরা থাকে।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
            }
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    ScenePainter.drawVillageBanner(
                        drawContext.canvas.nativeCanvas,
                        clock,
                        size.width.toInt().coerceAtLeast(1),
                        size.height.toInt().coerceAtLeast(1)
                    )
                }
            }
        }
        item {
            Text("গ্রামের জায়গাগুলো", style = MaterialTheme.typography.titleMedium, color = Ink)
        }
        items(Places.all, key = { it.id }) { place ->
            PlaceCard(place)
        }
        item {
            Text(
                "প্রতিদিনের গল্পে চরিত্ররা এই জায়গাগুলোতে ঘুরে বেড়ায়। ধাপ যত এগোবে, গল্পও তত বড় হবে।",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft
            )
        }
    }
}

@Composable
private fun PlaceCard(place: Place) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(place.color), shape = CircleShape, modifier = Modifier.size(46.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        place.nameBn.take(1),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Ink
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(place.nameBn, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.width(8.dp))
                    Text(place.nameEn, fontSize = 13.sp, color = Orange, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(2.dp))
                Text(place.descBn, fontSize = 14.sp, color = InkSoft, lineHeight = 20.sp)
            }
        }
    }
}
