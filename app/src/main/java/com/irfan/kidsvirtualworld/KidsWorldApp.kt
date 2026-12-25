package com.irfan.kidsvirtualworld

import android.app.Application
import com.irfan.kidsvirtualworld.sim.WorldEngine

class KidsWorldApp : Application() {

    lateinit var engine: WorldEngine
        private set

    override fun onCreate() {
        super.onCreate()
        engine = WorldEngine(this)
        engine.start()
    }
}
