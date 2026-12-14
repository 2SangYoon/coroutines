package com.example.coroutines.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * https://jsonplaceholder.typicode.com/photos 엔드포인트의 Photo 데이터 모델
 */
@Serializable
data class Photo(
    @SerialName("albumId") val albumId: Int,
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("url") val url: String,
    @SerialName("thumbnailUrl") val thumbnailUrl: String
) {
    /**
     * photo.imgSrc로 이미지 URL에 접근할 수 있도록 제공
     */
    val imgSrc: String
        get() = url
}
