package id.jsofthouse.umkmcatatin.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme

/** Minus/qty/plus row used for menu quantity selection (manual order entry, parsed-item review). */
@Composable
fun QtyStepper(
    qty: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 28.dp
) {
    val ext = UmkmTheme.extendedColors
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        StepperButton(
            symbol = "-",
            size = buttonSize,
            onClick = onDecrement,
            background = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(1.dp, ext.cardBorder)
        )
        Text(
            text = qty.toString(),
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        StepperButton(
            symbol = "+",
            size = buttonSize,
            onClick = onIncrement,
            background = ext.incButtonBg,
            contentColor = ext.incButtonFg,
            border = null
        )
    }
}

@Composable
private fun StepperButton(
    symbol: String,
    size: Dp,
    onClick: () -> Unit,
    background: Color,
    contentColor: Color,
    border: BorderStroke?
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(size),
        shape = RoundedCornerShape((size.value * 0.32f).dp),
        color = background,
        border = border
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                color = contentColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
