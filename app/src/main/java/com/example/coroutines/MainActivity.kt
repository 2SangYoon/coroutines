package com.example.coroutines

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.coroutines.data.model.Photo
import com.example.coroutines.data.repository.MarsPhotosRepository
import com.example.coroutines.ui.theme.CoroutinesTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 1. UI 상태 정의 (Loading, Success, Error 3가지 상태)
 */
sealed interface TaskUiState {
    object Loading : TaskUiState
    data class Success(val photos: List<Photo>) : TaskUiState
    data class Error(val errorMessage: String) : TaskUiState
}

/**
 * 2. ViewModel 작성 (MarsPhotosRepository 생성자 주입)
 */
class MainViewModel(
    private val marsPhotosRepository: MarsPhotosRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TaskUiState>(TaskUiState.Loading)
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        // ViewModel 생성 시 즉시 API 호출
        fetchPhotos()
    }

    fun fetchPhotos() {
        viewModelScope.launch {
            // 1. Loading 상태로 변경
            _uiState.value = TaskUiState.Loading

            try {
                // 주입받은 MarsPhotosRepository를 통해 데이터 수신
                val photos = marsPhotosRepository.getPhotos()
                
                // 2. Success 상태로 변경 및 결과 저장
                _uiState.value = TaskUiState.Success(photos)
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                // 3. Error 상태로 변경 및 에러 메시지 저장
                _uiState.value = TaskUiState.Error(
                    e.message ?: "네트워크 요청 중 알 수 없는 오류가 발생했습니다."
                )
            }
        }
    }

    companion object {
        /**
         * ViewModelProvider.Factory (viewModelFactory DSL 방식)
         * AppContainer의 marsPhotosRepository를 주입하여 ViewModel 인스턴스 생성
         */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CoroutinesApplication)
                val marsPhotosRepository = application.container.marsPhotosRepository
                MainViewModel(marsPhotosRepository = marsPhotosRepository)
            }
        }
    }
}

/**
 * 3. MainActivity
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoroutinesTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CoroutinesPracticeScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

/**
 * 4. Compose UI 화면 (Loading, Success, Error 3가지 상태에 따른 메시지 출력)
 */
@Composable
fun CoroutinesPracticeScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Retrofit Photos (3가지 상태)",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 재요청 버튼
        Button(
            onClick = { viewModel.fetchPhotos() },
            enabled = uiState !is TaskUiState.Loading
        ) {
            Text(text = "데이터 다시 요청하기")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // UI 상태 (Loading, Success, Error) 분기 처리 및 메시지 출력
        when (val state = uiState) {
            is TaskUiState.Loading -> {
                // 1. Loading 상태
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "⏳ [Loading] 데이터를 불러오는 중입니다...",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            is TaskUiState.Success -> {
                // 2. Success 상태
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✅ [Success] 총 ${state.photos.size}개의 Photo 데이터를 성공적으로 불러왔습니다!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // 목록 Grid 표출 (상위 30개 표시)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.photos.take(30), key = { photo -> photo.id }) { photo ->
                            PhotoItem(photo = photo)
                        }
                    }
                }
            }
            is TaskUiState.Error -> {
                // 3. Error 상태
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "❌ [Error] 작업 실패!\n${state.errorMessage}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * 개별 Photo 아이템 카드 (Coil 3 AsyncImage - Placeholder, Error, 접근성 적용)
 */
@Composable
fun PhotoItem(photo: Photo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(photo.imgSrc)
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(R.drawable.loading_img),
                error = painterResource(R.drawable.ic_broken_image),
                // TalkBack 등 스크린 리더를 위한 접근성 설명 설정
                contentDescription = stringResource(
                    R.string.photo_content_description,
                    photo.id,
                    photo.title
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = photo.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CoroutinesPracticeScreenPreview() {
    CoroutinesTheme {
        CoroutinesPracticeScreen()
    }
}