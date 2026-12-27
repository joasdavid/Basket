package pt.jvp.basket

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import pt.jvp.basket.di.appModule

class BasketApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BasketApplication)
            modules(appModule)
        }
    }
}
