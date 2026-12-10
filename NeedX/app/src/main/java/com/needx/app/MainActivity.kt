package com.needx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.needx.app.ui.feed.FeedScreen
import com.needx.app.ui.post.PostNeedScreen
import com.needx.app.ui.theme.NeedXTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NeedXTheme {
                NeedXNavHost()
            }
        }
    }
}

object Routes {
    const val FEED = "feed"
    const val POST = "post"
}

@Composable
fun NeedXNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.FEED) {
        composable(Routes.FEED) {
            FeedScreen(onPostNeedClick = { navController.navigate(Routes.POST) })
        }
        composable(Routes.POST) {
            PostNeedScreen(onBack = { navController.popBackStack() })
        }
    }
}
