package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@Composable
fun LiveMomentumGraph(
    matchId: String,
    teamA: String,
    teamB: String,
    modifier: Modifier = Modifier
) {
    // Generate deterministic values based on match ID seed
    val points = remember(matchId) {
        val seed = matchId.hashCode().toLong()
        val rand = Random(seed)
        List(14) { i ->
            val base = kotlin.math.sin(i * 0.6) * 0.5
            val noise = rand.nextDouble(-0.4, 0.4)
            (base + noise).coerceIn(-1.0, 1.0)
        }
    }

    val teamAPossession = remember(points) {
        val count = points.count { it >= 0 }
        val pct = (count.toFloat() / points.size * 100).toInt().coerceIn(35, 65)
        pct
    }
    val teamBPossession = 100 - teamAPossession

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF242535))
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(Color(0xFF10FF70), RoundedCornerShape(100))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE MOMENTUM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = Color.White
                    )
                }
                
                Text(
                    text = "$teamA $teamAPossession% - $teamBPossession% $teamB",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = Color(0xFF10FF70)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Canvas Drawing momentum line/area chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val paddingX = 10f
                    val stepX = (w - paddingX * 2) / (points.size - 1)
                    val midY = h / 2f

                    // Draw 0% neutral horizontal divider
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.2f),
                        start = Offset(0f, midY),
                        end = Offset(w, midY),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    // Gather coordinates
                    val coords = points.mapIndexed { i, value ->
                        val x = paddingX + i * stepX
                        val y = midY - (value.toFloat() * (h / 2.2f))
                        Offset(x, y)
                    }

                    // 1. Draw solid color area highlights for Team A (dominating regions above midY)
                    val pathA = Path()
                    pathA.moveTo(paddingX, midY)
                    coords.forEach { pt ->
                        if (pt.y < midY) {
                            pathA.lineTo(pt.x, pt.y)
                        } else {
                            pathA.lineTo(pt.x, midY)
                        }
                    }
                    pathA.lineTo(coords.last().x, midY)
                    pathA.close()
                    drawPath(
                        path = pathA,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF10FF70).copy(alpha = 0.15f), Color.Transparent),
                            startY = 0f,
                            endY = midY
                        )
                    )

                    // 2. Draw solid color area highlights for Team B (dominating regions below midY)
                    val pathB = Path()
                    pathB.moveTo(paddingX, midY)
                    coords.forEach { pt ->
                        if (pt.y > midY) {
                            pathB.lineTo(pt.x, pt.y)
                        } else {
                            pathB.lineTo(pt.x, midY)
                        }
                    }
                    pathB.lineTo(coords.last().x, midY)
                    pathB.close()
                    drawPath(
                        path = pathB,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xFFFF9800).copy(alpha = 0.12f)),
                            startY = midY,
                            endY = h
                        )
                    )

                    // 3. Draw smoothed spline momentum line
                    val linePath = Path()
                    if (coords.isNotEmpty()) {
                        linePath.moveTo(coords[0].x, coords[0].y)
                        for (i in 0 until coords.size - 1) {
                            val p1 = coords[i]
                            val p2 = coords[i + 1]
                            val controlX = (p1.x + p2.x) / 2f
                            linePath.quadraticBezierTo(p1.x, p1.y, controlX, (p1.y + p2.y) / 2f)
                        }
                        linePath.lineTo(coords.last().x, coords.last().y)
                    }

                    // Highlight line with thick stroke
                    drawPath(
                        path = linePath,
                        color = Color(0xFF10FF70),
                        style = Stroke(
                            width = 6f,
                            miter = 2f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Glow effect line under
                    drawPath(
                        path = linePath,
                        color = Color(0xFF10FF70).copy(alpha = 0.3f),
                        style = Stroke(
                            width = 12f,
                            miter = 2f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Draw active pulse cursor on last point
                    if (coords.isNotEmpty()) {
                        val lastPt = coords.last()
                        drawCircle(
                            color = Color(0xFF10FF70),
                            radius = 6f,
                            center = lastPt
                        )
                        drawCircle(
                            color = Color(0xFF10FF70).copy(alpha = 0.4f),
                            radius = 12f,
                            center = lastPt,
                            style = Stroke(width = 3f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "◀ $teamA Dominating",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.4f)
                )
                Text(
                    text = "Neutral Midfield Duel",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.25f)
                )
                Text(
                    text = "Dominating $teamB ▶",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.4f)
                )
            }
        }
    }
}
