package com.azad.xchill

import android.app.Application
import com.azad.xchill.core.data.seeder.DataSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class NanoPlayApp : Application() {

    @Inject
    lateinit var dataSeeder: DataSeeder

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber Logging
        Timber.plant(Timber.DebugTree())

        // Seed data in background
        CoroutineScope(Dispatchers.IO).launch {
            try {
                dataSeeder.seedIfNeeded()
            } catch (e: Exception) {
                Timber.e(e, "Data seeding failed")
            }
        }
    }
}
