package com.lightapex.omni.ui

import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(listOf(ApexColors.card, ApexColors.card2)))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        ApexColors.border.copy(alpha = 0.62f),
                        ApexColors.cyan.copy(alpha = 0.36f)
                    )
                ),
                shape
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content
    )
}

@Composable
fun TagPill(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = ApexColors.cyan
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 9.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
fun CardHeader(
    title: String,
    tag: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            ApexColors.border.copy(alpha = 0.42f),
                            ApexColors.cyan.copy(alpha = 0.22f)
                        )
                    )
                )
                .border(1.dp, ApexColors.border.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
            letterSpacing = 0.4.sp,
            lineHeight = 17.sp
        )
        if (tag.isNotBlank()) {
            Spacer(Modifier.width(8.dp))
            TagPill(tag)
        }
    }
}

@Composable
fun ApexButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val background = if (selected) {
        Brush.horizontalGradient(
            listOf(ApexColors.border, Color(0xFF2563EB), ApexColors.cyan)
        )
    } else {
        Brush.verticalGradient(listOf(ApexColors.card2, ApexColors.card))
    }
    val borderColor = if (selected) ApexColors.selectedBorder else ApexColors.cardBorder
    Row(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun ApexTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    subtitle: String? = null,
    textColor: Color? = null,
    borderColor: Color = if (selected) ApexColors.selectedBorder else ApexColors.cardBorder
) {
    val shape = RoundedCornerShape(14.dp)
    ApexButton(
        onClick = onClick,
        modifier = modifier,
        selected = selected,
        enabled = enabled,
        height = height,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                color = textColor ?: Color.White,
                fontSize = 12.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = (textColor ?: Color.White).copy(alpha = 0.82f),
                    fontSize = 9.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 11.sp
                )
            }
        }
    }
}

data class GridOption(
    val value: String,
    val title: String,
    val subtitle: String? = null
)

@Composable
fun OptionGrid(
    columns: Int,
    options: List<GridOption>,
    selectedValue: String?,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    gap: Dp = 10.dp,
    buttonHeight: Dp = 54.dp
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        options.chunked(columns).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                rowOptions.forEach { option ->
                    ApexTextButton(
                        text = option.title,
                        subtitle = option.subtitle,
                        selected = selectedValue != null && selectedValue == option.value,
                        onClick = { onClick(option.value) },
                        modifier = Modifier.weight(1f),
                        height = buttonHeight
                    )
                }
                repeat(columns - rowOptions.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun LearnMoreLink(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            color = ApexColors.pink,
            fontSize = 12.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = ApexColors.muted, fontSize = 12.sp)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun ApexDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.08f))
    )
}

@Composable
fun NeonSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 0.dp,
        label = "neonSwitchThumb"
    )
    val trackBrush = if (checked) {
        Brush.horizontalGradient(listOf(ApexColors.border, ApexColors.cyan))
    } else {
        Brush.linearGradient(listOf(Color(0xFF16103A), Color(0xFF16103A)))
    }
    Box(
        modifier = modifier
            .size(width = 50.dp, height = 28.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackBrush)
            .border(
                1.dp,
                if (checked) ApexColors.selectedBorder else ApexColors.border.copy(alpha = 0.38f),
                RoundedCornerShape(999.dp)
            )
            .clickable { onCheckedChange(!checked) }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 3.dp)
                .offset(x = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(if (checked) Color.White else Color(0xFF94A3B8))
        )
    }
}

@Composable
fun ApexTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    monospace: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label?.let { { Text(it, fontSize = 11.sp) } },
        placeholder = placeholder?.let { { Text(it, fontSize = 12.sp) } },
        leadingIcon = leadingIcon,
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = TextStyle(
            color = Color.White,
            fontSize = if (monospace) 12.sp else 13.sp,
            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
            lineHeight = if (monospace) 18.sp else 18.sp
        ),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            disabledTextColor = Color.White.copy(alpha = 0.5f),
            focusedBorderColor = ApexColors.cyan,
            unfocusedBorderColor = ApexColors.border.copy(alpha = 0.5f),
            cursorColor = ApexColors.cyan,
            focusedContainerColor = ApexColors.inputBg,
            unfocusedContainerColor = ApexColors.inputBg,
            focusedLabelColor = ApexColors.cyan,
            unfocusedLabelColor = ApexColors.muted,
            focusedPlaceholderColor = ApexColors.muted.copy(alpha = 0.7f),
            unfocusedPlaceholderColor = ApexColors.muted.copy(alpha = 0.7f),
            focusedLeadingIconColor = ApexColors.cyan,
            unfocusedLeadingIconColor = ApexColors.muted
        )
    )
}

@Composable
fun LabeledSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    valueText: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, color = ApexColors.muted, fontSize = 11.sp)
            Text(
                text = valueText,
                color = ApexColors.cyan,
                fontSize = 12.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = ApexColors.cyan,
                activeTrackColor = ApexColors.pink,
                inactiveTrackColor = ApexColors.border.copy(alpha = 0.35f)
            )
        )
    }
}

@Composable
fun ApexChip(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    active: Boolean = true,
    textColor: Color = ApexColors.text,
    background: Color = if (active) ApexColors.border.copy(alpha = 0.18f) else Color(0xFF16103A).copy(alpha = 0.85f),
    borderColor: Color = if (active) ApexColors.pink else ApexColors.border.copy(alpha = 0.4f)
) {
    val shape = RoundedCornerShape(999.dp)
    val base = modifier
        .clip(shape)
        .background(background)
        .border(1.dp, borderColor, shape)
    val clickableModifier = if (onClick != null) base.clickable(onClick = onClick) else base
    Row(
        modifier = clickableModifier.padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
fun BrandIcon(
    resId: Int,
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    Image(
        painter = painterResource(resId),
        contentDescription = null,
        modifier = modifier,
        colorFilter = ColorFilter.tint(tint)
    )
}

@Composable
fun AppIcon(
    pkg: String,
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(pkg) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(pkg) {
        if (bitmap == null) {
            bitmap = withContext(Dispatchers.IO) {
                loadAppIcon(context, pkg)
            }
        }
    }
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(ApexColors.card2)
            .border(1.dp, ApexColors.cardBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Filled.PhoneAndroid,
                contentDescription = null,
                tint = ApexColors.cyan,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

private fun loadAppIcon(context: Context, pkg: String): ImageBitmap? {
    return try {
        val drawable = context.packageManager.getApplicationIcon(pkg)
        drawable.toBitmap(96, 96).asImageBitmap()
    } catch (_: Throwable) {
        null
    }
}
