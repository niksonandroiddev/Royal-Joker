package com.Knight.Gran.ui.nav

import android.content.pm.ActivityInfo
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.Knight.Gran.data.repo.datastore.DataStoreRepo
import com.Knight.Gran.data.repo.wi.WiRepo
import com.Knight.Gran.ui.components.OrientationScreen
import com.Knight.Gran.ui.views.screens.game.GameScreen
import com.Knight.Gran.ui.views.screens.about.AboutScreen
import com.Knight.Gran.ui.views.screens.pokie.PokieScreen
import com.Knight.Gran.ui.views.screens.menu.MenuScreen
import com.Knight.Gran.ui.views.screens.launch.LaunchScreen
import com.Knight.Gran.ui.views.screens.records.RecordsScreen
import org.koin.compose.koinInject

@Composable
fun Nav(
    navController: NavHostController = rememberNavController(),
    wiRepo: WiRepo = koinInject(),
    dataStoreRepo: DataStoreRepo = koinInject()
) {

    NavHost(navController, startDestination = NavRoutes.Launch) {

        composable<NavRoutes.Launch> {
            LaunchScreen(
                start = {
                    safeNavigate(navController, NavRoutes.Menu)
                },
                end = {
                    safeNavigate(navController, NavRoutes.Pokie(it))
                }
            )
        }

        composable<NavRoutes.Menu> {
            OrientationScreen(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
            MenuScreen(
                onPlayBtn = {
                    safeNavigate(navController, NavRoutes.Game)
                },
                onInfoBtn = {
                    safeNavigate(navController, NavRoutes.Info)
                },
                onStatsBtn = {
                    safeNavigate(navController, NavRoutes.Stats)
                }
            )
        }

        composable<NavRoutes.Info> {
            AboutScreen(
                onBackBtn = { safePopBack(navController) }
            )
        }

        composable<NavRoutes.Game> {
            GameScreen(
                onBackBtn = { safePopBack(navController) }
            )
        }

        composable<NavRoutes.Stats> {
            RecordsScreen(
                onBackBtn = { safePopBack(navController) }
            )
        }

        composable<NavRoutes.Pokie> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoutes.Pokie>()
            OrientationScreen(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)

            PokieScreen(
                param = route.po,
                onClose = {
                    safeNavigate(
                        navController,
                        NavRoutes.Menu
                    )
                },
                wi = {
                    wiRepo.wi()
                },
                save = {
                    if (dataStoreRepo.getPokie().isBlank()) dataStoreRepo.savePokie(it)
                },
                isIt = {
                    dataStoreRepo.saveSeven()
                }
            )
        }
    }
}

fun <T : Any> safeNavigate(navController: NavController, route: T): Boolean {
    try {
        navController.navigate(route) {
            launchSingleTop = true
        }
        return true
    } catch (_: Exception) {
        return false
    }
}

fun safePopBack(navController: NavController) {
    if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        navController.popBackStack()
    }
}