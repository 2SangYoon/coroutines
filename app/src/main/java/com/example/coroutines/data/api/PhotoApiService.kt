package com.example.coroutines.data.api

import com.example.coroutines.data.model.Photo
import retrofit2.http.GET

/**
 * Retrofit API 인터페이스 정의
 * suspend 함수를 사용하여 코루틴에서 호출 가능하도록 작성
 */
interface PhotoApiService {
    @GET("photos")
    suspend fun getPhotos(): List<Photo>
}
