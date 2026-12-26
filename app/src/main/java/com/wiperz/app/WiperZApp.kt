package com.wiperz.app

import android.app.Application
import com.wiperz.app.data.UserPrefs
import com.wiperz.app.shizuku.ShizukuManager

class WiperZApp : Application() {
    lateinit var prefs: UserPrefs
        private set
    lateinit var shizuku: ShizukuManager
        private set

    override fun onCreate() {
        super.onCreate()
        prefs = UserPrefs(this)
        shizuku = ShizukuManager(this)
        shizuku.register()
    }
}
