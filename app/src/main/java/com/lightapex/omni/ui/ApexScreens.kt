package com.lightapex.omni.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lightapex.omni.ApexProfiles
import com.lightapex.omni.ApexStrings
import com.lightapex.omni.ApexViewModel
import com.lightapex.omni.R

@Composable
fun ScreenScaffold(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        content = content
    )
}

@Composable
fun TargetGameScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onPickApp: () -> Unit,
    onLearn: (String, String) -> Unit
) {
    val activeProfile = when {
        vm.fps == 60 && vm.scale == "0.65" && vm.aa == "off" -> "battery"
        vm.fps == 120 && vm.scale == "0.85" && vm.aa == "fxaa" -> "maximum"
        vm.fps == 90 && vm.scale == "0.75" && vm.aa == "off" -> "balance"
        else -> ""
    }
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t0,
                tag = if (vm.appsLoaded) "${vm.apps.size} APPS" else "AUTO-SCAN",
                icon = {
                    Image(
                        painter = painterResource(R.drawable.ic_brand_google_play),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.d0, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            val shape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(ApexColors.inputBg)
                    .border(1.dp, ApexColors.pink.copy(alpha = 0.75f), shape)
                    .clickable(onClick = onPickApp)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vm.appName,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(text = vm.pkg, color = ApexColors.sky, fontSize = 11.sp)
                }
                Spacer(Modifier.width(8.dp))
                TagPill(text = s.selectLabel)
            }

            OptionGrid(
                columns = 3,
                options = listOf(
                    GridOption("battery", s.profileBattery, s.profileBatterySub),
                    GridOption("balance", s.profileBalance, s.profileBalanceSub),
                    GridOption("maximum", s.profileMax, s.profileMaxSub)
                ),
                selectedValue = activeProfile,
                onClick = { vm.applyPresetProfile(it) },
                buttonHeight = 62.dp
            )

            ApexButton(
                onClick = { vm.applyEntryAssist() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp
            ) {
                Text(
                    text = s.entry,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )
            }

            ApexDivider()

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = s.quickAccessTitle,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.4.sp
                )
                Text(
                    text = s.quickAccessDesc,
                    color = ApexColors.muted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
                Text(
                    text = s.tileProfileInfo(ApexProfiles.find(vm.boostProfile).summary),
                    color = ApexColors.sky,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            ApexTextButton(
                text = s.addTileButton,
                onClick = { vm.addQuickSettingsTile() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp
            )

            OptionGrid(
                columns = 3,
                options = listOf(
                    GridOption("battery", s.pinBattery, "60Hz"),
                    GridOption("balance", s.pinBalance, "90Hz"),
                    GridOption("maximum", s.pinMaximum, "120Hz • FXAA")
                ),
                selectedValue = null,
                onClick = { vm.pinShortcut(it) },
                buttonHeight = 54.dp
            )

            LearnMoreLink(text = s.learnMore) { onLearn(s.learnTargetTitle, s.learnTargetBody) }
        }
    }
}

@Composable
fun EngineScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    val aaLabel = when (vm.aa) {
        "fxaa" -> s.aaFxaaTitle
        "msaa4x" -> s.aaMsaaTitle
        else -> s.aaOffTitle
    }
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.tEngine,
                tag = s.tagCore,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.dEngine, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            Column(modifier = Modifier.fillMaxWidth()) {
                InfoRow(s.labelTarget, vm.pkg)
                ApexDivider()
                InfoRow(s.labelFps, "${vm.fps} Hz")
                ApexDivider()
                InfoRow(s.labelScale, "${vm.scale}x")
                ApexDivider()
                InfoRow(s.labelAa, aaLabel)
                ApexDivider()
                InfoRow(s.labelAnim, "${vm.anim}x")
                ApexDivider()
                InfoRow(s.labelBlur, if (vm.blur) s.onLabel else s.offLabel)
                ApexDivider()
                InfoRow(s.labelNet, s.onLabel)
            }

            ApexButton(
                onClick = { vm.activateAllEngine() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 56.dp
            ) {
                Text(
                    text = s.act,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
            }

            ApexTextButton(
                text = s.rst,
                onClick = { vm.restoreAllEngine() },
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp
            )

            ApexDivider()
            InfoRow(
                s.snapshotLabel,
                if (vm.snapshotCount > 0) s.snapshotCountText(vm.snapshotCount) else s.snapshotNone
            )
            Text(
                text = s.snapshotHint,
                color = ApexColors.muted,
                fontSize = 10.5.sp,
                lineHeight = 15.sp
            )

            LearnMoreLink(text = s.learnMore) { onLearn(s.learnEngineTitle, s.learnEngineBody) }
        }
    }
}

@Composable
fun DriverScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.tDrv,
                tag = s.tagGpuDriver,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.dDrv, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)
            OptionGrid(
                columns = 2,
                options = listOf(
                    GridOption("default", s.drvDefaultTitle, s.drvDefaultSub),
                    GridOption("game", s.drvGameTitle, s.drvGameSub),
                    GridOption("prerelease", s.drvPreTitle, s.drvPreSub),
                    GridOption("system", s.drvSysTitle, s.drvSysSub)
                ),
                selectedValue = vm.drv,
                onClick = { vm.setGameDriver(it) },
                buttonHeight = 58.dp
            )
            LearnMoreLink(text = s.learnMore) { onLearn(s.learnDriverTitle, s.learnDriverBody) }
        }
    }
}

