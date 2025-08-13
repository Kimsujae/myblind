package com.example.myblind.presenter.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myblind.domain.model.Content
import com.example.myblind.domain.usecase.ContentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class InputViewModel @Inject constructor(
    private val contentUseCase: ContentUseCase
) : ViewModel() {
    private val _doneEvent = MutableLiveData<Pair<Boolean, String>>()
    val doneEvent: LiveData<Pair<Boolean, String>> = _doneEvent

    var category = MutableLiveData<String>("")
    var title = MutableLiveData<String>("")
    var content = MutableLiveData<String>("")
    private var item: Content? = null

    fun initData(item: Content?) {
        this.item = item
        item?.let {
            category.value = it.category
            title.value = it.title
            content.value = it.content
        }

    }

    fun insertData() {
        val categoryValue = category.value
        val titleValue = title.value
        val contentValue = content.value
        if (categoryValue.isNullOrEmpty() || titleValue.isNullOrEmpty() || contentValue.isNullOrEmpty()) {
            _doneEvent.value = Pair(false, "모든 항목을 입력해주세요.")
            return

        }
        viewModelScope.launch(Dispatchers.IO) {
            contentUseCase.save(
                item?.copy(
                    category = categoryValue,
                    title = titleValue,
                    content = contentValue
                ) ?: Content(category = categoryValue, title = titleValue, content = contentValue)
                    .also {
                        _doneEvent.postValue(Pair(true, if (it as Boolean) "저장 성공" else "저장 실패"))
                    })
        }
    }


}