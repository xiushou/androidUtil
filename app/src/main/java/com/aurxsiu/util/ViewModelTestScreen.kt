package com.aurxsiu.util

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * 这玩意在导航栏中如果重新进入状态会重新清除,我认为可能是重新创建了
 * TODO: 如何保存状态(我觉得实在不行数据库吧...)
 * */
class aur_view_model : ViewModel() {
    var content by mutableIntStateOf(0)
        private set

    fun change_content() {
        content++
    }
}

@Composable
fun ViewModelTestScreen_starter() {
    val aur_model = viewModel<aur_view_model>()
    ViewModelTestScreen(aur_model.content, { aur_model.change_content() })
}

@Composable
fun ViewModelTestScreen(
    count: Int,
    change_content: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "$count")
        Button(
            onClick = {
                change_content()
            }) {
            Text(text = "button")
        }
    }
}