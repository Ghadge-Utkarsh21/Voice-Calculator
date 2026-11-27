package com.talkcalc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talkcalc.data.ButtonSize
import com.talkcalc.ui.theme.LocalCalculatorColors

enum class ButtonType {
    NUMBER, OPERATOR, FUNCTION, EQUALS, CLEAR
}

@Composable
fun CalculatorButton(
    text: String,
    accessibilityLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: ButtonType = ButtonType.NUMBER,
    buttonSize: ButtonSize = ButtonSize.LARGE,
    isEnabled: Boolean = true
) {
    val colors = LocalCalculatorColors.current

    val (bg, fg) = when (type) {
        ButtonType.NUMBER -> colors.numberButtonBg to colors.numberButtonText
        ButtonType.OPERATOR -> colors.operatorButtonBg to colors.operatorButtonText
        ButtonType.FUNCTION -> colors.functionButtonBg to colors.functionButtonText
        ButtonType.EQUALS -> colors.equalsButtonBg to colors.equalsButtonText
        ButtonType.CLEAR -> colors.clearButtonBg to colors.clearButtonText
    }

    val borderWidth = if (colors.isHighContrast) 2.dp else 1.dp
    val shape = RoundedCornerShape(12.dp)

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = buttonSize.minHeightDp.dp)
            .semantics {
                contentDescription = accessibilityLabel
                role = Role.Button
            },
        enabled = isEnabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
            disabledContainerColor = bg.copy(alpha = 0.4f),
            disabledContentColor = fg.copy(alpha = 0.4f)
        ),
        border = BorderStroke(borderWidth, if (colors.isHighContrast) colors.buttonBorderColor else colors.buttonBorderColor.copy(alpha = 0.6f)),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = buttonSize.fontSizeSp.sp,
            fontWeight = if (type == ButtonType.EQUALS || colors.isHighContrast) FontWeight.Bold else FontWeight.SemiBold,
            color = fg,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
