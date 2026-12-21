package com.example.a212086_aliyanajwa_norizal_project1

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CartScreen(
    restaurant: Restaurant?,
    cart: Cart,
    walletBalance: Double,
    onAdd: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onPlaceOrder: () -> Unit,
    onBack: () -> Unit
) {
    val total = cart.totalPrice(restaurant)
    val canPay = total <= walletBalance

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.tertiary)
    ) {
        ScreenHeader(title = "Your cart", onBack = onBack)

        if (restaurant == null || cart.itemCount == 0) {
            Text(
                "Your cart is empty",
                color = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier.padding(16.dp)
            )
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                restaurant.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    restaurant.menu
                        .filter { (cart.quantities[it.id] ?: 0) > 0 }
                        .forEach { item ->
                            val quantity = cart.quantities[item.id] ?: 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        formatRM(item.price * quantity),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                QuantityControl(
                                    quantity = quantity,
                                    onAdd = { onAdd(item.id) },
                                    onRemove = { onRemove(item.id) }
                                )
                            }
                        }

                    SummaryRow("Total", formatRM(total))
                    SummaryRow("Wallet balance", formatRM(walletBalance))

                    if (!canPay) {
                        Text(
                            "Not enough wallet balance. Top up in Account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        Button(
            onClick = onPlaceOrder,
            enabled = canPay,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Text("Place order • ${formatRM(total)}", style = MaterialTheme.typography.labelLarge)
        }
    }
}