package com.lightapex.omni.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lightapex.omni.ApexStrings
import com.lightapex.omni.ApexViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun appLabelFor(ctx: Context, pkg: String): String = try {
    val pm = ctx.packageManager
    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
} catch (_: Throwable) {
    pkg
}

@Composable
fun AutomationScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    val ctx = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                ctx.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(vm.exportConfigText().toByteArray(Charsets.UTF_8))
                }
                vm.showToast(s.configExported)
            } catch (_: Throwable) {
                vm.showToast(s.configExportFailed)
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val text = ctx.contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    ?: ""
                vm.importConfigText(text)
            } catch (_: Throwable) {
                vm.showToast(s.configExportFailed)
            }
        }
    }

    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.tAuto,
                tag = s.tagAuto,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.dAuto, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)
            LearnMoreLink(text = s.learnMore) { onLearn(s.learnAutoTitle, s.learnAutoBody) }
        }

        PermissionsCard(vm, s, ctx)
        AutoDndCard(vm, s, ctx)
        PerGameCard(vm, s)
        FreezeCard(vm, s, ctx)
        AutoCompileCard(vm, s)
        ConfigCard(
            s = s,
            onExport = { exportLauncher.launch("light-apex-config.json") },
            onImport = { importLauncher.launch(arrayOf("application/json", "text/plain")) }
        )
        ShizukuHealthCard(vm, s, ctx)
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = ApexColors.muted,
                fontSize = 10.5.sp,
                lineHeight = 14.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        NeonSwitch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun PermissionRow(
    label: String,
    granted: Boolean,
    s: ApexStrings,
    onGrant: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        TagPill(
            text = if (granted) s.permGranted else s.permNotGranted,
            color = if (granted) ApexColors.cyan else ApexColors.rose
        )
        Spacer(Modifier.width(8.dp))
        ApexTextButton(
            text = s.grantLabel,
            onClick = onGrant,
            selected = !granted,
            modifier = Modifier.width(82.dp),
            height = 40.dp
        )
    }
}

@Composable
private fun PermissionsCard(vm: ApexViewModel, s: ApexStrings, ctx: Context) {
    NeonCard {
        CardHeader(
            title = s.permTitle,
            tag = s.tagPermissions,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.permDesc, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)
        PermissionRow(
            label = s.permOverlay,
            granted = vm.overlayPermission,
            s = s,
            onGrant = {
                openApexSettings(ctx, Settings.ACTION_MANAGE_OVERLAY_PERMISSION, withPackage = true)
            }
        )
        ApexDivider()
        PermissionRow(
            label = s.permUsage,
            granted = vm.usageAccess,
            s = s,
            onGrant = {
                openApexSettings(ctx, Settings.ACTION_USAGE_ACCESS_SETTINGS, withPackage = false)
            }
        )
        ApexDivider()
        PermissionRow(
            label = s.permDnd,
            granted = vm.dndPolicyAccess,
            s = s,
            onGrant = {
                openApexSettings(ctx, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS, withPackage = false)
            }
        )
    }
}

