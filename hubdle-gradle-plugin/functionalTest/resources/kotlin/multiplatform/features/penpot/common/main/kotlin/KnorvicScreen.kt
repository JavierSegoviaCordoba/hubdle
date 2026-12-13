@file:Suppress("PackageDirectoryMismatch")

package multiplatform.features.penpot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import com.knorvic.design.KnorvicTheme

@Composable
fun KnorvicScreen() {
    KnorvicTheme(manrope = FontFamily.SansSerif, spaceGrotesk = FontFamily.Monospace) {
        Box(Modifier.background(KnorvicTheme.color.surface).padding(KnorvicTheme.space._4)) {
            Text("Knorvic", style = KnorvicTheme.type.body, color = MaterialTheme.colorScheme.error)
        }
    }
}
