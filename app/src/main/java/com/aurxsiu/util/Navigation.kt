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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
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
    SONGS("songs", "Songs", "Songs"),
    ALBUM("album", "Album", "Album"),
    PLAYLISTS("playlist", "Playlist", "Playlist");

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
        startDestination = startDestination.route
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
                                navController.navigate(route = destination.route)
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
            /*floatingActionButton = {
                ExtendedFloatingActionButton(
                    text = { Text("Show drawer") },
                    icon = { Icon(Icons.Filled.Add, contentDescription = "") },
                    onClick = {
                        scope.launch {
                            drawerState.apply {
                                if (isClosed) open() else close()
                            }
                        }
                    }
                )
            }*/
            topBar = {
                TopAppBar(
                    title = { Text(text = Destination.values()[selectedDestination].label) },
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