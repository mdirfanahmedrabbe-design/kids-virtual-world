package com.irfan.kidsvirtualworld.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irfan.kidsvirtualworld.sim.MovieJobState
import com.irfan.kidsvirtualworld.sim.StepStatus
import com.irfan.kidsvirtualworld.sim.UiState
import com.irfan.kidsvirtualworld.ui.theme.Blue
import com.irfan.kidsvirtualworld.ui.theme.Green
import com.irfan.kidsvirtualworld.ui.theme.Ink
import com.irfan.kidsvirtualworld.ui.theme.InkSoft
import com.irfan.kidsvirtualworld.ui.theme.Orange
import com.irfan.kidsvirtualworld.ui.theme.PeachSoft
import com.irfan.kidsvirtualworld.ui.theme.Pink
import com.irfan.kidsvirtualworld.ui.theme.YellowSoft
import com.irfan.kidsvirtualworld.util.Formats

@Composable
fun HomeScreen(
    ui: UiState,
    onPlay: (Int) -> Unit,
    onDownload: (Int) -> Unit,
    onOpenGallery: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("কিডস ভার্চুয়াল ওয়ার্ল্ড", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "রঙধনু গ্রাম • প্রতিদিন একটি নতুন গল্প • সম্পূর্ণ অফলাইন",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
            }
        }

        if (ui.catchUpNote.isNotEmpty()) {
            item {
                SectionCard(color = Color(0xFFD8F3E3)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🔔", fontSize = 22.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(ui.catchUpNote, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink, lineHeight = 21.sp)
                    }
                }
            }
        }

        if (ui.movieJob.active) {
            item { MovieJobCard(ui.movieJob) }
        }

        item { TodayCard(ui, onPlay, onDownload) }
        item { ProgressCard(ui) }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("সম্পন্ন", Formats.bn(ui.finishedCount), Green, Modifier.weight(1f))
                StatCard("স্বয়ংক্রিয়ভাবে শেষ", Formats.bn(ui.autoDoneCount), Blue, Modifier.weight(1f))
            }
        }

        item {
            SectionCard {
                Text("কীভাবে চলে", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "প্রতিদিন একটি ধাপ খুলবে। ফোন বন্ধ থাকলে বা অ্যাপ না খুললে, পরে অ্যাপ খুললেই বাদ পড়া ধাপগুলো নিজে থেকে শেষ হয়ে যায় আর প্রতিটির ভিডিও তৈরি হয়। কোনো ধাপ হারায় না, আর একই ধাপ দুইবার হয় না।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
                Spacer(Modifier.height(12.dp))
                BigButton(
                    text = "সব ভিডিও দেখুন",
                    onClick = onOpenGallery,
                    modifier = Modifier.fillMaxWidth(),
                    color = PeachSoft,
                    contentColor = Ink
                )
            }
        }
    }
}

