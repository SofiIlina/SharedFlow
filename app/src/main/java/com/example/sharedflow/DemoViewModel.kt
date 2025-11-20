package com.example.sharedflow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class DemoViewModel : ViewModel() {

    private val _sharedFlow = MutableSharedFlow<Int>() // изменяемый SharedFlow для ОТПРАВКИ данных
    val sharedFlow = _sharedFlow.asSharedFlow() // публичная версия

    init {
        sharedFlowInit()
    }


    //  для запуска потока с использованием области видимости модели представления
    //  Это гарантирует, что поток завершится при уничтожении модели представления
    private fun sharedFlowInit() {
        viewModelScope.launch {
            for (i in 1..1000) {
                delay(2000)
                println("Emitting $i")
                _sharedFlow.emit(i)
            }
        }
    }
}