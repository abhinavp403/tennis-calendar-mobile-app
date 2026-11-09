package dev.abhinav.tenniscalendar.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.abhinav.tenniscalendar.model.Surface
import dev.abhinav.tenniscalendar.ui.theme.surfaceAccent

/** A surface label tinted in its color, e.g. a green "Grass" pill. Shared by every surface badge. */
@Composable
fun SurfacePill(surface: Surface, modifier: Modifier = Modifier) {
    val color = surfaceAccent(surface)
    Text(
        text = surface.label,
        color = color,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}
