package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityTextPrimary

@Composable
fun LicensePlateBadge(
    registrationNumber: String,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    val shape = RoundedCornerShape(if (isCompact) 4.dp else 6.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White)
            .border(
                width = if (isCompact) 1.dp else 1.5.dp,
                color = HighDensityTextPrimary,
                shape = shape
            )
            .height(IntrinsicSize.Min)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Blue Strip (IND Badge)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(HighDensityPrimary)
                    .padding(
                        horizontal = if (isCompact) 4.dp else 6.dp,
                        vertical = if (isCompact) 2.dp else 4.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "IND",
                    fontSize = if (isCompact) 8.sp else 10.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }

            // Plate Number Text
            Text(
                text = registrationNumber.ifBlank { "NO PLATE" },
                modifier = Modifier.padding(
                    horizontal = if (isCompact) 6.dp else 10.dp,
                    vertical = if (isCompact) 3.dp else 5.dp
                ),
                color = HighDensityTextPrimary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (isCompact) 13.sp else 16.sp,
                letterSpacing = if (isCompact) 0.5.sp else 1.sp
            )
        }
    }
}
