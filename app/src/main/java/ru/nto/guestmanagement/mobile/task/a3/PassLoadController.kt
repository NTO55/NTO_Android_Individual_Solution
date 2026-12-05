package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = mutableState

    private var hasStarted = false
    private var isLoading = false

    fun start() {
        if (hasStarted || isLoading) return
        hasStarted = true
        loadInitial()
    }

    fun refresh() {
        val current = mutableState.value as? PassScreenState.Content ?: return
        if (isLoading) return

        mutableState.value = current.copy(isRefreshing = true)
        loadContent(previousData = current.data)
    }

    fun retry() {
        if (mutableState.value !is PassScreenState.InitialError || isLoading) return

        mutableState.value = PassScreenState.InitialLoading
        loadInitial()
    }

    private fun loadInitial() {
        if (isLoading) return
        isLoading = true
        scope.launch {
            try {
                val result = repository.load()
                mutableState.value = result.fold(
                    onSuccess = { data ->
                        PassScreenState.Content(
                            data = data,
                            isRefreshing = false,
                            isOffline = false,
                        )
                    },
                    onFailure = { error ->
                        PassScreenState.InitialError(
                            error.message?.takeIf { it.isNotBlank() }
                                ?: "Не удалось загрузить пропуск",
                        )
                    },
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                mutableState.value = PassScreenState.InitialError(
                    error.message?.takeIf { it.isNotBlank() }
                        ?: "Не удалось загрузить пропуск",
                )
            } finally {
                isLoading = false
            }
        }
    }

    private fun loadContent(previousData: ru.nto.guestmanagement.mobile.model.PassData) {
        if (isLoading) return
        isLoading = true
        scope.launch {
            try {
                val result = repository.load()
                mutableState.value = result.fold(
                    onSuccess = { data ->
                        PassScreenState.Content(
                            data = data,
                            isRefreshing = false,
                            isOffline = false,
                        )
                    },
                    onFailure = {
                        PassScreenState.Content(
                            data = previousData,
                            isRefreshing = false,
                            isOffline = true,
                        )
                    },
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableState.value = PassScreenState.Content(
                    data = previousData,
                    isRefreshing = false,
                    isOffline = true,
                )
            } finally {
                isLoading = false
            }
        }
    }
}
