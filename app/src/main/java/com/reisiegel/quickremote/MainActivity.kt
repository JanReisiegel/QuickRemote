package com.reisiegel.quickremote

import android.content.Context
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.reisiegel.quickremote.data.local.CatalogDatabase
import com.reisiegel.quickremote.data.local.UserDatabase
import com.reisiegel.quickremote.data.local.entity.CatalogRemoteEntity
import com.reisiegel.quickremote.data.repository.LocalRemoteRepository
import com.reisiegel.quickremote.data.repository.RemoteRepository
import com.reisiegel.quickremote.models.AppDestination
import com.reisiegel.quickremote.models.AppScreen
import com.reisiegel.quickremote.ui.components.AppTopBar
import com.reisiegel.quickremote.ui.screen.AddRemoteScreen
import com.reisiegel.quickremote.ui.screen.FavouritesRemotesScreen
import com.reisiegel.quickremote.ui.screen.ReadRemoteScreen
import com.reisiegel.quickremote.ui.screen.RemoteScreen
import com.reisiegel.quickremote.ui.theme.QuickRemoteTheme
import com.reisiegel.quickremote.util.IrSignalGenerator
import kotlinx.coroutines.launch

@ExperimentalMaterial3Api
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val repository = remember {
                val catalogDb = CatalogDatabase.getInstance(context)

                val userDb = UserDatabase.getInstance(context)
                RemoteRepository(
                    catalogDao = catalogDb.catalogDao(),
                    favouriteDao = userDb.favouriteDao()
                )
            }
            CompositionLocalProvider(LocalRemoteRepository provides repository) {
                QuickRemoteTheme {
                    MainApp()
                }
            }
        }
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: AppDestination,
    modifier: Modifier = Modifier,
    searchQuery: String,
    changeScreen: (brand: String, name: String) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = modifier
    ) {
        AppDestination.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    AppDestination.Favourites -> FavouritesRemotesScreen(
                        showRemote = changeScreen
                    )
                    AppDestination.SearchRemote -> AddRemoteScreen(
                        showRemote = changeScreen,
                        searchQuery = searchQuery
                    )
                    AppDestination.ReadNFC -> ReadRemoteScreen()
                }
            }
        }
    }
}

@Composable
fun MainApp(modifier: Modifier = Modifier) {
    val localContext = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val selectedDestination = AppDestination.entries.find { it.route == currentRoute } ?: AppDestination.Favourites
    var screenType by remember { mutableStateOf(AppScreen.MAIN) }
    var remote by remember {mutableStateOf<CatalogRemoteEntity?>(null)}
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val repository = LocalRemoteRepository.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedDestination) {
        if (selectedDestination != AppDestination.SearchRemote) {
            searchQuery = ""
        }
    }

    val onBackClickHandler: () -> Unit = {
        if (screenType == AppScreen.REMOTE) {
            remote = null
            screenType = AppScreen.MAIN
        }
    }

    val onAddToFavouritesHandler: () -> Unit = {
        remote?.let { currentRemote ->
            scope.launch {
                val isFav = repository.toggleFavourite(currentRemote.brand, currentRemote.name)
                val msg = if (isFav) "Přidáno do oblíbených" else "Odebráno z oblíbených"
                Toast.makeText(localContext, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val isFavourite by remember(remote) {
        if (remote != null) {
            repository.isFavourite(remote!!.brand, remote!!.name)
        } else {
            kotlinx.coroutines.flow.flowOf(false)
        }
    }.collectAsState(initial = false)


    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (screenType == AppScreen.MAIN){
            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = selectedDestination == destination,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(painterResource(id = destination.icon), contentDescription = destination.label) },
                        label = {Text(destination.label)}
                    )
                }
            }}
        },
        topBar = {
            AppTopBar(
                currentScreen = selectedDestination,
                screenType = screenType,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onBackClick = onBackClickHandler,
                isFavourite = isFavourite,
                onAddToFavourites = onAddToFavouritesHandler
            )
        }
    ) { contentPadding ->
        when (screenType){
            AppScreen.MAIN -> AppNavHost(
                navController = navController,
                startDestination = AppDestination.Favourites,
                modifier = Modifier.padding(contentPadding),
                searchQuery = searchQuery,
                changeScreen = { brand, name ->
                    scope.launch {
                        val fetchedRemote = repository.getRemote(brand, name)
                        if (fetchedRemote != null) {
                            remote = fetchedRemote
                            screenType = AppScreen.REMOTE
                        }
                    }
                }
            )

            AppScreen.REMOTE -> {
                remote?.let { currentRemote ->
                    RemoteScreen(
                        modifier = Modifier,
                        remote = currentRemote,
                        onButtonClick = { button ->
                            val irManager = localContext.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
                            if (irManager != null && irManager.hasIrEmitter()) {
                                try {
                                    val irData = IrSignalGenerator.generateIrSignal(currentRemote, button)
                                    irManager.transmit(irData.first, irData.second)
                                    Toast.makeText(localContext, "Odesláno: ${button.name}", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(localContext, "Chyba při odesílání IR: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(localContext, "IR vysílač není na tomto zařízení k dispozici", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }

    }
}