@Composable
fun RefreshScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t1,
                tag = s.tagHz,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.d1, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)
            OptionGrid(
                columns = 4,
                options = listOf(
                    GridOption("60", "60 Hz"),
                    GridOption("90", "90 Hz"),
                    GridOption("120", "120 Hz"),
                    GridOption("144", "144 Hz")
                ),
                selectedValue = vm.fps.toString(),
                onClick = { vm.selectFps(it.toIntOrNull() ?: 90) },
                buttonHeight = 46.dp
            )
            ApexTextButton(
                text = s.b1,
                onClick = { vm.applyHzNow() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp
            )
            LearnMoreLink(text = s.learnMore) { onLearn(s.learnRefreshTitle, s.learnRefreshBody) }
        }
    }
}

@Composable
fun RenderScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t2,
                tag = s.tagGpuPipeline,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.d2, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.labelRenderScale,
                    color = ApexColors.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                OptionGrid(
                    columns = 3,
                    options = listOf(
                        GridOption("0.55", "0.55x"),
                        GridOption("0.60", "0.60x"),
                        GridOption("0.65", "0.65x"),
                        GridOption("0.75", "0.75x"),
                        GridOption("0.85", "0.85x"),
                        GridOption("1.0", "1.0x")
                    ),
                    selectedValue = vm.scale,
                    onClick = { vm.selectScale(it) },
                    buttonHeight = 44.dp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.labelAA,
                    color = ApexColors.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                OptionGrid(
                    columns = 3,
                    options = listOf(
                        GridOption("off", s.aaOffTitle, s.aaOffSub),
                        GridOption("fxaa", s.aaFxaaTitle, s.aaFxaaSub),
                        GridOption("msaa4x", s.aaMsaaTitle, s.aaMsaaSub)
                    ),
                    selectedValue = vm.aa,
                    onClick = { vm.setAA(it) },
                    buttonHeight = 58.dp
                )
            }

            Text(text = s.renderHint, color = ApexColors.muted, fontSize = 10.5.sp, lineHeight = 15.sp)
            LearnMoreLink(text = s.learnMore) { onLearn(s.learnRenderTitle, s.learnRenderBody) }
        }
    }
}

@Composable
fun SensiScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t3,
                tag = s.tagManualPreset,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.d3, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ApexTextButton(
                    text = s.sensiPrecision,
                    subtitle = s.sensiPrecisionSub,
                    onClick = { vm.pickSensi("precision") },
                    selected = vm.sensiPreset == "precision",
                    modifier = Modifier.fillMaxWidth(),
                    height = 54.dp
                )
                ApexTextButton(
                    text = s.sensiBalanced,
                    subtitle = s.sensiBalancedSub,
                    onClick = { vm.pickSensi("balanced") },
                    selected = vm.sensiPreset == "balanced",
                    modifier = Modifier.fillMaxWidth(),
                    height = 54.dp
                )
                ApexTextButton(
                    text = s.sensiFlick,
                    subtitle = s.sensiFlickSub,
                    onClick = { vm.pickSensi("flick") },
                    selected = vm.sensiPreset == "flick",
                    modifier = Modifier.fillMaxWidth(),
                    height = 54.dp
                )
            }

            LabeledSlider(
                label = s.labelPointer,
                value = vm.ptr.toFloat(),
                valueRange = -7f..7f,
                steps = 13,
                valueText = vm.ptr.toString(),
                onValueChange = { vm.setPtrFromSlider(it) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ApexTextField(
                    value = vm.tapText,
                    onValueChange = { vm.updateTapText(it) },
                    modifier = Modifier.weight(1f),
                    label = s.labelTap,
                    keyboardType = KeyboardType.Number
                )
                ApexTextField(
                    value = vm.multiText,
                    onValueChange = { vm.updateMultiText(it) },
                    modifier = Modifier.weight(1f),
                    label = s.labelMulti,
                    keyboardType = KeyboardType.Number
                )
                ApexTextField(
                    value = vm.longText,
                    onValueChange = { vm.updateLongText(it) },
                    modifier = Modifier.weight(1f),
                    label = s.labelLong,
                    keyboardType = KeyboardType.Number
                )
            }

            LabeledSlider(
                label = s.labelSlop,
                value = vm.slop.toFloat(),
                valueRange = 1f..50f,
                steps = 0,
                valueText = "${vm.slop} px",
                onValueChange = { vm.setSlopFromSlider(it) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = s.aimHoldTitle, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text(text = s.aimHoldSub, color = ApexColors.muted, fontSize = 11.sp)
                }
                Spacer(Modifier.width(12.dp))
                NeonSwitch(checked = vm.aimHold, onCheckedChange = { vm.updateAimHold(it) })
            }

            ApexDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = s.showTouchTitle, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text(text = s.showTouchSub, color = ApexColors.muted, fontSize = 11.sp)
                }
                Spacer(Modifier.width(12.dp))
                NeonSwitch(checked = vm.showTouch, onCheckedChange = { vm.toggleShowTouch() })
            }

            ApexTextButton(
                text = s.b3,
                onClick = { vm.applySensiNow() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp
            )

            ApexTextButton(
                text = s.resetSensi,
                onClick = { vm.resetSensiNow() },
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp,
                textColor = ApexColors.rose,
                borderColor = ApexColors.rose.copy(alpha = 0.45f)
            )

            LearnMoreLink(text = s.learnMore) { onLearn(s.learnSensiTitle, s.learnSensiBody) }
        }

        CrosshairCard(vm, s, onLearn)
        InputLabCard(vm, s, onLearn)
    }
}
