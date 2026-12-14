package com.example.coroutines

import com.example.coroutines.data.model.Photo
import com.example.coroutines.data.repository.MarsPhotosRepository
import java.io.IOException
import kotlinx.coroutines.delay

object FakePhotoData {
    val photos = listOf(
        Photo(1, 1, "테스트 사진 1", "https://example.com/1.jpg", "https://example.com/1-thumb.jpg"),
        Photo(1, 2, "테스트 사진 2", "https://example.com/2.jpg", "https://example.com/2-thumb.jpg"),
    )
}

/** 네트워크 없이 성공, 실패, 복구를 제어하는 테스트 전용 저장소입니다. */
class FakePhotosRepository(
    var failure: IOException? = null,
) : MarsPhotosRepository {
    override suspend fun getPhotos(): List<Photo> {
        // runTest의 가상 시간으로 건너뜁니다. 앱의 실제 요청에는 지연을 넣지 않습니다.
        delay(1_000)
        failure?.let { throw it }
        return FakePhotoData.photos
    }
}
