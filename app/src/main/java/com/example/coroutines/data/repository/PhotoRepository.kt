package com.example.coroutines.data.repository

import com.example.coroutines.data.api.PhotoApiService
import com.example.coroutines.data.model.Photo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Mars Photos 데이터를 관리하는 Repository 인터페이스
 */
interface MarsPhotosRepository {
    suspend fun getPhotos(): List<Photo>
}

/**
 * Retrofit PhotoApiService를 주입받아 네트워크 통신을 수행하는 구현체
 */
class NetworkMarsPhotosRepository(
    private val photoApiService: PhotoApiService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MarsPhotosRepository {

    // 교안의 IO 전환 구조를 명시하고, 테스트에서는 Dispatcher를 교체할 수 있게 합니다.
    override suspend fun getPhotos(): List<Photo> = withContext(ioDispatcher) {
        photoApiService.getPhotos()
    }
}
