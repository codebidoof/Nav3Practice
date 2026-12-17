package com.plcoding.nav3_guide.auth

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedAuthViewModel: ViewModel() {

    init {
        println("SharedAuthViewModel: init")
    }

    private val _counter = MutableStateFlow(0)
    val counter = _counter.asStateFlow()

    fun bump() {
        _counter.value++
    }

    override fun onCleared() {
        super.onCleared()
        println("SharedAuthViewModel: cleared")
    }
}