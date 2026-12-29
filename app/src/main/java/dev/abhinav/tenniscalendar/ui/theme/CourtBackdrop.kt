package dev.abhinav.tenniscalendar.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import dev.abhinav.tenniscalendar.model.Tour

/** The tour being viewed, so full-screen dialogs share the calendar's backdrop without passing it. */
val LocalTour = compositionLocalOf { Tour.ATP }

private const val TOUR_FADE_MS = 600

/**
 * App-wide backdrop: a wash of the tour's color fading into the theme background, with faint
 * court lines and an oversized tennis ball in the top corner. Cross-fades when the tour changes.
 *
 * With [showCourt] off, for screens whose text sits straight on the backdrop, the lines are left out
 * and the wash and ball shrink into the header.
 */
@Composable
fun Modifier.courtBackdrop(tour: Tour = LocalTour.current, showCourt: Boolean = true): Modifier {
    val dark = isAppInDarkTheme()
    val base = MaterialTheme.colorScheme.background
    val top by animateColorAsState(TennisTokens.backdropTop(tour, dark), tween(TOUR_FADE_MS), label = "backdropTop")
    val glow by animateColorAsState(TennisTokens.backdropGlow(tour, dark), tween(TOUR_FADE_MS), label = "backdropGlow")
    val line = if (dark) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.75f)
    // White over the wash rather than yellow, which turns brown on the WTA magenta.
    val ball = Color.White.copy(alpha = if (dark) 0.09f else 0.35f)
    val seam = if (dark) TennisTokens.BallYellow.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.9f)

    return drawWithCache {
        val w = size.width
        val h = size.height
        val wash = Brush.verticalGradient(0f to top, (if (showCourt) 0.55f else 0.35f) to base, 1f to base)
        val lowGlow = Brush.radialGradient(
            listOf(glow, glow.copy(alpha = 0f)), center = Offset(0f, h), radius = w * 1.1f,
        )

        val ballRadius = minOf(w, h) * (if (showCourt) 0.32f else 0.2f)
        val ballCenter = Offset(w - ballRadius * 0.35f, ballRadius * 0.55f)
        val ballPath = Path().apply { addOval(Rect(ballCenter, ballRadius)) }
        val seamStroke = Stroke(3.dp.toPx())
        val lineWidth = 2.dp.toPx()
        // Gone by mid-screen, so the lines never run through the month grid.
        val lineBrush = Brush.verticalGradient(listOf(line, line.copy(alpha = 0f)), startY = h * 0.12f, endY = h * 0.5f)

        onDrawBehind {
            drawRect(wash)
            drawRect(lowGlow)

            if (showCourt) {
                // Half a court in perspective: far baseline, service line, sidelines and center line.
                val farY = h * 0.12f
                val serviceY = h * 0.34f
                val spread = { y: Float -> w * (0.30f + 0.55f * y / h) }
                val mid = w / 2
                drawLine(lineBrush, Offset(mid - spread(farY), farY), Offset(mid + spread(farY), farY), lineWidth)
                drawLine(lineBrush, Offset(mid - spread(serviceY), serviceY), Offset(mid + spread(serviceY), serviceY), lineWidth)
                drawLine(lineBrush, Offset(mid - spread(farY), farY), Offset(mid - spread(h), h), lineWidth)
                drawLine(lineBrush, Offset(mid + spread(farY), farY), Offset(mid + spread(h), h), lineWidth)
                drawLine(lineBrush, Offset(mid, serviceY), Offset(mid, h), lineWidth)
            }

            clipPath(ballPath) {
                drawCircle(ball, ballRadius, ballCenter)
                drawCircle(seam, ballRadius, ballCenter - Offset(ballRadius * 1.35f, 0f), style = seamStroke)
                drawCircle(seam, ballRadius, ballCenter + Offset(ballRadius * 1.35f, 0f), style = seamStroke)
            }
        }
    }
}
