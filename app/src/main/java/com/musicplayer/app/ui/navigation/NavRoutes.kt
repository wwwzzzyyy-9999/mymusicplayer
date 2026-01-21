package com.musicplayer.app.ui.navigation

/**
 * 导航路由定义
 */
sealed class NavRoutes(val route: String) {

    /** 启动页 */
    data object Splash : NavRoutes("splash")

    /** 登录页 */
    data object Login : NavRoutes("login")

    /** 注册页 */
    data object Register : NavRoutes("register")

    /** 首页 */
    data object Home : NavRoutes("home")

    /** 播放主页 */
    data object Player : NavRoutes("player")

    /** 播放队列 */
    data object Queue : NavRoutes("queue")

    /** 本地导入 */
    data object Import : NavRoutes("import")
}
