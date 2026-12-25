package com.irfan.kidsvirtualworld.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irfan.kidsvirtualworld.sim.StepRecord
import com.irfan.kidsvirtualworld.sim.StepStatus
import com.irfan.kidsvirtualworld.sim.UiState
import com.irfan.kidsvirtualworld.ui.theme.Blue
import com.irfan.kidsvirtualworld.ui.theme.Green
import com.irfan.kidsvirtualworld.ui.theme.Ink
import com.irfan.kidsvirtualworld.ui.theme.InkSoft
import com.irfan.kidsvirtualworld.ui.theme.LineSoft
import com.irfan.kidsvirtualworld.ui.theme.Orange
import com.irfan.kidsvirtualworld.ui.theme.PeachSoft
import com.irfan.kidsvirtualworld.ui.theme.YellowSoft
import com.irfan.kidsvirtualworld.util.Formats
import java.io.File

@Composable
fun GalleryScreen(
    ui: UiState,
    onDownload: (Int) -> Unit,
    onCompleteMissed: (Int) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("সব ভিডিও", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${Formats.bn(ui.records.size)}টি ধাপ • ভিডিওর আকার ${Formats.size(ui.storageMoviesBytes)} • সব ফোনেই সেভ থাকে",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
            }
        }
        if (ui.records.isEmpty()) {
            item {
                SectionCard {
                    Text("এখনো কোনো ধাপ নেই", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("আজকের ধাপ খুললেই এখানে দেখা যাবে।", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                }
            }
        }
        items(ui.records, key = { it.day }) { rec ->
            VideoCard(
                rec = rec,
                job = ui.movieJob,
                thumbFile = File(context.filesDir, "movies/thumbs/" + String.format(java.util.Locale.US, "step_%04d.jpg", rec.day)),
                onDownload = { onDownload(rec.day) },
                onCompleteMissed = { onCompleteMissed(rec.day) }
            )
        }
    }
}

@Composable
private fun VideoCard(
    rec: StepRecord,
    job: com.irfan.kidsvirtualworld.sim.MovieJobState,
    thumbFile: File,
    onDownload: () -> Unit,
    onCompleteMissed: () -> Unit
) {
    val thumb = rememberThumb(thumbFile)
    SectionCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .width(84.dp)
                    .height(149.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PeachSoft)
                    .border(1.5.dp, LineSoft, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (thumb != null) {
                    Image(
                        bitmap = thumb,
                        contentDescription = "ধাপ ${rec.day}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎬", fontSize = 24.sp)
                        Text("ধাপ ${Formats.bn(rec.day)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkSoft)
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("ধাপ ${Formats.bn(rec.day)} / ${Formats.bn(1000)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Orange)
                Text(
                    rec.titleBn,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 22.sp
                )
                Spacer(Modifier.height(5.dp))
                val label: String
                val pillColor: Color
                when (rec.status) {
                    StepStatus.AUTO_DONE -> {
                        label = "স্বয়ংক্রিয়ভাবে শেষ হয়েছে • ${Formats.bnDate(rec.date)}"
                        pillColor = Color(0xFFD8F3E3)
                    }
                    StepStatus.DONE -> {
                        label = "সম্পন্ন • ${Formats.bnDate(rec.completedDate.ifBlank { rec.date })}"
                        pillColor = Color(0xFFD8F3E3)
                    }
                    StepStatus.MISSED -> {
                        label = "বাদ পড়েছে • ${Formats.bnDate(rec.date)}"
                        pillColor = Color(0xFFFFE0D6)
                    }
                    else -> {
                        label = "আজকের ধাপ • ${Formats.bnDate(rec.date)}"
                        pillColor = YellowSoft
                    }
                }
                StatusPill(label, pillColor, Ink)
                Spacer(Modifier.height(6.dp))
                val busy = job.active && job.day == rec.day
                val info = StringBuilder()
                info.append("প্রায় ").append(Formats.minutesBn(rec.durationSec))
                if (rec.movieReady) info.append(" • ").append(Formats.size(rec.movieBytes))
                else if (busy) info.append(" • ভিডিও তৈরি হচ্ছে ${Formats.bn((job.progress * 100).toInt())}%")
                else if (rec.status == StepStatus.MISSED) info.append(" • ভিডিও নেই")
                Text(info.toString(), fontSize = 13.sp, color = InkSoft)

                Spacer(Modifier.height(8.dp))
                when {
                    rec.movieReady -> BigButton(
                        text = if (rec.exported) "আবার ডাউনলোড ✓" else "ভিডিও ডাউনলোড",
                        onClick = onDownload,
                        modifier = Modifier.fillMaxWidth(),
                        color = if (rec.exported) Green else Orange,
                        height = 46.dp
                    )
                    rec.status == StepStatus.MISSED -> BigButton(
                        text = "সম্পন্ন করুন",
                        onClick = onCompleteMissed,
                        modifier = Modifier.fillMaxWidth(),
                        color = Blue,
                        height = 46.dp
                    )
                    rec.isFinished -> Text("ভিডিও তৈরি হচ্ছে বা অপেক্ষায় আছে…", fontSize = 13.sp, color = Blue, fontWeight = FontWeight.SemiBold)
                    else -> Text("আজকের ধাপ — উপরে 'গল্প দেখুন' চাপুন", fontSize = 13.sp, color = InkSoft)
                }
            }
        }
    }
}

@Composable
private fun rememberThumb(file: File): ImageBitmap? {
    val stamp = if (file.exists()) file.lastModified() + file.length() else -1L
    return remember(file.path, stamp) {
        if (stamp > 0) {
            runCatching {
                BitmapFactory.decodeFile(file.path)?.asImageBitmap()
            }.getOrNull()
        } else null
    }
}
