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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irfan.kidsvirtualworld.BuildConfig
import com.irfan.kidsvirtualworld.sim.UiState
import com.irfan.kidsvirtualworld.ui.theme.Blue
import com.irfan.kidsvirtualworld.ui.theme.Green
import com.irfan.kidsvirtualworld.ui.theme.Ink
import com.irfan.kidsvirtualworld.ui.theme.InkSoft
import com.irfan.kidsvirtualworld.ui.theme.Orange
import com.irfan.kidsvirtualworld.ui.theme.PeachSoft
import com.irfan.kidsvirtualworld.ui.theme.YellowSoft
import com.irfan.kidsvirtualworld.util.Formats
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    ui: UiState,
    onVoiceOn: (Boolean) -> Unit,
    onSpeed: (Float) -> Unit,
    onCatchUpOn: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("সেটিংস", style = MaterialTheme.typography.headlineMedium)
                Text("সবকিছু অফলাইনে চলে। কোনো অ্যাকাউন্ট নেই, কোনো খরচ নেই।", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            }
        }

        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ইংরেজি ভয়েস চালু", style = MaterialTheme.typography.titleMedium)
                        Text("গল্পের চরিত্ররা ইংরেজিতে কথা বলবে, নিচে ইংরেজি সাবটাইটেলও থাকবে।", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = ui.settings.voiceOn,
                        onCheckedChange = onVoiceOn,
                        colors = SwitchDefaults.colors(checkedTrackColor = Green)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Surface(color = YellowSoft, shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("ভয়েসের অবস্থা: ${ui.ttsStatus}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                        if (ui.ttsInfo.isNotBlank()) {
                            Text(ui.ttsInfo, fontSize = 13.sp, color = InkSoft)
                        }
                        Text(
                            "ভয়েস ফোনের নিজের Text-to-Speech থেকে আসে। ফোনে ইংরেজি ভয়েস না থাকলে Settings → Text-to-speech থেকে ডাউনলোড করে নিন (একবারই, ইন্টারনেট দিয়ে)।",
                            fontSize = 12.sp,
                            color = InkSoft,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        item {
            SectionCard {
                Text("গল্পের গতি", style = MaterialTheme.typography.titleMedium)
                Text("গলা কতটা দ্রুত বলবে (গল্পের সময় একই থাকবে)।", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.8f to "ধীর", 1.0f to "স্বাভাবিক", 1.2f to "দ্রুত").forEach { (value, label) ->
                        val selected = (ui.settings.speed * 10).roundToInt() == (value * 10).roundToInt()
                        Surface(
                            onClick = { onSpeed(value) },
                            modifier = Modifier.weight(1f),
                            color = if (selected) Orange else PeachSoft,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                            ) {
                                Text(label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Ink)
                                Text(
                                    "${Formats.bn(String.format(java.util.Locale.US, "%.1f", value))}x",
                                    fontSize = 12.sp,
                                    color = if (selected) Color.White else InkSoft
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("স্বয়ংক্রিয় Catch-up", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "ফোন বন্ধ থাকার দিনগুলো পরের বার অ্যাপ খুললেই নিজে থেকে শেষ হবে আর ভিডিও তৈরি হবে। বন্ধ রাখলে ধাপগুলো 'বাদ পড়েছে' হিসেবে থাকবে — হারাবে না।",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = ui.settings.catchUpOn,
                        onCheckedChange = onCatchUpOn,
                        colors = SwitchDefaults.colors(checkedTrackColor = Green)
                    )
                }
            }
        }

        item {
            SectionCard {
                Text("স্টোরেজ", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                StorageRow("ভিডিও (MP4)", Formats.size(ui.storageMoviesBytes), Blue)
                StorageRow("ধাপের তথ্য (JSON)", Formats.size(ui.storageStepsBytes), Orange)
                StorageRow("মোট ব্যবহার", Formats.size(ui.storageMoviesBytes + ui.storageStepsBytes), Ink)
                Spacer(Modifier.height(6.dp))
                Text(
                    "অ্যাপ নিজে থেকে কোনো ভিডিও মোছে না। মোছেন শুধু আপনি, ফাইল ম্যানেজার থেকে। ডাউনলোড করা কপি থাকে Downloads/KidsVirtualWorld ফোল্ডারে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }
        }

        item {
            SectionCard {
                Text("অ্যাপ সম্পর্কে", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text("কিডস ভার্চুয়াল ওয়ার্ল্ড", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("সংস্করণ ${BuildConfig.VERSION_NAME} (${Formats.bn(BuildConfig.VERSION_CODE)})", fontSize = 13.sp, color = InkSoft)
                Spacer(Modifier.height(6.dp))
                Text("মালিক: মোঃ ইরফান আহমেদ রাব্বে", fontSize = 14.sp, color = Ink)
                Text("১০০০ ধাপের গল্প • প্রতিদিন ১টি ধাপ • প্রতিটি ধাপ ২০–২৫ মিনিটের গল্প", fontSize = 13.sp, color = InkSoft)
                Spacer(Modifier.height(6.dp))
                Text("✔ কোনো অ্যাকাউন্ট নেই\n✔ কোনো সার্ভার নেই\n✔ কোনো টাকা লাগে না\n✔ ইন্টারনেট ছাড়াই চলে", fontSize = 14.sp, color = Ink, lineHeight = 22.sp)
            }
        }
    }
}

@Composable
private fun StorageRow(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 15.sp, color = Ink, modifier = Modifier.weight(1f))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
