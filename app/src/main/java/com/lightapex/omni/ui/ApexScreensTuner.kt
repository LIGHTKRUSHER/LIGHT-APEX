package com.lightapex.omni.ui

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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lightapex.omni.ApexStrings
import com.lightapex.omni.ApexViewModel
import com.lightapex.omni.TunerFunction
import com.lightapex.omni.TunerGroup
import com.lightapex.omni.TunerRegistry

@Composable
fun TunerScreen(
    vm: ApexViewModel,
    s: ApexStrings,
    groupKey: String,
    onLearn: (String, String) -> Unit
) {
    val group = TunerRegistry.category1Groups.firstOrNull { it.key == groupKey }
        ?: TunerRegistry.category1Groups.first()
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.tTuner,
                tag = s.tagTuner,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Text(text = s.dTuner, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            val targetShape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(targetShape)
                    .background(ApexColors.inputBg)
                    .border(1.dp, ApexColors.cardBorder, targetShape)
                    .padding(12.dp)
            ) {
                Text(
                    text = s.tunerTargetLabel,
                    color = ApexColors.cyan,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = vm.appName,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 2
                )
                Spacer(Modifier.height(2.dp))
                Text(text = vm.pkg, color = ApexColors.sky, fontSize = 11.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TagPill(text = "${TunerRegistry.category1Functions.size} FUNCTIONS", color = ApexColors.cyan)
                TagPill(
                    text = if (vm.rootAvailable) s.tunerRootOn else s.tunerRootOff,
                    color = if (vm.rootAvailable) ApexColors.cyan else ApexColors.rose
                )
                TagPill(
                    text = s.tunerActiveCount(vm.tunerActive.size),
                    color = ApexColors.pink
                )
            }

            ApexTextButton(
                text = s.tunerResetAll,
                onClick = { vm.tunerResetAll() },
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp,
                textColor = ApexColors.rose,
                borderColor = ApexColors.rose.copy(alpha = 0.45f)
            )

            LearnMoreLink(text = s.learnMore) { onLearn(s.tunerLearnTitle, s.tunerLearnBody) }
        }

        TunerGroupCard(vm, s, group)
    }
}

@Composable
private fun TunerGroupCard(
    vm: ApexViewModel,
    s: ApexStrings,
    group: TunerGroup
) {
    val rootLocked = group.functions.any { it.requiresRoot } && !vm.rootAvailable
    val activeCount = group.functions.count { it.id in vm.tunerActive }
    NeonCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = group.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.4.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = s.tunerGroupSubtitle(group.key),
                    color = ApexColors.muted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
            Spacer(Modifier.width(8.dp))
            TagPill(
                text = "${group.functions.size}",
                color = if (activeCount > 0) ApexColors.pink else ApexColors.cyan
            )
        }

        if (rootLocked) {
            val shape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(ApexColors.rose.copy(alpha = 0.1f))
                    .border(1.dp, ApexColors.rose.copy(alpha = 0.45f), shape)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = ApexColors.rose,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = s.tunerRootLocked,
                    color = ApexColors.rose,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 15.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.tunerActiveCount(activeCount),
                color = ApexColors.muted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            ApexTextButton(
                text = s.tunerResetGroup,
                onClick = { vm.tunerResetGroup(group.key) },
                modifier = Modifier.width(136.dp),
                height = 38.dp,
                textColor = ApexColors.rose,
                borderColor = ApexColors.rose.copy(alpha = 0.45f)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            group.functions.forEach { fn ->
                TunerFunctionRow(
                    fn = fn,
                    active = fn.id in vm.tunerActive,
                    locked = fn.requiresRoot && !vm.rootAvailable,
                    s = s,
                    onToggle = { vm.tunerToggle(fn.id) }
                )
            }
        }
    }
}

@Composable
private fun TunerFunctionRow(
    fn: TunerFunction,
    active: Boolean,
    locked: Boolean,
    s: ApexStrings,
    onToggle: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val borderColor = when {
        locked -> ApexColors.border.copy(alpha = 0.22f)
        active -> ApexColors.cyan.copy(alpha = 0.75f)
        else -> ApexColors.cardBorder
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (active && !locked) ApexColors.border.copy(alpha = 0.14f) else ApexColors.inputBg)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = fn.title,
                color = if (locked) ApexColors.muted else Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 15.sp,
                modifier = Modifier.weight(1f)
            )
            if (fn.requiresRoot) {
                Spacer(Modifier.width(6.dp))
                TagPill(
                    text = "ROOT",
                    color = if (locked) ApexColors.rose else ApexColors.pink
                )
            }
            Spacer(Modifier.width(8.dp))
            if (locked) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggle),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = s.tunerLockedLabel,
                        tint = ApexColors.muted,
                        modifier = Modifier.size(17.dp)
                    )
                }
            } else {
                NeonSwitch(checked = active, onCheckedChange = { onToggle() })
            }
        }
        Text(
            text = fn.description,
            color = if (locked) ApexColors.muted.copy(alpha = 0.75f) else ApexColors.desc,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )
        Text(
            text = when {
                locked -> s.tunerLockedLabel
                active -> "● ${s.tunerActiveLabel}"
                else -> s.offLabel
            },
            color = when {
                locked -> ApexColors.rose.copy(alpha = 0.85f)
                active -> ApexColors.cyan
                else -> ApexColors.muted
            },
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp
        )
    }
}
