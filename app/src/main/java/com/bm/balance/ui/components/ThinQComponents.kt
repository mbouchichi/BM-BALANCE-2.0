package com.bm.balance.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bm.balance.ui.theme.AccentIndigo
import com.bm.balance.ui.theme.AccentIndigoSolid
import com.bm.balance.ui.theme.DividerHairline
import com.bm.balance.ui.theme.StatusCoral
import com.bm.balance.ui.theme.SurfaceCard
import com.bm.balance.ui.theme.SurfaceInput
import com.bm.balance.ui.theme.TextMuted
import com.bm.balance.ui.theme.TextPrimary
import java.util.Locale

fun fmtNum(value: Double): String =
    String.format(Locale.FRANCE, "%,.2f", value).replace(' ', ' ')

fun fmtDh(value: Double): String = "${fmtNum(value)} DH"

fun fmtDmy(iso: String): String {
    val parts = iso.split("-")
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else iso
}

@Composable
fun ThinQSectionLabel(text: String, trailing: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 7.dp, start = 2.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextMuted)
        if (trailing != null) {
            Text(text = trailing, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary.copy(alpha = 0.85f))
        }
    }
}

@Composable
fun ThinQCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceCard)
            .border(1.dp, DividerHairline, RoundedCornerShape(20.dp))
    ) {
        content()
    }
}

@Composable
fun ThinQDashedEmptyCard(
    message: String,
    buttonLabel: String,
    onAction: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                fontSize = 13.5.sp,
                color = TextMuted,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(buttonLabel, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }
        }
    }
}

@Composable
fun ThinQSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, DividerHairline, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val active = idx == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) Color(0xFF323742) else Color.Transparent)
                    .then(if (active) Modifier.border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(10.dp)) else Modifier)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) Color.White else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ThinQDialogButtons(
    cancelText: String = "Annuler",
    confirmText: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                .clickable(onClick = onCancel)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(cancelText, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(AccentIndigo, AccentIndigoSolid)))
                .clickable(onClick = onConfirm)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(confirmText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
        }
    }
}

@Composable
fun ThinQField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    isError: Boolean = false,
    errorText: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(Locale.FRANCE),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMuted,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(start = 2.dp, bottom = 5.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(SurfaceInput)
                .border(
                    1.dp,
                    if (isError) StatusCoral else Color.White.copy(alpha = 0.14f),
                    RoundedCornerShape(13.dp)
                )
                .padding(horizontal = 13.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(placeholder, fontSize = 14.sp, color = TextMuted.copy(alpha = 0.6f), maxLines = 1)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(AccentIndigo),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation = visualTransformation,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (isError && !errorText.isNullOrBlank()) {
            Text(errorText, fontSize = 11.sp, color = StatusCoral, modifier = Modifier.padding(start = 2.dp, top = 3.dp))
        }
    }
}

@Composable
fun ThinQDateField(
    label: String,
    valueText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(Locale.FRANCE),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMuted,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(start = 2.dp, bottom = 5.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(SurfaceInput)
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(13.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                valueText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                modifier = Modifier.weight(1f, fill = false).padding(end = 6.dp)
            )
            trailingIcon()
        }
    }
}

@Composable
fun ThinQListRow(
    iconBg: Color,
    iconContent: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    trailingText: String? = null,
    trailingColor: Color = TextMuted,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, fontSize = 12.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (trailingText != null) {
                Text(
                    trailingText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = trailingColor,
                    maxLines = 1,
                    modifier = Modifier.padding(end = 2.dp)
                )
            } else {
                Text("›", fontSize = 18.sp, color = Color.White.copy(alpha = 0.42f))
            }
        }
        if (showDivider) {
            HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(start = 64.dp, end = 16.dp))
        }
    }
}
