package com.irfan.kidsvirtualworld.ui

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irfan.kidsvirtualworld.engine.LiveMusic
import com.irfan.kidsvirtualworld.engine.ScenePainter
import com.irfan.kidsvirtualworld.story.StoryStep
import com.irfan.kidsvirtualworld.ui.theme.Cream
import com.irfan.kidsvirtualworld.ui.theme.Ink
import com.irfan.kidsvirtualworld.ui.theme.InkSoft
import com.irfan.kidsvirtualworld.ui.theme.Orange
import com.irfan.kidsvirtualworld.util.Formats
import kotlinx.coroutines.delay

/**
 * Live playback of today's step: real time, one scene after another, with a pause
 * between scenes. The phone's TTS speaks each English line with the speaker's own
 * voice and emotion while the scene engine animates expression, motion and subtitles.
 */
@Composable
fun PlayerScreen(
    day: Int,
    vm: AppViewModel,
    voiceOn: Boolean,
    speed: Float,
    onFinished: (Int) -> Unit,
    onExit: () -> Unit
) {
    var step by remember { mutableStateOf<StoryStep?>(null) }
    var sceneIndex by remember { mutableIntStateOf(0) }
    var sceneElapsed by remember { mutableFloatStateOf(0f) }
    var inPause by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var voiceNotice by remember { mutableStateOf("") }
    val view = LocalView.current
    val music = remember { LiveMusic() }

    BackHandler { vm.stopSpeaking(); onExit() }

    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = false
            music.stop()
            vm.stopSpeaking()
            vm.setLivePlaying(false)
        }
    }

    LaunchedEffect(day) {
        step = vm.stepFor(day)
    }

    val s = step
    LaunchedEffect(s) {
        if (s == null || s.scenes.isEmpty()) return@LaunchedEffect
        vm.setLivePlaying(true)
        music.start()
        for (i in s.scenes.indices) {
            sceneIndex = i
            sceneElapsed = 0f
            inPause = false
            val scene = s.scenes[i]
            music.setEmotion(scene.emotion)
            val speaking = voiceOn && vm.ttsUsable()
            voiceNotice = if (voiceOn && !vm.ttsUsable()) {
                "ইংরেজি ভয়েস পাওয়া যায়নি — সাবটাইটেল দেখে গল্প বুঝুন।"
            } else ""
            val start = SystemClock.elapsedRealtime()
            if (speaking) {
                vm.speakScene(scene, speed, "live_${day}_$i")
            }
            val dur = scene.durationSec.coerceAtLeast(1).toFloat()
            while (true) {
                val elapsed = (SystemClock.elapsedRealtime() - start) / 1000f
                sceneElapsed = elapsed.coerceAtMost(dur)
                if (elapsed >= dur) break
                delay(50)
            }
            if (i < s.scenes.lastIndex) {
                inPause = true
                delay(1800)
                inPause = false
            }
        }
        finished = true
        onFinished(day)
    }

    Box(modifier = Modifier.fillMaxSize().background(Cream).systemBarsPadding()) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = { vm.stopSpeaking(); onExit() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান", tint = Ink)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ধাপ ${Formats.bn(day)} / ১০০০", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(
                        s?.titleBn ?: "প্রস্তুত হচ্ছে…",
                        fontSize = 13.sp,
                        color = InkSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (s != null) {
                    Canvas(
                        modifier = Modifier
                            .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true)
                            .clip(RoundedCornerShape(22.dp))
                            .border(3.dp, Ink, RoundedCornerShape(22.dp))
                    ) {
                        ScenePainter.draw(
                            drawContext.canvas.nativeCanvas,
                            s,
                            sceneIndex,
                            sceneElapsed,
                            size.width.toInt().coerceAtLeast(1),
                            size.height.toInt().coerceAtLeast(1)
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Orange)
                        Spacer(Modifier.height(10.dp))
                        Text("গল্প প্রস্তুত হচ্ছে…", fontSize = 15.sp, color = InkSoft)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (s != null && !finished) {
                val scene = s.scenes.getOrNull(sceneIndex)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "দৃশ্য ${Formats.bn(sceneIndex + 1)} / ${Formats.bn(s.scenes.size)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )
                    Spacer(Modifier.weight(1f))
                    val remaining = ((scene?.durationSec ?: 0) - sceneElapsed.toInt()).coerceAtLeast(0)
                    Text(
                        if (inPause) "পরের দৃশ্য আসছে…" else "এই দৃশ্যে বাকি ${Formats.clock(remaining)}",
                        fontSize = 14.sp,
                        color = InkSoft
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = {
                        if (scene != null) (sceneElapsed / scene.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f) else 0f
                    },
                    modifier = Modifier.fillMaxWidth().height(12.dp),
                    color = Orange,
                    trackColor = Color(0xFFFFE7C8),
                    strokeCap = StrokeCap.Round
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (voiceOn) "ইংরেজি ভয়েস চালু • ইংরেজি সাবটাইটেল চলছে" else "ভয়েস বন্ধ • সাবটাইটেল দেখে গল্প বুঝুন",
                    fontSize = 12.sp,
                    color = InkSoft
                )
                if (voiceNotice.isNotEmpty()) {
                    Text(voiceNotice, fontSize = 12.sp, color = Color(0xFFC0392B), fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (finished && s != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC2B1B12))
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) awaitPointerEvent()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                SectionCard(modifier = Modifier.padding(24.dp)) {
                    Text("🎉 ধাপ ${Formats.bn(day)} সম্পন্ন!", style = MaterialTheme.typography.titleLarge, color = Ink)
                    Spacer(Modifier.height(6.dp))
                    Text(s.titleBn, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Spacer(Modifier.height(10.dp))
                    LearningBox(s.learningEn, s.learningBn)
                    Spacer(Modifier.height(14.dp))
                    BigButton(text = "হোমে ফিরুন", onClick = onExit, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
