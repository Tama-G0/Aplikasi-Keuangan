package com.catatkeuangan.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import com.catatkeuangan.app.data.Wallet
import com.catatkeuangan.app.data.WalletKind

data class CatStyle(val icon: ImageVector, val color: Color)

/** Ikon dan warna untuk tiap kategori. */
fun catStyle(category: String): CatStyle = when (category) {
    "Makanan & Minuman" -> CatStyle(Icons.Filled.Restaurant, Color(0xFFFF8A3D))
    "Belanja Harian" -> CatStyle(Icons.Filled.ShoppingBasket, Color(0xFF7C5CFF))
    "Transportasi" -> CatStyle(Icons.Filled.TwoWheeler, Color(0xFF2E9BFF))
    "Tagihan" -> CatStyle(Icons.Filled.Bolt, Color(0xFFFFB020))
    "Kesehatan" -> CatStyle(Icons.Filled.LocalHospital, Color(0xFFFF5C8A))
    "Hiburan" -> CatStyle(Icons.Filled.SportsEsports, Color(0xFFB45CFF))
    "Pendidikan" -> CatStyle(Icons.Filled.School, Color(0xFF00B3C7))
    "Gaji" -> CatStyle(Icons.Filled.Payments, Color(0xFF12A36B))
    "Bonus" -> CatStyle(Icons.Filled.Stars, Color(0xFF00A88E))
    "Usaha" -> CatStyle(Icons.Filled.Storefront, Color(0xFF3F8F3A))
    "Hadiah" -> CatStyle(Icons.Filled.CardGiftcard, Color(0xFFE8559A))
    "Transfer" -> CatStyle(Icons.Filled.SwapHoriz, Color(0xFF3B6FE0))
    else -> CatStyle(Icons.Filled.Category, Color(0xFF7D8B84))
}

@Composable
fun CategoryIcon(category: String, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val s = catStyle(category)
    Box(
        modifier.size(size).clip(RoundedCornerShape(size * 0.32f)).background(s.color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
    ) { Icon(s.icon, null, tint = s.color, modifier = Modifier.size(size * 0.52f)) }
}

@Composable
fun CircleIcon(icon: ImageVector, bg: Color, tint: Color, size: Dp = 40.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.55f))
    }
}

/** Garis putus-putus ala struk kasir. */
@Composable
fun DashedDivider(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
        )
    }
}

/** Tepi bergerigi di bawah/atas kertas struk. */
@Composable
fun ZigZagEdge(color: Color, top: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(10.dp)) {
        val tooth = 14.dp.toPx()
        val path = androidx.compose.ui.graphics.Path()
        if (top) {
            path.moveTo(0f, size.height)
            var x = 0f
            while (x < size.width) {
                path.lineTo(x + tooth / 2, 0f); path.lineTo(x + tooth, size.height); x += tooth
            }
        } else {
            path.moveTo(0f, 0f)
            var x = 0f
            while (x < size.width) {
                path.lineTo(x + tooth / 2, size.height); path.lineTo(x + tooth, 0f); x += tooth
            }
        }
        path.close()
        drawPath(path, color)
    }
}

fun walletKindIcon(kind: WalletKind): ImageVector = when (kind) {
    WalletKind.TUNAI -> Icons.Filled.Payments
    WalletKind.BANK -> Icons.Filled.AccountBalance
    WalletKind.EWALLET -> Icons.Filled.Smartphone
}

fun Wallet.uiColor() = Color(color)

/** Inisial dompet di dalam kotak berwarna khas dompet. */
@Composable
fun WalletBadge(wallet: Wallet?, size: Dp = 36.dp) {
    val c = wallet?.uiColor() ?: Color(0xFF7D8B84)
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(c),
        contentAlignment = Alignment.Center,
    ) {
        Icon(walletKindIcon(wallet?.kind ?: WalletKind.TUNAI), null, tint = Color.White, modifier = Modifier.size(size * 0.55f))
    }
}

/** Baris pilihan dompet yang bisa digeser. */
@Composable
fun WalletPicker(
    wallets: List<Wallet>,
    selectedId: Long,
    balances: Map<Long, Long>,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
    excludeId: Long? = null,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(0.dp),
) {
    LazyRow(modifier, contentPadding = contentPadding, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(wallets.filter { it.id != excludeId }, key = { it.id }) { w ->
            val sel = w.id == selectedId
            val c = w.uiColor()
            Row(
                Modifier.clip(RoundedCornerShape(16.dp))
                    .background(if (sel) c.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerLowest)
                    .border(2.dp, if (sel) c else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .clickable { onSelect(w.id) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WalletBadge(w, 32.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(w.name, style = MaterialTheme.typography.labelLarge, fontWeight = if (sel) FontWeight.Bold else FontWeight.SemiBold)
                    Text(rupiah(balances[w.id] ?: 0), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
