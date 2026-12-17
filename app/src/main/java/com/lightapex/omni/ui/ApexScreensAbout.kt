package com.lightapex.omni.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lightapex.omni.ApexStrings
import com.lightapex.omni.ApexViewModel
import com.lightapex.omni.R

private const val URL_GITHUB = "https://github.com/LIGHTKRUSHER/LIGHT-APEX"
private const val URL_MAGISK = "https://www.magiskmodule.com/author/lightkrusher"
private const val URL_TELEGRAM = "https://t.me/lightkrushercommunity"

@Composable
fun AboutScreen(
    vm: ApexViewModel,
    s: ApexStrings
) {
    val uriHandler = LocalUriHandler.current
    val t = vm.telemetry
    ScreenScaffold {
        NeonCard {
            CardHeader(
                title = s.aboutTitle,
                tag = s.aboutTag,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.dev_photo),
                    contentDescription = s.devName,
                    modifier = Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.devName,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = s.devRole,
                        color = ApexColors.pink,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 15.sp
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = s.devVersion,
                        color = ApexColors.muted,
                        fontSize = 11.sp
                    )
                }
            }

            Text(text = s.aboutDesc, color = ApexColors.desc, fontSize = 12.sp, lineHeight = 18.sp)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ApexButton(
                    onClick = { uriHandler.openUri(URL_GITHUB) },
                    modifier = Modifier.fillMaxWidth(),
                    height = 52.dp
                ) {
                    BrandIcon(R.drawable.ic_brand_github, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = s.githubRepo,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                ApexButton(
                    onClick = { uriHandler.openUri(URL_MAGISK) },
                    modifier = Modifier.fillMaxWidth(),
                    height = 52.dp
                ) {
                    BrandIcon(R.drawable.ic_brand_android, modifier = Modifier.size(20.dp), tint = ApexColors.cyan)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = s.magiskModule,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                ApexButton(
                    onClick = { uriHandler.openUri(URL_TELEGRAM) },
                    selected = true,
                    modifier = Modifier.fillMaxWidth(),
                    height = 52.dp
                ) {
                    BrandIcon(R.drawable.ic_brand_telegram, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = s.telegramGroup,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Text(
                text = s.aboutIcons,
                color = ApexColors.muted.copy(alpha = 0.8f),
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
        }

        NeonCard {
            CardHeader(
                title = s.aboutTag,
                tag = t.android.substringAfter("Android ", "Android").substringBefore(" ("),
                icon = {
                    Image(
                        painter = painterResource(R.drawable.ic_brand_android),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                InfoRow("DEVICE", t.device)
                ApexDivider()
                InfoRow("ANDROID", t.android)
                ApexDivider()
                InfoRow("SOC", t.soc)
                ApexDivider()
                InfoRow("GPU", t.gpu)
            }
        }
    }
}
