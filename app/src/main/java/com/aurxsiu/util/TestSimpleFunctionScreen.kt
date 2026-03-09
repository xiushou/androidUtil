package com.aurxsiu.util

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

@Composable
fun TestSimpleFunctionScreen(modifier: Modifier = Modifier) {
    var context = LocalContext.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = {
            //compose函数只能在compose渲染阶段调用,不能在回调函数中使用,所以必须先在外围获取context后传入
            test_function(context)
        }) { Text(text = "test button") }
    }
}

fun test_function(context: Context) {
    Toast.makeText(context, "Hello", Toast.LENGTH_SHORT).show()
}