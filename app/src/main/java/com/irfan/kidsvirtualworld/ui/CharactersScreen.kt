package com.irfan.kidsvirtualworld.ui

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irfan.kidsvirtualworld.engine.ScenePainter
import com.irfan.kidsvirtualworld.ui.theme.Ink
import com.irfan.kidsvirtualworld.ui.theme.InkSoft
import com.irfan.kidsvirtualworld.ui.theme.LineSoft
import com.irfan.kidsvirtualworld.ui.theme.Orange
import com.irfan.kidsvirtualworld.ui.theme.PeachSoft
import com.irfan.kidsvirtualworld.util.Formats
import com.irfan.kidsvirtualworld.voice.VoiceMapper
import com.irfan.kidsvirtualworld.world.Character
import com.irfan.kidsvirtualworld.world.Characters
import kotlinx.coroutines.delay

@Composable
fun CharactersScreen(onSample: (Character) -> Unit) {
    var clock by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = SystemClock.elapsedRealtime()
        while (true) {
            clock = (SystemClock.elapsedRealtime() - start) / 1000f
            delay(120)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("গ্রামের চরিত্রগুলো", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "সব চরিত্র ইংরেজিতে কথা বলে। প্রত্যেকের গলা আলাদা, আর মনের ভাব অনুযায়ী গলার ওঠানামা বদলায়।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
            }
        }
        items(Characters.all, key = { it.id }) { ch ->
            CharacterCard(ch, clock) { onSample(ch) }
        }
    }
}

@Composable
private fun CharacterCard(ch: Character, clock: Float, onSample: () -> Unit) {
    SectionCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(width = 92.dp, height = 115.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(PeachSoft)
                    .border(1.5.dp, LineSoft, RoundedCornerShape(18.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    ScenePainter.drawPortrait(
                        drawContext.canvas.nativeCanvas,
                        ch,
                        clock,
                        size.width.toInt().coerceAtLeast(1),
                        size.height.toInt().coerceAtLeast(1)
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(ch.bnName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Spacer(Modifier.width(8.dp))
                    Text(ch.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Orange)
                }
                Text(ch.bnRole, fontSize = 13.sp, color = InkSoft, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(ch.personalityBn, fontSize = 14.sp, color = Ink, lineHeight = 20.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("“${ch.sampleLine}”", fontSize = 15.sp, fontStyle = FontStyle.Italic, color = Ink, lineHeight = 21.sp)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(VoiceMapper.pitchBandBn(ch), PeachSoft, Ink)
            Spacer(Modifier.width(8.dp))
            Text(
                "pitch ${Formats.bn(String.format(java.util.Locale.US, "%.2f", ch.voice.basePitch))} • speed ${Formats.bn(String.format(java.util.Locale.US, "%.2f", ch.voice.baseRate))}",
                fontSize = 12.sp,
                color = InkSoft
            )
        }
        Spacer(Modifier.height(10.dp))
        BigButton(
            text = "🔊  নমুনা শুনুন (ইংরেজি)",
            onClick = onSample,
            modifier = Modifier.fillMaxWidth(),
            height = 48.dp
        )
    }
}