@Composable
private fun AutoDndCard(vm: ApexViewModel, s: ApexStrings, ctx: Context) {
    NeonCard {
        CardHeader(
            title = s.autoDndTitle,
            tag = s.tagGuard,
            icon = {
                Icon(
                    imageVector = Icons.Filled.NotificationsOff,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.autoDndSub, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)
        SwitchRow(
            title = s.autoDndTitle,
            subtitle = s.autoDndHint,
            checked = vm.autoDndEnabled,
            onChange = { vm.toggleAutoDnd(it) }
        )
        if (!vm.dndPolicyAccess) {
            ApexTextButton(
                text = "${s.grantLabel} ${s.permDnd}",
                onClick = {
                    openApexSettings(ctx, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS, withPackage = false)
                },
                modifier = Modifier.fillMaxWidth(),
                height = 42.dp
            )
        }
    }
}

@Composable
private fun PerGameCard(vm: ApexViewModel, s: ApexStrings) {
    NeonCard {
        CardHeader(
            title = s.perGameTitle,
            tag = "PER-GAME",
            icon = {
                Icon(
                    imageVector = Icons.Filled.Gamepad,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.perGameDesc, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        val shape = RoundedCornerShape(14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(ApexColors.inputBg)
                .border(1.dp, ApexColors.cardBorder, shape)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(pkg = vm.pkg, size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = vm.appName,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = vm.pkg,
                    color = ApexColors.sky,
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))
            TagPill(
                text = if (vm.currentPkgHasProfile) s.perGameHas else s.perGameNone,
                color = if (vm.currentPkgHasProfile) ApexColors.cyan else ApexColors.muted
            )
        }

        Text(
            text = s.perGameSavedCount(vm.perGameCount),
            color = ApexColors.muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )

        ApexTextButton(
            text = s.perGameSave,
            onClick = { vm.saveCurrentPerGameProfile() },
            selected = true,
            modifier = Modifier.fillMaxWidth(),
            height = 48.dp
        )
        ApexTextButton(
            text = s.perGameRemove,
            onClick = { vm.removeCurrentPerGameProfile() },
            enabled = vm.currentPkgHasProfile,
            modifier = Modifier.fillMaxWidth(),
            height = 44.dp,
            textColor = ApexColors.rose,
            borderColor = ApexColors.rose.copy(alpha = 0.45f)
        )

        ApexDivider()
        SwitchRow(
            title = s.autoProfilesTitle,
            subtitle = s.autoProfilesSub,
            checked = vm.autoProfilesEnabled,
            onChange = { vm.toggleAutoProfiles(it) }
        )
    }
}

@Composable
private fun FreezeCard(vm: ApexViewModel, s: ApexStrings, ctx: Context) {
    NeonCard {
        CardHeader(
            title = s.freezeTitle,
            tag = "FREEZE",
            icon = {
                Icon(
                    imageVector = Icons.Filled.Block,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.freezeDesc, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        ApexTextButton(
            text = "${s.freezeTarget} • ${vm.appName}",
            onClick = { vm.freezeTargetApp() },
            selected = true,
            modifier = Modifier.fillMaxWidth(),
            height = 48.dp
        )

        if (vm.frozenApps.isEmpty()) {
            Text(
                text = s.freezeEmpty,
                color = ApexColors.muted,
                fontSize = 11.5.sp
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                vm.frozenApps.forEach { frozenPkg ->
                    val label = remember(frozenPkg) { appLabelFor(ctx, frozenPkg) }
                    val shape = RoundedCornerShape(12.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(ApexColors.inputBg)
                            .border(1.dp, ApexColors.cardBorder.copy(alpha = 0.7f), shape)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(pkg = frozenPkg, size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = frozenPkg,
                                color = ApexColors.sky,
                                fontSize = 9.5.sp,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        ApexTextButton(
                            text = s.unfreezeLabel,
                            onClick = { vm.unfreezePkg(frozenPkg) },
                            modifier = Modifier.width(96.dp),
                            height = 38.dp
                        )
                    }
                }
            }
        }

        if (vm.frozenApps.isNotEmpty()) {
            ApexTextButton(
                text = s.freezeUnfreezeAll,
                onClick = { vm.unfreezeAllFrozen() },
                modifier = Modifier.fillMaxWidth(),
                height = 44.dp,
                textColor = ApexColors.rose,
                borderColor = ApexColors.rose.copy(alpha = 0.45f)
            )
        }

        ApexDivider()
        SwitchRow(
            title = s.freezeAutoTitle,
            subtitle = s.freezeAutoSub,
            checked = vm.autoUnfreezeEnabled,
            onChange = { vm.toggleAutoUnfreeze(it) }
        )
    }
}

@Composable
private fun AutoCompileCard(vm: ApexViewModel, s: ApexStrings) {
    NeonCard {
        CardHeader(
            title = s.compileTitle,
            tag = "ART",
            icon = {
                Icon(
                    imageVector = Icons.Filled.Speed,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.compileDesc, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        SwitchRow(
            title = s.compileAutoTitle,
            subtitle = s.compileAutoSub,
            checked = vm.autoCompile,
            onChange = { vm.toggleAutoCompile(it) }
        )

        ApexTextButton(
            text = s.compileRunNow,
            onClick = { vm.runSpeedProfileNow() },
            selected = true,
            modifier = Modifier.fillMaxWidth(),
            height = 48.dp
        )
        ApexTextButton(
            text = s.compileReset,
            onClick = { vm.resetSpeedCompile() },
            modifier = Modifier.fillMaxWidth(),
            height = 44.dp,
            textColor = ApexColors.rose,
            borderColor = ApexColors.rose.copy(alpha = 0.45f)
        )

        ApexDivider()
        val raw = vm.autoCompileLast
        if (raw.isBlank()) {
            Text(text = s.compileNone, color = ApexColors.muted, fontSize = 11.sp)
        } else {
            val parts = remember(raw) { raw.split("|", limit = 3) }
            val stampMs = parts.getOrNull(0)?.toLongOrNull() ?: 0L
            val stampText = if (stampMs > 0L) {
                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(stampMs))
            } else {
                "--"
            }
            val target = parts.getOrNull(1) ?: ""
            val summary = parts.getOrNull(2)?.lineSequence()?.firstOrNull() ?: ""
            Column(modifier = Modifier.fillMaxWidth()) {
                InfoRow(s.lastCompileLabel, stampText)
                ApexDivider()
                InfoRow(s.lastCompileTarget, target)
                if (summary.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = summary,
                        color = ApexColors.desc,
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfigCard(
    s: ApexStrings,
    onExport: () -> Unit,
    onImport: () -> Unit
) {
    NeonCard {
        CardHeader(
            title = s.configTitle,
            tag = "JSON",
            icon = {
                Icon(
                    imageVector = Icons.Filled.Save,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.configDesc, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ApexTextButton(
                text = s.configExport,
                onClick = onExport,
                selected = true,
                modifier = Modifier.weight(1f),
                height = 48.dp
            )
            ApexTextButton(
                text = s.configImport,
                onClick = onImport,
                modifier = Modifier.weight(1f),
                height = 48.dp
            )
        }
    }
}

@Composable
private fun ShizukuHealthCard(vm: ApexViewModel, s: ApexStrings, ctx: Context) {
    NeonCard {
        CardHeader(
            title = s.healthTitle,
            tag = "GUARD",
            icon = {
                Icon(
                    imageVector = Icons.Filled.HealthAndSafety,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.healthDesc, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        SwitchRow(
            title = s.healthGuardTitle,
            subtitle = s.healthGuardSub,
            checked = vm.guardHealthEnabled,
            onChange = { vm.toggleGuardHealth(it) }
        )
        ApexDivider()
        SwitchRow(
            title = s.healthReapplyTitle,
            subtitle = s.healthReapplySub,
            checked = vm.guardAutoReapply,
            onChange = { vm.toggleGuardAutoReapply(it) }
        )

        ApexTextButton(
            text = s.healthOpenShizuku,
            onClick = {
                try {
                    val launch = ctx.packageManager.getLaunchIntentForPackage("moe.shizuku.manager")
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        ctx.startActivity(launch)
                    } else {
                        vm.showToast(s.shizukuNotInstalled)
                    }
                } catch (_: Throwable) {
                    vm.showToast(s.shizukuNotInstalled)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            height = 46.dp
        )
    }
}
