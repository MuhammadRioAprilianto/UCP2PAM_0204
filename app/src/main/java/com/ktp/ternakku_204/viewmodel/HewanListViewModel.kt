package com.ktp.ternakku_204.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ktp.ternakku_204.model.Hewan
import com.ktp.ternakku_204.repository.AuthRepository
import com.ktp.ternakku_204.repository.HewanRepository
import com.ktp.ternakku_204.util.Resource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface HewanListEvent {
    data class ShowMessage(val text: String) : HewanListEvent
    data object SessionExpired : HewanListEvent
    data object LoggedOut : HewanListEvent
}

class HewanListViewModel(
    private val hewanRepo: HewanRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<Resource<List<Hewan>>>(Resource.Loading)
    val listState: StateFlow<Resource<List<Hewan>>> = _listState.asStateFlow()

    val query = MutableStateFlow("")

    val visible: StateFlow<List<Hewan>> = combine(_listState, query) { state, q ->
        val items = (state as? Resource.Success)?.data.orEmpty()
        val keyword = q.trim()
        if (keyword.isBlank()) {
            items
        } else {
            items.filter { hewan ->
                hewan.nama.contains(keyword, ignoreCase = true) ||
                    hewan.jenis.contains(keyword, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _events = Channel<HewanListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _listState.value = Resource.Loading
            when (val result = hewanRepo.getAll()) {
                is Resource.Success -> {
                    _listState.value = result
                }
                is Resource.Error -> {
                    _listState.value = result
                    handleError(result)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val result = hewanRepo.delete(id)) {
                is Resource.Success -> {
                    _events.send(
                        HewanListEvent.ShowMessage(
                            result.data.message.ifBlank { "Data hewan berhasil dihapus" }
                        )
                    )
                    load()
                }
                is Resource.Error -> {
                    handleError(result)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.logout()
            _events.send(HewanListEvent.LoggedOut)
        }
    }

    private suspend fun handleError(error: Resource.Error) {
        if (error.code == 401 || error.code == 403) {
            authRepo.logout()
            _events.send(HewanListEvent.SessionExpired)
        } else {
            _events.send(HewanListEvent.ShowMessage(error.message))
        }
    }
}
