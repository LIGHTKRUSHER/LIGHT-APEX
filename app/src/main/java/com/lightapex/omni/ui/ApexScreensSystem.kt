package com.lightapex.omni.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Icon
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
import com.lightapex.omni.ApexStrings
import com.lightapex.omni.ApexViewModel
import com.lightapex.omni.R

@Composable
fun ThermalScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.tThermal,
                tag = s.tagSocBoost,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Thermostat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.dThermal, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)
            OptionGrid(
                columns = 2,
                options = listOf(
                    GridOption("cool", s.thermCool, s.thermCoolSub),
                    GridOption("balanced", s.thermBalanced, s.thermBalancedSub),
                    GridOption("perf", s.thermPerf, s.thermPerfSub),
                    GridOption("extreme", s.thermExtreme, s.thermExtremeSub)
                ),
                selectedValue = vm.therm,
                onClick = { vm.setThermalMode(it) },
                buttonHeight = 60.dp
            )
            LearnMoreLink(text = s.learnMore) { onLearn(s.learnThermalTitle, s.learnThermalBody) }
        }
        BatteryCareCard(vm, s, onLearn)
    }
}

@Composable
fun CacheScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t4,
                tag = s.tagRamCleaner,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.CleaningServices,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.d4, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            OptionGrid(
                columns = 2,
                options = listOf(
                    GridOption("512", s.trim512),
                    GridOption("1024", s.trim1gb),
                    GridOption("2048", s.trim2gb),
                    GridOption("0", s.trimDeep)
                ),
                selectedValue = null,
                onClick = { vm.runTrim(it.toIntOrNull() ?: 512) },
                buttonHeight = 52.dp
            )

            ApexTextButton(
                text = s.killBg,
                onClick = { vm.killBgApps() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp
            )

            LearnMoreLink(text = s.learnMore) { onLearn(s.learnCacheTitle, s.learnCacheBody) }
        }
    }
}

@Composable
fun AnimationScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t5,
                tag = s.tagZeroDelay,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Animation,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            OptionGrid(
                columns = 4,
                options = listOf(
                    GridOption("0.0", "0.0x"),
                    GridOption("0.25", "0.25x"),
                    GridOption("0.5", "0.5x"),
                    GridOption("1.0", "1.0x")
                ),
                selectedValue = vm.anim,
                onClick = { vm.setAnimScale(it) },
                buttonHeight = 46.dp
            )

            ApexDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = s.blurTitle, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text(text = s.blurSub, color = ApexColors.muted, fontSize = 11.sp)
                }
                Spacer(Modifier.width(12.dp))
                NeonSwitch(checked = vm.blur, onCheckedChange = { vm.toggleBlur() })
            }

            LearnMoreLink(text = s.learnMore) { onLearn(s.learnAnimTitle, s.learnAnimBody) }
        }
    }
}

@Composable
fun DisplayScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    onLearn: (String, String) -> Unit
) {
    val t = vm.telemetry
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.t6,
                tag = s.tagOverride,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.AspectRatio,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.dDisplay, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            Column(modifier = Modifier.fillMaxWidth()) {
                InfoRow(s.tagStockDisplay, "${t.res} • ${t.dpi}")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ApexTextField(
                    value = vm.resInput,
                    onValueChange = { vm.updateResInput(it) },
                    modifier = Modifier.weight(1.25f),
                    label = s.labelResolution,
                    placeholder = s.resPlaceholder,
                    keyboardType = KeyboardType.Text
                )
                ApexTextField(
                    value = vm.dpiInput,
                    onValueChange = { vm.updateDpiInput(it) },
                    modifier = Modifier.weight(0.75f),
                    label = s.labelDpi,
                    placeholder = s.dpiPlaceholder,
                    keyboardType = KeyboardType.Number
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ApexTextButton(
                    text = s.applyDisplay,
                    onClick = { vm.applyDisp() },
                    selected = true,
                    modifier = Modifier.weight(1.2f),
                    height = 50.dp
                )
                ApexTextButton(
                    text = s.resetStock,
                    onClick = { vm.resetDisp() },
                    modifier = Modifier.weight(1f),
                    height = 50.dp
                )
            }

            LearnMoreLink(text = s.learnMore) { onLearn(s.learnDisplayTitle, s.learnDisplayBody) }
        }
    }
}
