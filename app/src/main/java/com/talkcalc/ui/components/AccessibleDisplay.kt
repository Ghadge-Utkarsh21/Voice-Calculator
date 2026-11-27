package com.talkcalc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talkcalc.calculator.AngleUnit
import com.talkcalc.ui.theme.LocalCalculatorColors

@Composable
fun AccessibleDisplay(
    expression: String,
    resultPreview: String?,
    angleUnit: AngleUnit,
    memoryValue: Double,
    isScientific: Boolean,
    onDisplayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val shape = RoundedCornerShape(16.dp)

    val a11ySummary = buildString {
        append("Calculation display. ")
        if (expression.isNotBlank() && expression != "0") {
            append("Current expression: $expression. ")
        }
        if (!resultPreview.isNullOrBlank()) {
            append("Result: $resultPreview. ")
        }
        if (isScientific) {
            append("Angle unit: ${angleUnit.displayName}. ")
        }
        if (memoryValue != 0.0) {
            append("Memory holds $memoryValue. ")
        }
        append("Double tap to read aloud.")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onDisplayClick)
            .semantics {
                contentDescription = a11ySummary
                role = Role.Button
            },
        shape = shape,
        color = colors.displayBg,
        border = BorderStroke(
            width = if (colors.isHighContrast) 2.dp else 1.dp,
            color = if (colors.isHighContrast) colors.buttonBorderColor else colors.buttonBorderColor.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Badges row: Angle unit & Memory indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isScientific) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.operatorButtonBg,
                            border = BorderStroke(1.dp, colors.buttonBorderColor)
                        ) {
                            Text(
                                text = angleUnit.displayName,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.displayText
                            )
                        }
                    }
                    if (memoryValue != 0.0) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.operatorButtonBg,
                            border = BorderStroke(1.dp, colors.buttonBorderColor)
                        ) {
                            Text(
                                text = "M",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.displayText
                            )
                        }
                    }
                }

                Text(
                    text = "Tap to speak",
                    fontSize = 11.sp,
                    color = colors.displaySubText.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Expression text
            Text(
                text = if (expression.isBlank()) "0" else expression,
                fontSize = 28.sp,
                fontWeight = FontWeight.Normal,
                color = colors.displaySubText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            // Result preview or active answer
            if (!resultPreview.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = resultPreview,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.displayText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
