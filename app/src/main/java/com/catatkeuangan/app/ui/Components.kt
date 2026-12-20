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
