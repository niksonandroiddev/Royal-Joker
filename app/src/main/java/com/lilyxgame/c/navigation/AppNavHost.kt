package com.lilyxgame.c.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lilyxgame.c.presentation.entry.EntryScreen
import com.lilyxgame.c.presentation.game.GameScreen
import com.lilyxgame.c.presentation.web.WebScreen
import com.lilyxgame.c.presentation.screens.AchievementsScreen
import com.lilyxgame.c.presentation.screens.ChallengesScreen
import com.lilyxgame.c.presentation.screens.CollectionScreen
import com.lilyxgame.c.presentation.screens.DailyGiftScreen
import com.lilyxgame.c.presentation.screens.HowToPlayScreen
import com.lilyxgame.c.presentation.screens.MainMenuScreen
import com.lilyxgame.c.presentation.screens.MapScreen
import com.lilyxgame.c.presentation.screens.ProfileScreen
import com.lilyxgame.c.presentation.screens.RecordsScreen
import com.lilyxgame.c.presentation.screens.SettingsScreen
import com.lilyxgame.c.presentation.screens.SplashScreen

object Routes {
    const val ENTRY = "entry"
    const val WIWA = "wiwa"
    const val SPLASH = "splash"
    const val MENU = "menu"
    const val MAP = "map"
    const val GAME = "game/{levelId}"
    const val COLLECTION = "collection"
    const val ACHIEVEMENTS = "achievements"
    const val CHALLENGES = "challenges"
    const val PROFILE = "profile"
    const val RECORDS = "records"
    const val HOW_TO_PLAY = "how_to_play"
    const val SETTINGS = "settings"
    const val GIFT = "gift"

    fun game(levelId: Int) = "game/$levelId"
    fun wiwa(target: String) = "$WIWA/${Uri.encode(target)}"
}

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.ENTRY,
        enterTransition = { fadeIn(tween(300)) + scaleIn(tween(300), initialScale = 1.04f) },
        exitTransition = { fadeOut(tween(250)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { fadeOut(tween(250)) }
    ) {
        composable(Routes.ENTRY) {
            EntryScreen(
                onGame = {
                    navController.navigate(Routes.SPLASH) {
                        popUpTo(Routes.ENTRY) { inclusive = true }
                    }
                },
                onWeb = { target ->
                    navController.navigate(Routes.wiwa(target)) {
                        popUpTo(Routes.ENTRY) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "${Routes.WIWA}/{target}",
            arguments = listOf(navArgument("target") { type = NavType.StringType })
        ) { entry ->
            val target = Uri.decode(entry.arguments?.getString("target").orEmpty())
            WebScreen(
                target = target,
                onFallbackToGame = {
                    navController.navigate(Routes.SPLASH) {
                        popUpTo(Routes.WIWA + "/{target}") { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                navController.navigate(Routes.MENU) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.MENU) {
            MainMenuScreen(
                onPlay = { navController.navigateSingle(Routes.MAP) },
                onCollection = { navController.navigateSingle(Routes.COLLECTION) },
                onAchievements = { navController.navigateSingle(Routes.ACHIEVEMENTS) },
                onChallenges = { navController.navigateSingle(Routes.CHALLENGES) },
                onProfile = { navController.navigateSingle(Routes.PROFILE) },
                onRecords = { navController.navigateSingle(Routes.RECORDS) },
                onHowToPlay = { navController.navigateSingle(Routes.HOW_TO_PLAY) },
                onSettings = { navController.navigateSingle(Routes.SETTINGS) },
                onGift = { navController.navigateSingle(Routes.GIFT) }
            )
        }

        composable(Routes.MAP) {
            MapScreen(
                onBack = { navController.popBackStack() },
                onPlayLevel = { levelId -> navController.navigateSingle(Routes.game(levelId)) }
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("levelId") { type = NavType.IntType })
        ) { entry ->
            val levelId = entry.arguments?.getInt("levelId") ?: 1
            GameScreen(
                levelId = levelId,
                onExit = { navController.popBackStack() },
                onNextLevel = { next ->
                    navController.navigate(Routes.game(next)) {
                        popUpTo(Routes.MAP)
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.COLLECTION) { CollectionScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.ACHIEVEMENTS) { AchievementsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.CHALLENGES) { ChallengesScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.PROFILE) { ProfileScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.RECORDS) { RecordsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.HOW_TO_PLAY) { HowToPlayScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.SETTINGS) { SettingsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.GIFT) { DailyGiftScreen(onBack = { navController.popBackStack() }) }
    }
}

/** Navigate, ignoring duplicate rapid-fire requests to the same destination. */
private fun NavHostController.navigateSingle(route: String) {
    if (currentDestination?.route == route) return
    navigate(route) { launchSingleTop = true }
}
