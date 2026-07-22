package id.jsofthouse.umkmcatatin.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.jsofthouse.umkmcatatin.domain.model.Order
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme
import id.jsofthouse.umkmcatatin.util.timeLabel
import id.jsofthouse.umkmcatatin.util.toRupiah

/**
 * Order summary card reused by Dashboard ("Pesanan Terbaru") and Pesanan (filtered list).
 * The two screens differ only in how the channel is shown in the footer.
 */
@Composable
fun OrderCard(
    order: Order,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showChannelAsBadge: Boolean = false
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, UmkmTheme.extendedColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = order.items.joinToString(", ") { "${it.qty}x ${it.name}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                StatusBadge(status = order.status)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showChannelAsBadge) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChannelBadge(channel = order.channel)
                        Text(
                            text = timeLabel(order.orderDate),
                            style = MaterialTheme.typography.bodySmall,
                            color = UmkmTheme.extendedColors.neutralChipFg,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                } else {
                    Text(
                        text = "${timeLabel(order.orderDate)} · ${order.channel.label()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = UmkmTheme.extendedColors.neutralChipFg
                    )
                }
                Text(
                    text = order.totalAmount.toRupiah(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
