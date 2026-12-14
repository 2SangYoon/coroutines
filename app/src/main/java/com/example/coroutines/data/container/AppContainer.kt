package com.example.coroutines.data.container

import com.example.coroutines.data.api.PhotoApiService
import com.example.coroutines.data.repository.MarsPhotosRepository
import com.example.coroutines.data.repository.NetworkMarsPhotosRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * 앱 전역의 의존성을 제공하는 AppContainer 인터페이스
 */
interface AppContainer {
    val marsPhotosRepository: MarsPhotosRepository
}

/**
 * DefaultAppContainer: Retrofit, PhotoApiService, MarsPhotosRepository를 by lazy로 조립하는 기본 구현체
 */
class DefaultAppContainer : AppContainer {

    private val baseUrl = "https://jsonplaceholder.typicode.com/"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val photoApiService: PhotoApiService by lazy {
        retrofit.create(PhotoApiService::class.java)
    }

    override val marsPhotosRepository: MarsPhotosRepository by lazy {
        NetworkMarsPhotosRepository(photoApiService)
    }
}
