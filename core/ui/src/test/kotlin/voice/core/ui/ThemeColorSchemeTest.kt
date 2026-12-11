package voice.core.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemeColorSchemeTest {

  private val context: Application = ApplicationProvider.getApplicationContext()

  @Test
  fun `each theme is black on white for e-ink`() {
    ThemeColorScheme.entries.forEach { scheme ->
      listOf(false, true).forEach { dark ->
        val colors = themeColorScheme(context, scheme, dark = dark, pureBlack = dark)

        assertEquals(Color.White, colors.surface)
        assertEquals(Color.Black, colors.onSurface)
        assertEquals(Color.Black, colors.primary)
      }
    }
  }
}
