package com.goldcalculateur.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.goldcalculateur.app.R

/** "Free calculations used up" offer: watch a rewarded ad, remove ads, or cancel. Golden navy panel. */
@Composable
fun QuotaDialog(extra: Int, onWatch: () -> Unit, onRemoveAds: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(28.dp)
        Box(Modifier.fillMaxWidth().testTag("quota_dialog")) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 46.dp)
                    .clip(shape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF0C2B52), Color(0xFF061B38), Color(0xFF04132A))))
                    .border(3.dp, Look.GoldBorder, shape)
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(30.dp))
                // Title pill
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF031428))
                        .border(2.dp, Look.GoldBorder, RoundedCornerShape(50))
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(R.string.quota_title),
                        color = Color(0xFFF6D463), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(16.dp))
                // Message with the extra count highlighted, next to the gold bars
                val full = stringResource(R.string.quota_text, extra)
                val num = extra.toString()
                val styled = buildAnnotatedString {
                    val i = full.indexOf(num)
                    if (i < 0) append(full) else {
                        append(full.substring(0, i))
                        withStyle(SpanStyle(color = Color(0xFFFFD84A), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)) { append(num) }
                        append(full.substring(i + num.length))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(styled, color = Color.White, fontSize = 18.sp, lineHeight = 28.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
                    Spacer(Modifier.width(10.dp))
                    Image(painterResource(R.drawable.art_quota_bars), contentDescription = null, modifier = Modifier.size(width = 96.dp, height = 67.dp))
                }
                Spacer(Modifier.height(20.dp))
                // Primary: watch an ad
                val gold = RoundedCornerShape(50)
                Row(
                    Modifier
                        .fillMaxWidth().clip(gold).background(Look.GoldGradient)
                        .border(2.dp, Color(0xFFFFE680), gold)
                        .clickable(onClick = onWatch).testTag("quota_watch")
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF14110A)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.PlayArrow, null, tint = Color(0xFFF2B51C), modifier = Modifier.size(34.dp))
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.quota_watch), color = Look.OnGold, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                        Text(stringResource(R.string.quota_watch_sub, extra), color = Look.OnGold, fontSize = 15.sp, textAlign = TextAlign.Center)
                    }
                }
                Spacer(Modifier.height(12.dp))
                // Secondary: remove ads
                val blue = RoundedCornerShape(50)
                Row(
                    Modifier
                        .fillMaxWidth().clip(blue)
                        .background(Brush.verticalGradient(listOf(Color(0xFF0D3F78), Color(0xFF082A55))))
                        .border(BorderStroke(2.dp, Look.GoldBorder), blue)
                        .clickable(onClick = onRemoveAds).testTag("quota_remove_ads")
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    NoAdsBadge()
                    Text(
                        stringResource(R.string.quota_remove_ads), color = Color(0xFFF6D463), fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.cancel), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onDismiss).testTag("quota_cancel").padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }
            // Golden megaphone + laurels crowning the panel
            Image(
                painterResource(R.drawable.art_quota_horn), contentDescription = null,
                modifier = Modifier.align(Alignment.TopCenter).size(width = 190.dp, height = 107.dp),
            )
            // Close button sitting on the top corner of the panel
            Box(
                Modifier
                    .align(Alignment.TopEnd).padding(top = 30.dp, end = 8.dp)
                    .size(38.dp).clip(CircleShape).background(Color(0xFF061B38))
                    .border(2.dp, Look.GoldBorder, CircleShape)
                    .clickable(onClick = onDismiss).testTag("quota_close"),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.Close, null, tint = Color(0xFFF6D463), modifier = Modifier.size(22.dp)) }
        }
    }
}

/** Round "AD" badge with a red prohibition slash. */
@Composable
private fun NoAdsBadge() {
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Text("AD", color = Color(0xFFF6D463), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Canvas(Modifier.size(48.dp)) {
            val red = Color(0xFFE53935)
            drawCircle(red, radius = size.minDimension / 2 - 2.dp.toPx(), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx()))
            drawLine(red, Offset(size.width * 0.2f, size.height * 0.8f), Offset(size.width * 0.8f, size.height * 0.2f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}
