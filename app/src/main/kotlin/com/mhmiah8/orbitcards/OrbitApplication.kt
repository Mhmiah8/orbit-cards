package com.mhmiah8.orbitcards

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.DefaultStage
import com.pico.spatial.ui.foundation.dsl.launch
import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity

class OrbitApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch { DefaultStage { OrbitScene() } }
    }
}

class MainActivity : SpatialLaunchActivity()
