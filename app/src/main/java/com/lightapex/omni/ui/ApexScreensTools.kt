package com.lightapex.omni.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lightapex.omni.ApexPing
import com.lightapex.omni.ApexStrings
import com.lightapex.omni.ApexViewModel
import com.lightapex.omni.R

@Composable
fun NetworkScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t7,
                tag = s.tagLowPing,
                icon = {
                    Image(
                        painter = painterResource(R.drawable.ic_brand_cloudflare),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            )
            Text(text = s.d7, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ApexTextButton(
                    text = s.warActivate,
                    onClick = { vm.warNet(true) },
                    selected = true,
                    modifier = Modifier.weight(1f),
                    height = 52.dp
                )
                ApexTextButton(
                    text = s.warRestore,
                    onClick = { vm.warNet(false) },
                    modifier = Modifier.weight(1f),
                    height = 52.dp
                )
            }

            LearnMoreLink(text = s.learnMore) { onLearn(s.learnNetTitle, s.learnNetBody) }
        }

        PingCard(vm, s, onLearn)
        BufferbloatCard(vm, s, onLearn)
        SignalInspectorCard(vm, s, onLearn)
        FirewallCard(vm, s, onLearn)
    }
}

@Composable
private fun PingCard(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    NeonCard {
        CardHeader(
            title = s.tPing,
            tag = s.tagPingDiagnostics,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Speed,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Text(text = s.dPing, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

        val parsedPort = vm.pingPort.toIntOrNull() ?: 0
        val selectedPreset = ApexPing.presetFor(vm.pingHost, parsedPort)?.key
        OptionGrid(
            columns = 3,
            options = listOf(
                GridOption("cloudflare", s.pingPresetCloudflare, s.pingPresetCloudflareSub),
                GridOption("google", s.pingPresetGoogle, s.pingPresetGoogleSub),
                GridOption("quad9", s.pingPresetQuad9, s.pingPresetQuad9Sub)
            ),
            selectedValue = selectedPreset,
            onClick = { vm.usePingPreset(it) },
            buttonHeight = 52.dp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ApexTextField(
                value = vm.pingHost,
                onValueChange = { vm.updatePingHost(it) },
                modifier = Modifier.weight(1f),
                label = s.pingHostLabel,
                placeholder = ApexPing.DEFAULT_HOST,
                singleLine = true
            )
            ApexTextField(
                value = vm.pingPort,
                onValueChange = { vm.updatePingPort(it) },
                modifier = Modifier.width(96.dp),
                label = s.pingPortLabel,
                placeholder = ApexPing.DEFAULT_PORT.toString(),
                keyboardType = KeyboardType.Number,
                singleLine = true
            )
        }

        if (vm.pingRunning) {
            val total = vm.pingTotal.coerceAtLeast(1)
            val progress = (vm.pingDone.toFloat() / total).coerceIn(0f, 1f)
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                progress = progress,
                color = ApexColors.cyan,
                trackColor = ApexColors.border.copy(alpha = 0.25f)
            )
            Text(
                text = s.pingProgress(vm.pingDone, vm.pingTotal),
                color = ApexColors.sky,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            ApexTextButton(
                text = s.pingStop,
                onClick = { vm.cancelPingTest() },
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp
            )
        } else {
            ApexButton(
                onClick = { vm.startPingTest() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp
            ) {
                Text(
                    text = s.pingStart,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
            }
        }

        vm.pingError?.let { err ->
            Text(text = err, color = ApexColors.rose, fontSize = 11.sp, lineHeight = 16.sp)
        }

        vm.pingResult?.let { r ->
            ApexDivider()
            Column(modifier = Modifier.fillMaxWidth()) {
                InfoRow(s.pingTargetLabel, "${r.host}:${r.port}")
                ApexDivider()
                if (r.received == 0) {
                    InfoRow(s.pingLoss, "${r.lossPct}% (0/${r.sent})")
                } else {
                    InfoRow(s.pingAvg, "${r.avgMs} ms")
                    ApexDivider()
                    InfoRow(s.pingMin, "${r.minMs} ms")
                    ApexDivider()
                    InfoRow(s.pingMax, "${r.maxMs} ms")
                    ApexDivider()
                    InfoRow(s.pingJitter, "${r.jitterMs} ms")
                    ApexDivider()
                    InfoRow(s.pingLoss, "${r.lossPct}% (${r.received}/${r.sent})")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.pingVerdictTitle,
                    color = ApexColors.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = s.pingVerdictLabel(r.verdict),
                    color = when (r.verdict) {
                        "EXCELLENT" -> Color(0xFF4ADE80)
                        "GOOD" -> ApexColors.cyan
                        "FAIR" -> Color(0xFFFACC15)
                        else -> ApexColors.rose
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        LearnMoreLink(text = s.learnMore) { onLearn(s.learnPingTitle, s.learnPingBody) }
    }
}

@Composable
fun ScriptScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t8,
                tag = s.tagShellRunner,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Code,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.d8, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            OptionGrid(
                columns = 2,
                options = listOf(
                    GridOption("sf", s.presetSf),
                    GridOption("dex", s.presetDex)
                ),
                selectedValue = null,
                onClick = { vm.loadPresetScript(it) },
                buttonHeight = 48.dp
            )

            ApexTextField(
                value = vm.scriptText,
                onValueChange = { vm.updateScriptText(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp),
                placeholder = s.scriptPlaceholder,
                singleLine = false,
                monospace = true
            )

            ApexTextButton(
                text = s.b8,
                onClick = { vm.execMod() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp
            )

            LearnMoreLink(text = s.learnMore) { onLearn(s.learnScriptTitle, s.learnScriptBody) }
        }
    }
}

@Composable
fun TerminalScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t9,
                tag = s.tagShizuku,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Terminal,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.dTerminal, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIcon(pkg = vm.pkg, size = 42.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vm.appName,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(text = vm.pkg, color = ApexColors.sky, fontSize = 11.sp)
                }
            }

            ApexDivider()

            OptionGrid(
                columns = 2,
                options = listOf(
                    GridOption("stop", s.appStop),
                    GridOption("clear_cache", s.appClearCache),
                    GridOption("compile_speed", s.appCompile),
                    GridOption("launch", s.appLaunch)
                ),
                selectedValue = null,
                onClick = { vm.appAct(it) },
                buttonHeight = 48.dp
            )

            ApexDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ApexTextField(
                    value = vm.cmdText,
                    onValueChange = { vm.updateCmdText(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = s.cmdPlaceholder,
                    singleLine = true,
                    monospace = true,
                    keyboardType = KeyboardType.Ascii
                )
                ApexTextButton(
                    text = s.runLabel,
                    onClick = { vm.runCmd() },
                    selected = true,
                    modifier = Modifier.width(82.dp),
                    height = 54.dp
                )
            }

            LearnMoreLink(text = s.learnMore) { onLearn(s.learnTerminalTitle, s.learnTerminalBody) }
        }
    }
}
