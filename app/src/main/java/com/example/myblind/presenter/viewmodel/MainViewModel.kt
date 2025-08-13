package com.example.myblind.presenter.viewmodel

import android.os.Bundle
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myblind.domain.model.Content
import com.example.myblind.domain.usecase.ContentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Log
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.savedstate.SavedStateRegistryOwner


@HiltViewModel
class MainViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase,
//    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val doneEvent: Flow<Pair<Boolean, String>> = flowOf()
    val isLoading: Flow<Boolean> = flowOf(true)
    private val _doneEvent = MutableLiveData<Pair<Boolean, String>>()
    val doneEvent2: LiveData<Pair<Boolean, String>> = _doneEvent

    val contentList = contentUseCase.loadList().stateIn(
        initialValue = emptyList(),
        started = SharingStarted.WhileSubscribed(5000),
        scope = viewModelScope
    )


    fun deleteItem(item: Content) {
        viewModelScope.launch(Dispatchers.IO) {
            contentUseCase.delete(item).also {
                _doneEvent.postValue(Pair(it as Boolean, "삭제 성공"))
            }

        }
    }
}

//class MainViewModelFactory(
//    private val contentUseCase: ContentUseCase,
//    owner: SavedStateRegistryOwner,
//    defaultArgs: Bundle? = null
//) : AbstractSavedStateViewModelFactory(owner, defaultArgs) {
//    override fun <T : ViewModel> create(
//        key: String,
//        modelClass: Class<T>,
//        handle: SavedStateHandle
//    ): T {
//        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
//            @Suppress("UNCHECKED_CAST")
//            return MainViewModel(contentUseCase, handle) as T
//        }
//        throw IllegalArgumentException("알 수 없는 ViewModel 클래스: ${modelClass.name}")
//    }
//}
