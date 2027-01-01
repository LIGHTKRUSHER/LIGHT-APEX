package com.lightapex.omni.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.provider.Settings
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lightapex.omni.ApexStrings
import com.lightapex.omni.ApexViewModel
import java.util.Locale
import kotlin.math.roundToInt

internal fun openApexSettings(ctx: Context, action: String, withPackage: Boolean) {
    try {
        val intent = Intent(action).apply {
            if (withPackage) data = Uri.parse("package:${ctx.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
    } catch (_: Throwable) {
        try {
            val fallback = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(fallback)
        } catch (_: Throwable) {
        }
    }
}

@Composable
internal fun WarningBox(text: String, color: Color = ApexColors.rose) {
    val shape = RoundedCornerShape(12.dp)
    Text(
        text = text,
        color = color,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.42f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    )
}

// ---------------------------------------------------------------------------
// Crosshair Aim Overlay
// ---------------------------------------------------------------------------

@Composable
fun CrosshairCard(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    val ctx = LocalContext.current
    NeonCard {
        CardHeader(
            title = s.tCrosshair,
            tag = s.tagCrosshair,
            icon = {
                Icon(
                    imageVector = Icons.Filled.GpsFixed,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.dCrosshair, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        Row(verticalAlignment = Alignment.CenterVertically) {
            TagPill(
                text = if (vm.crosshairEnabled) s.crosshairOn else s.crosshairOff,
                color = if (vm.crosshairEnabled) ApexColors.cyan else ApexColors.muted
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = vm.pkg,
                color = ApexColors.sky,
                fontSize = 10.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
        }

        if (!vm.overlayPermission) {
            WarningBox(s.crosshairPermNeeded)
            ApexTextButton(
                text = s.crosshairGrant,
                onClick = {
                    openApexSettings(ctx, Settings.ACTION_MANAGE_OVERLAY_PERMISSION, withPackage = true)
                },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp
            )
        }

        ApexButton(
            onClick = { vm.toggleCrosshair() },
            selected = !vm.crosshairEnabled,
            enabled = vm.crosshairEnabled || vm.overlayPermission,
            modifier = Modifier.fillMaxWidth(),
            height = 52.dp
        ) {
            Text(
                text = if (vm.crosshairEnabled) s.crosshairStop else s.crosshairStart,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = s.crosshairShapeLabel,
            color = ApexColors.muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        OptionGrid(
            columns = 4,
            options = listOf(
                GridOption("cross", s.crosshairShapeCross),
                GridOption("dot", s.crosshairShapeDot),
                GridOption("circle", s.crosshairShapeCircle),
                GridOption("x", s.crosshairShapeX)
            ),
            selectedValue = vm.crosshairShape,
            onClick = { vm.updateCrosshairShape(it) },
            buttonHeight = 44.dp
        )

        Text(
            text = s.crosshairColorLabel,
            color = ApexColors.muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        val palette = listOf("#00D2FF", "#22FF66", "#FF3B30", "#FFE600", "#FFFFFF", "#FF5CF4")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            palette.forEach { hex ->
                val selected = vm.crosshairColor.equals(hex, ignoreCase = true)
                val swatch = try {
                    Color(android.graphics.Color.parseColor(hex))
                } catch (_: Throwable) {
                    ApexColors.cyan
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(swatch)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) Color.White else ApexColors.border.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { vm.updateCrosshairColor(hex) }
                )
            }
        }

        LabeledSlider(
            label = s.crosshairGapLabel,
            value = vm.crosshairGap.toFloat(),
            valueRange = 0f..40f,
            steps = 0,
            valueText = "${vm.crosshairGap} px",
            onValueChange = { vm.updateCrosshairGap(it.roundToInt()) }
        )
        LabeledSlider(
            label = s.crosshairSizeLabel,
            value = vm.crosshairSize.toFloat(),
            valueRange = 4f..64f,
            steps = 0,
            valueText = "${vm.crosshairSize} dp",
            onValueChange = { vm.updateCrosshairSize(it.roundToInt()) }
        )
        LabeledSlider(
            label = s.crosshairOpacityLabel,
            value = vm.crosshairOpacity.toFloat(),
            valueRange = 10f..100f,
            steps = 0,
            valueText = "${vm.crosshairOpacity}%",
            onValueChange = { vm.updateCrosshairOpacity(it.roundToInt()) }
        )

        ApexDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.crosshairTargetOnlyTitle,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = s.crosshairTargetOnlySub,
                    color = ApexColors.muted,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            NeonSwitch(
                checked = vm.crosshairTargetOnly,
                onCheckedChange = { vm.updateCrosshairTargetOnly(it) }
            )
        }

        if (vm.crosshairTargetOnly && !vm.usageAccess) {
            WarningBox(s.crosshairUsageHint, ApexColors.pink)
            ApexTextButton(
                text = "${s.grantLabel} ${s.permUsage}",
                onClick = {
                    openApexSettings(ctx, Settings.ACTION_USAGE_ACCESS_SETTINGS, withPackage = false)
                },
                modifier = Modifier.fillMaxWidth(),
                height = 44.dp
            )
        }

        LearnMoreLink(text = s.learnMore) { onLearn(s.learnCrosshairTitle, s.learnCrosshairBody) }
    }
}

// ---------------------------------------------------------------------------
// Gyro & Touch Input Lab
// ---------------------------------------------------------------------------

@Composable
fun InputLabCard(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    NeonCard {
        CardHeader(
            title = s.tInputLab,
            tag = s.tagInputLab,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Sensors,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.dInputLab, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        ApexTextButton(
            text = if (vm.gyroRunning) s.gyroRunning else s.gyroTest,
            onClick = { vm.startGyroTest() },
            selected = true,
            enabled = !vm.gyroRunning,
            modifier = Modifier.fillMaxWidth(),
            height = 48.dp
        )

        vm.gyroError?.let { err ->
            WarningBox(err)
        }

        vm.gyroResult?.let { r ->
            Column(modifier = Modifier.fillMaxWidth()) {
                InfoRow(s.gyroSamplesLabel, r.samples.toString())
                ApexDivider()
                InfoRow(s.gyroRateLabel, String.format(Locale.US, "%.1f Hz", r.hz))
                ApexDivider()
                InfoRow(s.gyroJitterLabel, String.format(Locale.US, "%.2f ms", r.jitterMs))
            }
            ApexTextButton(
                text = s.gyroReset,
                onClick = { vm.resetGyroTest() },
                modifier = Modifier.fillMaxWidth(),
                height = 40.dp
            )
        }

        ApexDivider()

        Text(
            text = s.touchPadTitle,
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Black
        )
        TouchTestPad(s)

        LearnMoreLink(text = s.learnMore) { onLearn(s.learnInputTitle, s.learnInputBody) }
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun TouchTestPad(s: ApexStrings) {
    var samples by remember { mutableStateOf(0) }
    var hz by remember { mutableStateOf(0f) }
    var startTime by remember { mutableStateOf(0L) }
    var endTime by remember { mutableStateOf(0L) }
    var active by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(shape)
            .background(ApexColors.inputBg)
            .border(1.dp, if (active) ApexColors.cyan else ApexColors.cardBorder, shape)
            .pointerInteropFilter { event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        samples = 0
                        hz = 0f
                        startTime = event.eventTime
                        endTime = event.eventTime
                        active = true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        samples += event.historySize + 1
                        endTime = event.eventTime
                        val elapsed = endTime - startTime
                        if (elapsed > 0L) {
                            hz = (samples - 1).coerceAtLeast(0) * 1000f / elapsed
                        }
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        active = false
                    }
                }
                true
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp)
        ) {
            if (samples > 0) {
                Text(
                    text = String.format(Locale.US, "%.0f Hz", hz),
                    color = ApexColors.cyan,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${s.touchSamplesLabel}: $samples",
                    color = ApexColors.muted,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = s.touchPadHint,
                color = ApexColors.muted,
                fontSize = 10.5.sp,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        ApexTextButton(
            text = s.touchReset,
            onClick = {
                samples = 0
                hz = 0f
                startTime = 0L
                endTime = 0L
                active = false
            },
            modifier = Modifier.width(150.dp),
            height = 38.dp
        )
    }
}

// ---------------------------------------------------------------------------
// Bufferbloat & Loaded-Latency Test
// ---------------------------------------------------------------------------

@Composable
fun BufferbloatCard(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    NeonCard {
        CardHeader(
            title = s.tBufferbloat,
            tag = s.tagBufferbloat,
            icon = {
                Icon(
                    imageVector = Icons.Filled.NetworkCheck,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.dBufferbloat, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        if (vm.bbRunning) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                progress = (vm.bbProgress / 100f).coerceIn(0f, 1f),
                color = ApexColors.cyan,
                trackColor = ApexColors.border.copy(alpha = 0.25f)
            )
            Text(
                text = s.bbStage(vm.bbStage),
                color = ApexColors.sky,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            ApexTextButton(
                text = s.bbStop,
                onClick = { vm.cancelBufferbloatTest() },
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp
            )
        } else {
            ApexButton(
                onClick = { vm.startBufferbloatTest() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp
            ) {
                Text(
                    text = s.bbStart,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
            }
        }

        vm.bbError?.let { err ->
            WarningBox("ERR: $err")
        }

        vm.bbResult?.let { r ->
            ApexDivider()
            Column(modifier = Modifier.fillMaxWidth()) {
                InfoRow(s.bbIdle, "${r.idleMs} ms")
                ApexDivider()
                InfoRow(s.bbDownLoaded, "${r.downloadLatencyMs} ms")
                ApexDivider()
                InfoRow(s.bbUpLoaded, "${r.uploadLatencyMs} ms")
                ApexDivider()
                InfoRow(s.bbDownSpeed, "${r.downloadMbps} Mbps")
                ApexDivider()
                InfoRow(s.bbUpSpeed, "${r.uploadMbps} Mbps")
                ApexDivider()
                InfoRow(s.bbAdded, "+${r.addedMs} ms")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.bbGrade,
                    color = ApexColors.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = r.grade,
                    color = gradeColor(r.grade),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        LearnMoreLink(text = s.learnMore) { onLearn(s.learnBufferbloatTitle, s.learnBufferbloatBody) }
    }
}

private fun gradeColor(grade: String): Color = when (grade) {
    "A+", "A" -> Color(0xFF4ADE80)
    "B" -> ApexColors.cyan
    "C" -> Color(0xFFFACC15)
    else -> ApexColors.rose
}

// ---------------------------------------------------------------------------
// Network Signal Inspector
// ---------------------------------------------------------------------------

@Composable
fun SignalInspectorCard(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        vm.refreshSignal()
    }
    LaunchedEffect(Unit) {
        if (vm.signalSnapshot == null && !vm.signalLoading) vm.refreshSignal()
    }
    NeonCard {
        CardHeader(
            title = s.tSignal,
            tag = s.tagSignal,
            icon = {
                Icon(
                    imageVector = Icons.Filled.SignalCellularAlt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.dSignal, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ApexTextButton(
                text = s.sigGrant,
                onClick = {
                    val perms = mutableListOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.READ_PHONE_STATE
                    )
                    if (Build.VERSION.SDK_INT >= 33) {
                        perms.add(Manifest.permission.NEARBY_WIFI_DEVICES)
                    }
                    permLauncher.launch(perms.toTypedArray())
                },
                modifier = Modifier.weight(1f),
                height = 46.dp
            )
            ApexTextButton(
                text = s.sigRefresh,
                onClick = { vm.refreshSignal() },
                selected = true,
                modifier = Modifier.weight(1f),
                height = 46.dp
            )
        }

        val snap = vm.signalSnapshot
        if (vm.signalLoading && snap == null) {
            Text(
                text = s.signalLoadingText,
                color = ApexColors.muted,
                fontSize = 11.sp
            )
        }
        if (snap != null) {
            Column(modifier = Modifier.fillMaxWidth()) {
                InfoRow(s.sigConnection, snap.connection)
                ApexDivider()
                InfoRow(s.sigCarrier, snap.carrier)
                ApexDivider()
                InfoRow(s.sigNetworkType, snap.networkType)
                ApexDivider()
                InfoRow(s.sigSignalDbm, snap.signalDbm)
                ApexDivider()
                InfoRow(s.sigSignalLevel, snap.signalLevel)
                ApexDivider()
                InfoRow(s.sigWifiSsid, snap.wifiSsid)
                ApexDivider()
                InfoRow(s.sigWifiRssi, snap.wifiRssi)
                ApexDivider()
                InfoRow(s.sigWifiLink, snap.wifiLink)
                ApexDivider()
                InfoRow(s.sigWifiBand, snap.wifiBand)
            }
            if (snap.note.isNotBlank()) {
                Text(
                    text = snap.note,
                    color = ApexColors.muted,
                    fontSize = 10.5.sp,
                    lineHeight = 15.sp
                )
            }
        }

        LearnMoreLink(text = s.learnMore) { onLearn(s.learnSignalTitle, s.learnSignalBody) }
    }
}

// ---------------------------------------------------------------------------
// Match Firewall (VpnService)
// ---------------------------------------------------------------------------

@Composable
fun FirewallCard(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    val ctx = LocalContext.current
    val vpnLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            vm.startFirewall()
        } else {
            vm.showToast(s.fwDenied)
        }
    }
    NeonCard {
        CardHeader(
            title = s.tFirewall,
            tag = s.tagFirewall,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.dFirewall, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        Row(verticalAlignment = Alignment.CenterVertically) {
            TagPill(
                text = if (vm.firewallActive) s.fwActive else s.fwInactive,
                color = if (vm.firewallActive) ApexColors.cyan else ApexColors.muted
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = vm.pkg,
                color = ApexColors.sky,
                fontSize = 10.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
        }

        WarningBox(s.fwWarning)

        ApexButton(
            onClick = {
                if (vm.firewallActive) {
                    vm.stopFirewall()
                } else {
                    val prepare = try {
                        VpnService.prepare(ctx)
                    } catch (_: Throwable) {
                        null
                    }
                    if (prepare != null) {
                        vpnLauncher.launch(prepare)
                    } else {
                        vm.startFirewall()
                    }
                }
            },
            selected = !vm.firewallActive,
            modifier = Modifier.fillMaxWidth(),
            height = 52.dp
        ) {
            Text(
                text = if (vm.firewallActive) s.fwStop else s.fwStart,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
        }

        LearnMoreLink(text = s.learnMore) { onLearn(s.learnFirewallTitle, s.learnFirewallBody) }
    }
}

// ---------------------------------------------------------------------------
// Battery Care Charge Limit (root-only)
// ---------------------------------------------------------------------------

@Composable
fun BatteryCareCard(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    NeonCard {
        CardHeader(
            title = s.tBatteryCare,
            tag = s.tagBatteryCare,
            icon = {
                Icon(
                    imageVector = Icons.Filled.BatteryChargingFull,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.dBatteryCare, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        if (!vm.rootAvailable) {
            WarningBox(s.batteryRootLocked)
        }

        LabeledSlider(
            label = s.batteryLimitLabel,
            value = vm.batteryLimit.toFloat(),
            valueRange = 60f..100f,
            steps = 0,
            valueText = "${vm.batteryLimit}%",
            onValueChange = { vm.updateBatteryLimit(it.roundToInt()) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ApexTextButton(
                text = s.batteryApply,
                onClick = { vm.applyBatteryLimit() },
                selected = true,
                enabled = vm.rootAvailable && vm.batteryLimit < 100,
                modifier = Modifier.weight(1f),
                height = 48.dp
            )
            ApexTextButton(
                text = s.batteryRestore,
                onClick = { vm.restoreBatteryLimit() },
                enabled = vm.rootAvailable,
                modifier = Modifier.weight(1f),
                height = 48.dp
            )
        }

        LearnMoreLink(text = s.learnMore) { onLearn(s.learnBatteryTitle, s.learnBatteryBody) }
    }
}
