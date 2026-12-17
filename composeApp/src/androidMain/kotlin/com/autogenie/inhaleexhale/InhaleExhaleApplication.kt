package com.autogenie.inhaleexhale

import android.app.Application
import com.autogenie.inhaleexhale.app.di.initKoin
import org.koin.android.ext.koin.androidContext

class InhaleExhaleApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@InhaleExhaleApplication) }
    }
}
