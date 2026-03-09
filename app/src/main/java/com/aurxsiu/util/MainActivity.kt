package com.aurxsiu.util

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            /* UtilTheme {
                 Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                     Greeting(
                         name = "Android",
                         modifier = Modifier.padding(innerPadding)
                     )
                 }
             }*/
            val navigatorModel = viewModel<navigator_model>()
            main_activity(
                selectedDestination = navigatorModel.selectedDestination,
                changeDestination = { it ->
                    navigatorModel.changeDestination(it)
                }
            )

//            PlayerHost()
//            PartialBottomSheet()
//            AudioTransmitorScreen_starter()
//            SimpleBottomSheetScaffoldSample()

//            AnimatedPlayerHost()
        }
    }
}

