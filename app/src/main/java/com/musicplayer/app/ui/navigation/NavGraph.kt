package com.musicplayer.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.musicplayer.app.data.local.UserPreferences
import com.musicplayer.app.data.local.database.MusicPlayerDatabase
import com.musicplayer.app.data.repository.MusicRepository
import com.musicplayer.app.data.repository.UserRepository
import com.musicplayer.app.ui.auth.login.LoginScreen
import com.musicplayer.app.ui.auth.login.LoginViewModel
import com.musicplayer.app.ui.auth.register.RegisterScreen
import com.musicplayer.app.ui.auth.register.RegisterViewModel
import com.musicplayer.app.ui.auth.splash.SplashScreen
import com.musicplayer.app.ui.auth.splash.SplashViewModel
import com.musicplayer.app.ui.home.HomeScreen
import com.musicplayer.app.ui.home.HomeViewModel
import com.musicplayer.app.ui.localimport.ImportScreen
import com.musicplayer.app.ui.localimport.ImportViewModel
import com.musicplayer.app.ui.player.PlayerScreen
import com.musicplayer.app.ui.player.PlayerViewModel
import com.musicplayer.app.ui.queue.QueueScreen
import com.musicplayer.app.ui.queue.QueueViewModel

/**
 * 应用导航图
 *
 * 自动创建导航控制器和依赖项
 */
@Composable
fun AppNavGraph() {
    val context = LocalContext.current
    val navController = rememberNavController()

    // 创建依赖项（使用 remember 缓存）
    val database = remember { MusicPlayerDatabase.getInstance(context) }
    val userRepository = remember { UserRepository(database.userDao()) }
    val musicRepository = remember { MusicRepository(database.musicDao()) }
    val userPreferences = remember { UserPreferences(context) }

    NavHost(
        navController = navController,
        startDestination = NavRoutes.Splash.route
    ) {
        // 启动页
        composable(NavRoutes.Splash.route) {
            val viewModel = remember { SplashViewModel(userPreferences) }
            SplashScreen(
                viewModel = viewModel,
                onNavigateToLogin = {
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(NavRoutes.Home.route) {
                        popUpTo(NavRoutes.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 登录页
        composable(NavRoutes.Login.route) {
            val viewModel = remember { LoginViewModel(userRepository, userPreferences) }
            LoginScreen(
                viewModel = viewModel,
                onNavigateToRegister = {
                    navController.navigate(NavRoutes.Register.route)
                },
                onLoginSuccess = {
                    navController.navigate(NavRoutes.Home.route) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // 注册页
        composable(NavRoutes.Register.route) {
            val viewModel = remember { RegisterViewModel(userRepository, userPreferences) }
            RegisterScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(NavRoutes.Home.route) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // 首页
        composable(NavRoutes.Home.route) {
            val viewModel = remember { HomeViewModel(musicRepository, userPreferences) }
            HomeScreen(
                viewModel = viewModel,
                onNavigateToImport = {
                    navController.navigate(NavRoutes.Import.route)
                },
                onNavigateToPlayer = {
                    navController.navigate(NavRoutes.Player.route)
                },
                onLogout = {
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // 本地导入页
        composable(NavRoutes.Import.route) {
            val viewModel = remember { ImportViewModel(context, musicRepository) }
            ImportScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 播放主页
        composable(NavRoutes.Player.route) {
            val viewModel = remember { PlayerViewModel(context) }
            PlayerScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToQueue = {
                    navController.navigate(NavRoutes.Queue.route)
                }
            )
        }

        // 播放队列页
        composable(NavRoutes.Queue.route) {
            val viewModel = remember { QueueViewModel() }
            QueueScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToPlayer = {
                    navController.navigate(NavRoutes.Player.route) {
                        popUpTo(NavRoutes.Queue.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
