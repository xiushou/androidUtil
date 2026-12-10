package com.aurxsiu.util

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.unit.dp
import com.aurxsiu.util.screen.AlbumScreen
import com.aurxsiu.util.screen.ClockView
import com.aurxsiu.util.screen.ComposePreviewList
import com.aurxsiu.util.screen.MemoScreen_starter
import com.aurxsiu.util.screen.MusicPlayerScreen
import com.aurxsiu.util.screen.PlaylistScreen
import com.aurxsiu.util.screen.WifiQR.screen.QrScanPage
import com.aurxsiu.util.screen.SongsScreen
import com.aurxsiu.util.screen.TestSimpleFunctionScreen
import com.aurxsiu.util.screen.ViewModelTestScreen_starter
import com.aurxsiu.util.screen.WebDavScreen_starter
import com.aurxsiu.util.screen.WifiQR.AppWifiQR
import kotlinx.coroutines.CoroutineScope

class navigator_model : ViewModel() {
    var selectedDestination by mutableIntStateOf(Destination.SONGS.ordinal)
        private set

    fun changeDestination(newDestination: Int) {
        selectedDestination = newDestination
    }
}

enum class Destination(
    val route: String,
    val label: String,
    val contentDescription: String
) {

    VIEWMODEL("view_model", "ViewModel", "ViewModel"),
    BUTTON_FOR_TEST("button for test", "Button for test", "Button for test"),
    PREVIEW("preview", "Preview", "Preview"),
    SONGS("songs", "Songs", "Songs"),
    ALBUM("album", "Album", "Album"),
    PLAYLISTS("playlist", "Playlist", "Playlist"),
    CLOCK1("clock1", "Clock1", "Clock1"),
    MUSIC_PLAYER("music player","music player","music player"),
    QR_SCAN("qr scan","qr scan","qr scan"),
    WIFI_QR("wifi qr","wifi qr","wifi qr"),
    WEBDAV("webdav", "WebDAV", "WebDAV"),
    MEMO("memo", "备忘录", "备忘录")
    ;

    val screen: @Composable () -> Unit
        get() = when (this) {
            SONGS -> {
                { SongsScreen() }
            }

            ALBUM -> {
                { AlbumScreen() }
            }

            PLAYLISTS -> {
                { PlaylistScreen() }
            }

            VIEWMODEL -> {
                { ViewModelTestScreen_starter() }
            }

            BUTTON_FOR_TEST -> {
                { TestSimpleFunctionScreen() }
            }

            PREVIEW -> {
                { ComposePreviewList() }
            }

            CLOCK1 -> {
                { ClockView() }
            }

            MUSIC_PLAYER ->{
                {
                    MusicPlayerScreen()
                }
            }

            QR_SCAN ->{
                {
                    QrScanPage()
                }
            }

            WIFI_QR ->{
                {
                    AppWifiQR()
                }
            }

            WEBDAV ->{
                {
                    WebDavScreen_starter()
                }
            }

            MEMO ->{
                {
                    MemoScreen_starter()
                }
            }

        }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Destination,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController,
        startDestination = startDestination.route,
        modifier = modifier
    ) {
        Destination.entries.forEach { destination ->
            composable(destination.route) {
                destination.screen()
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun main_activity(
    selectedDestination: Int,
    changeDestination: (Int) -> Unit
) {

    val navController = rememberNavController()
    val startDestination = Destination.SONGS

    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val destRoute = destination.route
            Destination.entries.forEachIndexed { index, dest ->
                if (dest.route == destRoute) {
                    changeDestination(index)
                }
            }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(240.dp),
                drawerShape = RoundedCornerShape(10)
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(Modifier.height(12.dp))
                    Text(text = "$selectedDestination")
                    HorizontalDivider()
                    Destination.entries.forEachIndexed { index, destination ->
                        NavigationDrawerItem(
                            selected = selectedDestination == index,
                            onClick = {
                                navController.navigate(route = destination.route){
                                    //这里面设置的是触发导航时导航到目标页面前的行为

                                    //使得不重复创建新页面,复用旧页面
                                    launchSingleTop = true

                                    //使得返回页面时恢复状态,必须结合popUpTo中的saveState使用,saveState确保在离开页面时保存状态
                                    //它和launchSingleTop的区别是launchSingleTop需要页面不被pop出导航栈,而restoreState和saveState可以允许页面被pop出导航栈
                                    restoreState = true
                                    //设置当用户导航前pop导航栈中页面直到startDestination,之后再导航到目标页面
                                    // 这样写会使得导航栈中页面数量小于等于2,这样当用户按下系统返回键后,只会返回到startDestination
                                    //用户按下系统返回键时,触发的是popBackStack(),它会销毁当前页面(和页面状态),返回到上一个页面中
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }

                                }
                                changeDestination(index)
                                change_navigator_state(drawerState, scope)
                            },
                            label = { Text(destination.label) },
                            shape = RoundedCornerShape(10)
                        )
                    }
                }

            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = Destination.entries[selectedDestination].label) },
                    navigationIcon = {
                        IconButton(onClick = {
                            change_navigator_state(drawerState, scope)
                        }) {
                            Icon(Icons.Filled.Menu, null)
                        }
                    }
                )
            }
        ) { contentPadding ->
            AppNavHost(navController, startDestination, modifier = Modifier.padding(contentPadding))
        }
    }

}

fun change_navigator_state(drawerState: DrawerState, scope: CoroutineScope) {
    scope.launch {
        drawerState.apply {
            if (isClosed) open() else close()
        }
    }
}