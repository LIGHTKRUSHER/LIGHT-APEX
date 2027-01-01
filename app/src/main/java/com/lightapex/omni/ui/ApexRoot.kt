package com.lightapex.omni.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lightapex.omni.AppEntry
import com.lightapex.omni.ApexStrings
import com.lightapex.omni.ApexViewModel
import com.lightapex.omni.R
import com.lightapex.omni.Telemetry
import kotlinx.coroutines.delay

@Composable
fun ApexRoot(vm: ApexViewModel) {
    ApexTheme {
        val s = ApexStrings(vm.lang)
        var mainTab by rememberSaveable { mutableStateOf("game") }
        var gameSub by rememberSaveable { mutableStateOf("target") }
        var systemSub by rememberSaveable { mutableStateOf("thermal") }
        var tunerSub by rememberSaveable { mutableStateOf("game_mode") }
        var toolsSub by rememberSaveable { mutableStateOf("network") }
        var showPicker by remember { mutableStateOf(false) }
        var showLog by remember { mutableStateOf(false) }
        var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

        val onLearn: (String, String) -> Unit = { title, body -> infoDialog = title to body }

        val toast = vm.toastEvent
        LaunchedEffect(toast?.id) {
            if (toast != null) {
                delay(2600)
                vm.clearToast()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(ApexColors.bg, ApexColors.bgDeep, ApexColors.bg)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                ApexHeader(vm, s, onLog = { showLog = true })

                if (vm.busyAction != null) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(2.dp),
                        color = ApexColors.cyan,
                        trackColor = ApexColors.border.copy(alpha = 0.25f)
                    )
                }

                TelemetryStrip(vm.telemetry, s)

                when (mainTab) {
                    "game" -> SubTabs(
                        tabs = listOf(
                            "target" to s.subTarget,
                            "engine" to s.subEngine,
                            "driver" to s.subDriver,
                            "refresh" to s.subRefresh,
                            "render" to s.subRender
                        ),
                        selected = gameSub,
                        onSelect = { gameSub = it }
                    )
                    "system" -> SubTabs(
                        tabs = listOf(
                            "thermal" to s.subThermal,
                            "cache" to s.subCache,
                            "anim" to s.subAnim,
                            "display" to s.subDisplay
                        ),
                        selected = systemSub,
                        onSelect = { systemSub = it }
                    )
                    "tuner" -> SubTabs(
                        tabs = listOf(
                            "game_mode" to s.subTunerGame,
                            "driver" to s.subTunerDriver,
                            "power" to s.subTunerPower,
                            "sf_hwui" to s.subTunerSf,
                            "root_gpu" to s.subTunerRoot
                        ),
                        selected = tunerSub,
                        onSelect = { tunerSub = it }
                    )
                    "tools" -> SubTabs(
                        tabs = listOf(
                            "network" to s.subNetwork,
                            "auto" to s.subAutomation,
                            "script" to s.subScript,
                            "terminal" to s.subTerminal
                        ),
                        selected = toolsSub,
                        onSelect = { toolsSub = it }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (mainTab) {
                        "game" -> when (gameSub) {
                            "engine" -> EngineScreen(vm, s, onLearn)
                            "driver" -> DriverScreen(vm, s, onLearn)
                            "refresh" -> RefreshScreen(vm, s, onLearn)
                            "render" -> RenderScreen(vm, s, onLearn)
                            else -> TargetGameScreen(vm, s, onPickApp = { showPicker = true }, onLearn = onLearn)
                        }
                        "sensi" -> SensiScreen(vm, s, onLearn)
                        "system" -> when (systemSub) {
                            "cache" -> CacheScreen(vm, s, onLearn)
                            "anim" -> AnimationScreen(vm, s, onLearn)
                            "display" -> DisplayScreen(vm, s, onLearn)
                            else -> ThermalScreen(vm, s, onLearn)
                        }
                        "tuner" -> TunerScreen(vm, s, tunerSub, onLearn)
                        "tools" -> when (toolsSub) {
                            "auto" -> AutomationScreen(vm, s, onLearn)
                            "script" -> ScriptScreen(vm, s, onLearn)
                            "terminal" -> TerminalScreen(vm, s, onLearn)
                            else -> NetworkScreen(vm, s, onLearn)
                        }
                        else -> AboutScreen(vm, s)
                    }
                }

                ApexBottomBar(
                    selected = mainTab,
                    s = s,
                    onSelect = { mainTab = it }
                )
            }

            if (toast != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, bottom = 92.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .shadow(12.dp, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF160F3D))
                            .border(1.dp, ApexColors.pink.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 11.dp)
                    ) {
                        Text(
                            text = toast.message,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        infoDialog?.let { (title, body) ->
            AlertDialog(
                onDismissRequest = { infoDialog = null },
                containerColor = ApexColors.card,
                titleContentColor = ApexColors.cyan,
                textContentColor = ApexColors.desc,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                },
                text = {
                    Text(text = body, fontSize = 12.5.sp, lineHeight = 19.sp)
                },
                confirmButton = {
                    TextButton(onClick = { infoDialog = null }) {
                        Text(
                            text = s.close,
                            color = ApexColors.cyan,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            )
        }

        if (vm.showUpdateDialog) {
            val s2 = s
            AlertDialog(
                onDismissRequest = { vm.dismissUpdateDialog() },
                containerColor = ApexColors.card,
                titleContentColor = ApexColors.cyan,
                textContentColor = ApexColors.desc,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                        text = s2.updateTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                },
                text = {
                    Column(modifier = Modifier.width(260.dp)) {
                        Text(
                            text = s2.updateMsg(vm.latestVersion),
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp
                        )
                        if (vm.changelog.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = s2.whatsNew,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ApexColors.cyan,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 160.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = vm.changelog,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = ApexColors.desc
                                )
                            }
                        }
                        if (vm.downloadStatus.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = vm.downloadStatus,
                                fontSize = 11.sp,
                                color = ApexColors.muted,
                                lineHeight = 16.sp
                            )
                        }
                        if (vm.downloadProgress > 0 && vm.downloadProgress < 100) {
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                progress = vm.downloadProgress / 100f,
                                color = ApexColors.cyan,
                                trackColor = ApexColors.border.copy(alpha = 0.25f)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !vm.isDownloading,
                        onClick = {
                            if (vm.downloadProgress == 100 && !vm.isDownloading) {
                                vm.openInstaller()
                            } else {
                                vm.downloadApk(vm.downloadUrl)
                            }
                        }
                    ) {
                        Text(
                            text = when {
                                vm.isDownloading -> s2.updateBusy
                                vm.downloadProgress == 100 -> s2.updateOpenInstaller
                                else -> s2.updateDownload
                            },
                            color = ApexColors.cyan,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { vm.dismissUpdateDialog() }) {
                        Text(
                            text = s2.close,
                            color = ApexColors.rose,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            )
        }

        if (showLog) {
            LogDialog(vm, s, onClose = { showLog = false })
        }

        if (showPicker) {
            AppPickerDialog(vm, s, onClose = { showPicker = false })
        }
    }
}

@Composable
private fun ApexHeader(vm: ApexViewModel, s: ApexStrings, onLog: () -> Unit) {
    val t = vm.telemetry
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .border(
                    2.dp,
                    Brush.linearGradient(listOf(ApexColors.pink, ApexColors.cyan)),
                    CircleShape
                )
                .padding(2.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.itachi_moon),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "LIGHT APEX",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                maxLines = 1
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = s.subtitle,
                color = ApexColors.muted,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HeaderChip(
                    text = if (vm.lang == "en") "EN" else "ID",
                    color = ApexColors.sky,
                    onClick = { vm.toggleLang() }
                )
                HeaderChip(
                    text = s.logLabel,
                    color = ApexColors.pink,
                    onClick = onLog
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            val (badgeText, badgeColor) = when {
                t.accessMode.startsWith("ROOT") -> s.badgeRoot to ApexColors.cyan
                t.accessMode.startsWith("SHIZUKU (") -> s.badgeShizuku to Color(0xFF34D399)
                t.accessMode.startsWith("SHIZUKU LOCKED") -> s.badgeLocked to Color(0xFFFBBF24)
                else -> s.badgeNoShizuku to ApexColors.rose
            }
            HeaderChip(
                text = badgeText,
                color = badgeColor,
                onClick = { vm.requestShizuku() }
            )
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(badgeColor)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = t.soc.ifBlank { s.socScanning },
                    color = ApexColors.muted,
                    fontSize = 8.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(82.dp)
                )
            }
        }
    }
}

@Composable
private fun HeaderChip(
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
private fun TelemetryStrip(t: Telemetry, s: ApexStrings) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TelemetryBox(
                label = s.tempLabel,
                value = if (t.tempC == "--") "--" else "${t.tempC}°C",
                color = ApexColors.pink,
                modifier = Modifier.weight(1f)
            )
            TelemetryBox(
                label = s.ramLabel,
                value = if (t.ramFreeMb >= 0) "${t.ramFreeMb} MB" else "--",
                color = ApexColors.cyan,
                modifier = Modifier.weight(1f)
            )
            TelemetryBox(
                label = s.hzLabel,
                value = if (t.hz > 0) "${t.hz}Hz" else "--",
                color = ApexColors.sky,
                modifier = Modifier.weight(1f)
            )
            TelemetryBox(
                label = s.ptrLabel,
                value = t.ptr,
                color = ApexColors.pink,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${t.soc} • ${t.gpu}",
                color = ApexColors.muted.copy(alpha = 0.85f),
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TelemetryBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(ApexColors.card, ApexColors.card2)))
            .border(1.dp, color.copy(alpha = 0.32f), shape)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            color = ApexColors.muted,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SubTabs(
    tabs: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { (key, label) ->
            val active = key == selected
            val shape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(
                        if (active) {
                            Brush.horizontalGradient(listOf(ApexColors.border, ApexColors.cyan))
                        } else {
                            Brush.linearGradient(listOf(ApexColors.card, ApexColors.card2))
                        }
                    )
                    .border(
                        1.dp,
                        if (active) ApexColors.selectedBorder else ApexColors.cardBorder,
                        shape
                    )
                    .clickable { onSelect(key) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    text = label,
                    color = if (active) Color.White else ApexColors.muted,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ApexBottomBar(
    selected: String,
    s: ApexStrings,
    onSelect: (String) -> Unit
) {
    val items: List<Triple<String, String, ImageVector>> = listOf(
        Triple("game", s.navGame, Icons.Filled.SportsEsports),
        Triple("sensi", s.navSensi, Icons.Filled.TouchApp),
        Triple("system", s.navSystem, Icons.Filled.Settings),
        Triple("tuner", s.navTuner, Icons.Filled.Tune),
        Triple("tools", s.navTools, Icons.Filled.Build),
        Triple("about", s.navAbout, Icons.Filled.Person)
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xF2050318))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ApexColors.border.copy(alpha = 0.3f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { (key, label, icon) ->
                val active = key == selected
                val shape = RoundedCornerShape(14.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(
                            if (active) ApexColors.border.copy(alpha = 0.22f) else Color.Transparent
                        )
                        .border(
                            1.dp,
                            if (active) ApexColors.pink.copy(alpha = 0.55f) else Color.Transparent,
                            shape
                        )
                        .clickable { onSelect(key) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (active) ApexColors.cyan else ApexColors.muted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = label,
                        color = if (active) Color.White else ApexColors.muted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LogDialog(vm: ApexViewModel, s: ApexStrings, onClose: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val logs = vm.logLines
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(22.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .clip(shape)
                    .background(Brush.linearGradient(listOf(ApexColors.card, ApexColors.card2)))
                    .border(1.dp, ApexColors.border.copy(alpha = 0.6f), shape)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.logTitle,
                        color = ApexColors.cyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ApexColors.card2)
                            .border(1.dp, ApexColors.cardBorder, CircleShape)
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = s.close,
                            tint = ApexColors.muted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 360.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ApexColors.inputBg)
                        .border(1.dp, ApexColors.cardBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(logs) { entry ->
                        Text(
                            text = entry.message,
                            color = if (entry.isError) ApexColors.rose else ApexColors.text,
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ApexTextButton(
                        text = s.copy,
                        onClick = {
                            clipboard.setText(AnnotatedString(logs.joinToString("\n") { it.message }))
                            vm.showToast(s.logCopied)
                        },
                        modifier = Modifier.weight(1f),
                        height = 46.dp
                    )
                    ApexTextButton(
                        text = s.clear,
                        onClick = { vm.clearLog() },
                        modifier = Modifier.weight(1f),
                        height = 46.dp,
                        textColor = ApexColors.rose,
                        borderColor = ApexColors.rose.copy(alpha = 0.45f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AppPickerDialog(vm: ApexViewModel, s: ApexStrings, onClose: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var customPkg by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        if (!vm.appsLoaded) vm.reloadApps()
    }
    val filtered = remember(vm.apps, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) vm.apps
        else vm.apps.filter { it.name.lowercase().contains(q) || it.pkg.lowercase().contains(q) }
    }
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(22.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .clip(shape)
                    .background(Brush.linearGradient(listOf(ApexColors.card, ApexColors.card2)))
                    .border(1.dp, ApexColors.border.copy(alpha = 0.6f), shape)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.appPickerTitle,
                        color = ApexColors.cyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ApexColors.card2)
                            .border(1.dp, ApexColors.cardBorder, CircleShape)
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = s.close,
                            tint = ApexColors.muted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                ApexTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = s.appSearchPlaceholder,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = ApexColors.muted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ApexTextField(
                        value = customPkg,
                        onValueChange = { customPkg = it.trim() },
                        modifier = Modifier.weight(1f),
                        placeholder = s.customPkgPlaceholder,
                        singleLine = true,
                        monospace = true,
                        keyboardType = KeyboardType.Uri
                    )
                    ApexTextButton(
                        text = s.setLabel,
                        onClick = {
                            if (vm.selectCustomApp(customPkg)) onClose()
                        },
                        selected = true,
                        modifier = Modifier.width(74.dp),
                        height = 54.dp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 180.dp, max = 400.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ApexColors.inputBg)
                        .border(1.dp, ApexColors.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    when {
                        !vm.appsLoaded -> {
                            Text(
                                text = s.loadingApps,
                                color = ApexColors.muted,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                            )
                        }
                        filtered.isEmpty() -> {
                            Text(
                                text = s.noApps,
                                color = ApexColors.muted,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                            )
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(filtered, key = { it.pkg }) { app ->
                                    AppPickerRow(app, s) {
                                        vm.selectApp(app.name, app.pkg)
                                        onClose()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPickerRow(app: AppEntry, s: ApexStrings, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ApexColors.card)
            .border(1.dp, ApexColors.cardBorder.copy(alpha = 0.6f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(pkg = app.pkg, size = 38.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.name,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = app.pkg,
                color = ApexColors.sky,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (app.isGame) {
            Spacer(Modifier.width(6.dp))
            TagPill(text = s.gameBadge, color = ApexColors.pink)
        }
    }
}
