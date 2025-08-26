package com.example.basicpos

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.basicpos.ui.theme.BasicPOSTheme
import kotlin.math.absoluteValue

// ✅ Product data class
data class POSProduct(val name: String, val price: Double, val imageRes: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BasicPOSTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    POSScreen()
                }
            }
        }
    }
}

@Composable
fun POSScreen() {
    val context = LocalContext.current

    // ✅ Proper state handling with remember
    val cartList = remember { mutableStateMapOf<POSProduct, Int>() }
    var cartTotal by remember { mutableStateOf(0.0) }

    // ✅ Static product list (no remember needed)
    val productList = listOf(
        POSProduct("Coffee", 3.0, R.drawable.coffee),
        POSProduct("Sandwich", 5.0, R.drawable.sandwich),
        POSProduct("Cake", 4.0, R.drawable.cake),
        POSProduct("Juice", 2.5, R.drawable.juice),
        POSProduct("Tea", 2.0, R.drawable.tea),
        POSProduct("Burger", 6.0, R.drawable.burger),
        POSProduct("Pizza", 8.0, R.drawable.pizza),
        POSProduct("Pasta", 7.0, R.drawable.pasta),
        POSProduct("Smoothie", 4.5, R.drawable.smoothie)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF141E30), Color(0xFF243B55))
                )
            )
            .padding(12.dp)
    ) {
        // ================= Header =================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🍴 My Store",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Total: $${"%.2f".format(cartTotal)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFFFD54F)
            )

            Button(
                onClick = { Toast.makeText(context, "Logged out!", Toast.LENGTH_SHORT).show() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
            ) {
                Text("Logout", color = Color.White)
            }
        }

        // ================= Product Grid =================
        Text(
            text = "Products",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(items = productList) { product ->
                ProductCardWithImage(
                    product = product,
                    quantity = cartList[product] ?: 0,
                    onIncrement = {
                        cartList[product] = (cartList[product] ?: 0) + 1
                        cartTotal += product.price
                    },
                    onDecrement = {
                        val currentQty = cartList[product] ?: 0
                        if (currentQty > 0) {
                            cartList[product] = currentQty - 1
                            cartTotal -= product.price
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ================= Order Summary =================
        // ================= Order Summary =================
        Text(
            text = "Order Summary",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.85f)) // ✅ brighter bg
                .padding(8.dp)
        ) {
            val itemsList = cartList.entries.toList()
            items(itemsList.size) { index ->
                val entry = itemsList[index]
                val product = entry.key
                val quantity = entry.value
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${product.name} x $quantity",
                        fontSize = 16.sp,
                        color = Color.Black, // ✅ visible now
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "$${"%.2f".format(product.price * quantity)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32) // ✅ dark green for price
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ================= Checkout Button =================
        Button(
            onClick = {
                if (cartList.isEmpty() || cartTotal == 0.0) {
                    Toast.makeText(context, "Cart is empty!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        context,
                        "Checkout successful! Total: $${"%.2f".format(cartTotal)}",
                        Toast.LENGTH_LONG
                    ).show()
                    cartList.clear()
                    cartTotal = 0.0
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
        ) {
            Text("Checkout", fontSize = 18.sp, color = Color.White)
        }
    }
}

@Composable
fun ProductCardWithImage(
    product: POSProduct,
    quantity: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Product Image
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = product.name,
                modifier = Modifier
                    .height(80.dp)
                    .fillMaxWidth(),
                contentScale = ContentScale.Fit
            )

            // Product Name & Price
            Text(product.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            Text(
                "$${product.price}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFB2FF59)
            )

            // Quantity Selector
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = { onDecrement() },
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEEEEEE)),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black) }

                Spacer(modifier = Modifier.width(12.dp))

                Text(quantity.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = { onIncrement() },
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEEEEEE)),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black) }
            }
        }
    }
}
