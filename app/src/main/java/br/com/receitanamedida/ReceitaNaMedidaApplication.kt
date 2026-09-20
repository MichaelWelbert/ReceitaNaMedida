package br.com.receitanamedida

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import br.com.receitanamedida.core.ads.AdsCoordinator
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ReceitaNaMedidaApplication : Application() {
    @Inject lateinit var adsCoordinator: AdsCoordinator

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(receitaAppCheckProviderFactory())
        adsCoordinator.start(this)
    }
}
