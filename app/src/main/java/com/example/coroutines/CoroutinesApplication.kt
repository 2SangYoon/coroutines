package com.example.coroutines

import android.app.Application
import com.example.coroutines.data.container.AppContainer
import com.example.coroutines.data.container.DefaultAppContainer

/**
 * 앱 수준의 Application 클래스
 * AppContainer 수명 주기를 보장하며 의존성을 제공함
 */
class CoroutinesApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()
    }
}
