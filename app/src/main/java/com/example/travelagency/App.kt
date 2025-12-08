package com.example.travelagency

import android.app.Application
import com.yandex.mapkit.MapKitFactory

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Устанавливаем ключ (добавь yandex_mapkit_api_key в res/values/keys.xml)
        MapKitFactory.setApiKey(getString(R.string.yandex_mapkit_api_key))
    }
}
