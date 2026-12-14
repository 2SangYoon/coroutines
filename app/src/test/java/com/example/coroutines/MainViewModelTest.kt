package com.example.coroutines

import com.example.coroutines.rules.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun fetchPhotos_success_changesLoadingToSuccess() = runTest {
        val viewModel = MainViewModel(FakePhotosRepository())

        runCurrent()
        assertEquals(TaskUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(TaskUiState.Success(FakePhotoData.photos), viewModel.uiState.value)
    }

    @Test
    fun fetchPhotos_networkFailure_changesLoadingToError() = runTest {
        val viewModel = MainViewModel(FakePhotosRepository(failure = IOException("no network")))

        runCurrent()
        assertEquals(TaskUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(TaskUiState.Error("no network"), viewModel.uiState.value)
    }

    @Test
    fun fetchPhotos_retryAfterFailure_recoversToSuccess() = runTest {
        val repository = FakePhotosRepository(failure = IOException("no network"))
        val viewModel = MainViewModel(repository)
        advanceUntilIdle()
        assertEquals(TaskUiState.Error("no network"), viewModel.uiState.value)

        repository.failure = null
        viewModel.fetchPhotos()
        runCurrent()
        assertEquals(TaskUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(TaskUiState.Success(FakePhotoData.photos), viewModel.uiState.value)
    }
}
