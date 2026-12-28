package br.com.receitanamedida

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.receitanamedida.data.share.RecipeShareCache
import br.com.receitanamedida.presentation.ads.AdsCoordinator
import br.com.receitanamedida.presentation.navigation.RecipeNavigation
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var shareCache: RecipeShareCache
    @Inject lateinit var adsCoordinator: AdsCoordinator

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            RecipeNavigation(
                applySystemBars = ::applySystemBars,
                writePng = shareCache::writePng,
                adsCoordinator = adsCoordinator,
            )
        }
    }

    private fun applySystemBars(darkTheme: Boolean) {
        val statusBarStyle = if (darkTheme) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        val navigationBarStyle = if (darkTheme) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, LIGHT_NAVIGATION_BAR_FALLBACK)
        }

        enableEdgeToEdge(
            statusBarStyle = statusBarStyle,
            navigationBarStyle = navigationBarStyle,
        )
    }

    private companion object {
        const val LIGHT_NAVIGATION_BAR_FALLBACK = 0x66000000
    }
}
