package com.irfan.kidsvirtualworld.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.irfan.kidsvirtualworld.ui.theme.CardWhite
import com.irfan.kidsvirtualworld.ui.theme.Cream
import com.irfan.kidsvirtualworld.ui.theme.InkSoft
import com.irfan.kidsvirtualworld.ui.theme.Orange

private data class TabItem(val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem("হোম", Icons.Filled.Home),
    TabItem("গ্রাম", Icons.Filled.Place),
    TabItem("ভিডিও", Icons.Filled.PlayArrow),
    TabItem("চরিত্র", Icons.Filled.Face),
    TabItem("সেটিংস", Icons.Filled.Settings)
)

@Composable
fun AppRoot(vm: AppViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var playingDay by rememberSaveable { mutableIntStateOf(0) }
    var pendingDownload by remember { mutableIntStateOf(-1) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val day = pendingDownload
        pendingDownload = -1
        if (granted && day > 0) vm.download(day)
    }

    fun requestDownload(day: Int) {
        val needsPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingDownload = day
            permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            vm.download(day)
        }
    }

    LaunchedEffect(ui.message) {
        if (ui.message.isNotBlank()) {
            snackbarHostState.showSnackbar(ui.message)
            vm.clearMessage()
        }
    }

    if (playingDay > 0) {
        PlayerScreen(
            day = playingDay,
            vm = vm,
            voiceOn = ui.settings.voiceOn,
            speed = ui.settings.speed,
            onFinished = { vm.markWatched(it) },
            onExit = { playingDay = 0 }
        )
        return
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = CardWhite, tonalElevation = 4.dp) {
                tabs.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontSize = 12.sp, fontWeight = if (tab == index) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Orange,
                            selectedTextColor = Orange,
                            indicatorColor = com.irfan.kidsvirtualworld.ui.theme.PeachSoft,
                            unselectedIconColor = InkSoft,
                            unselectedTextColor = InkSoft
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> HomeScreen(
                    ui = ui,
                    onPlay = { day -> playingDay = day },
                    onDownload = { day -> requestDownload(day) },
                    onOpenGallery = { tab = 2 }
                )
                1 -> WorldScreen()
                2 -> GalleryScreen(
                    ui = ui,
                    onDownload = { day -> requestDownload(day) },
                    onCompleteMissed = { day -> vm.completeMissed(day) }
                )
                3 -> CharactersScreen(onSample = { vm.speakSample(it) })
                else -> SettingsScreen(
                    ui = ui,
                    onVoiceOn = { vm.setVoiceOn(it) },
                    onSpeed = { vm.setSpeed(it) },
                    onCatchUpOn = { vm.setCatchUpOn(it) }
                )
            }
        }
    }
}