@Composable
private fun MovieJobCard(job: MovieJobState) {
    SectionCard(color = Color(0xFFE3F1FD)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🎬", fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "ভিডিও তৈরি হচ্ছে: ধাপ ${Formats.bn(job.day)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Text(
                    "বাকি আছে ${Formats.bn(Math.max(0, job.total - job.index))}টি ভিডিও • এই ভিডিও ${Formats.bn((job.progress * 100).toInt())}%",
                    fontSize = 13.sp,
                    color = InkSoft
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { job.progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(12.dp),
            color = Blue,
            trackColor = Color(0xFFC7E2F8),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
private fun TodayCard(ui: UiState, onPlay: (Int) -> Unit, onDownload: (Int) -> Unit) {
    val rec = ui.todayRecord
    val step = ui.todayStep
    val day = ui.todayDay
    val busy = ui.movieJob.active && ui.movieJob.day == day

    SectionCard(color = CardWhiteForToday) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("আজকের ধাপ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Orange)
            Spacer(Modifier.weight(1f))
            val pill = when {
                rec == null -> Triple("প্রস্তুত হচ্ছে…", YellowSoft, Ink)
                rec.status == StepStatus.DONE && rec.movieReady -> Triple("সম্পন্ন ✓", Color(0xFFD8F3E3), Ink)
                rec.status == StepStatus.DONE -> Triple("দেখা শেষ ✓", Color(0xFFD8F3E3), Ink)
                rec.status == StepStatus.AUTO_DONE -> Triple("স্বয়ংক্রিয়ভাবে শেষ ✓", Color(0xFFD8F3E3), Ink)
                rec.status == StepStatus.MISSED -> Triple("বাদ পড়েছে", Color(0xFFFFE0D6), Ink)
                else -> Triple("এখনই দেখুন!", PeachSoft, Ink)
            }
            StatusPill(pill.first, pill.second, pill.third)
        }
        Spacer(Modifier.height(6.dp))
        Text("ধাপ ${Formats.bn(day)} / ${Formats.bn(ui.totalDays)}", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        if (step != null) {
            Spacer(Modifier.height(4.dp))
            Text(step.titleBn, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink, lineHeight = 26.sp)
            Spacer(Modifier.height(4.dp))
            Text("লক্ষ্য: ${step.goalBn}", fontSize = 15.sp, color = InkSoft, lineHeight = 21.sp)
            Spacer(Modifier.height(10.dp))
            LearningBox(step.learningEn, step.learningBn)
            Spacer(Modifier.height(8.dp))
            Text(
                "প্রায় ${Formats.minutesBn(step.totalDurationSec)} গল্পের সময় • ${Formats.bn(step.scenes.size)}টি দৃশ্য",
                fontSize = 13.sp,
                color = InkSoft
            )
        } else {
            Spacer(Modifier.height(8.dp))
            Text("প্রথম ধাপটি প্রস্তুত হচ্ছে… এক মুহূর্ত অপেক্ষা করুন।", fontSize = 15.sp, color = InkSoft)
        }
        Spacer(Modifier.height(14.dp))

        if (rec != null && rec.status != StepStatus.MISSED) {
            BigButton(
                text = if (rec.status == StepStatus.TODAY) "গল্প দেখুন (এখনই)" else "গল্প আবার দেখুন",
                onClick = { onPlay(day) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (rec != null && rec.isFinished) {
            Spacer(Modifier.height(10.dp))
            when {
                rec.movieReady -> BigButton(
                    text = "ভিডিও ডাউনলোড করুন (${Formats.size(rec.movieBytes)})",
                    onClick = { onDownload(day) },
                    modifier = Modifier.fillMaxWidth(),
                    color = Green
                )
                busy -> {
                    Text(
                        "এই ধাপের ভিডিও তৈরি হচ্ছে… ${Formats.bn((ui.movieJob.progress * 100).toInt())}%",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Blue
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { ui.movieJob.progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(12.dp),
                        color = Blue,
                        trackColor = Color(0xFFC7E2F8),
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("অ্যাপ খোলা রাখুন। ভিডিও তৈরি হলেই এখানে ডাউনলোড বাটন আসবে।", fontSize = 13.sp, color = InkSoft)
                }
                else -> Text("ভিডিও পালাক্রমে তৈরি হবে…", fontSize = 14.sp, color = InkSoft)
            }
        }
    }
}

private val CardWhiteForToday = com.irfan.kidsvirtualworld.ui.theme.CardWhite

@Composable
private fun ProgressCard(ui: UiState) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("অগ্রগতি", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            Text(
                "ধাপ ${Formats.bn(ui.todayDay)} / ${Formats.bn(ui.totalDays)}",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Orange
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { (ui.finishedCount / ui.totalDays.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(16.dp),
            color = Orange,
            trackColor = Color(0xFFFFE7C8),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "শেষ হয়েছে ${Formats.bn(ui.finishedCount)}টি ধাপ • বাকি ${Formats.bn(ui.totalDays - ui.finishedCount)}টি",
            fontSize = 14.sp,
            color = InkSoft
        )
        if (ui.finishedCount >= ui.totalDays) {
            Spacer(Modifier.height(6.dp))
            Text("🎉 ১০০০ ধাপের পুরো গল্প শেষ! অভিনন্দন!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Pink)
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    SectionCard(modifier = modifier) {
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = accent)
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkSoft, lineHeight = 17.sp)
    }
}
