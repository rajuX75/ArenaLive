package com.example

import android.app.PictureInPictureParams
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.ImmersivePlayerScreen
import com.example.ui.MainDashboardScreen
import com.example.ui.SplashCountdownScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.SportsViewModel
import com.example.viewmodel.SportsViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: SportsViewModel by viewModels { SportsViewModelFactory(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val splashCountdown by viewModel.splashCountdown.collectAsState()
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        composable("splash") {
                            SplashCountdownScreen(
                                countdownValue = splashCountdown,
                                onCountdownFinished = {
                                    navController.navigate("dashboard") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("dashboard") {
                            MainDashboardScreen(
                                viewModel = viewModel,
                                onNavigateToPlayer = { matchId ->
                                    viewModel.selectMatch(matchId)
                                    navController.navigate("player/$matchId")
                                }
                            )
                        }

                        composable(
                            route = "player/{matchId}",
                            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val matchId = backStackEntry.arguments?.getString("matchId") ?: "w1"
                            ImmersivePlayerScreen(
                                matchId = matchId,
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Enter Picture-in-Picture when the user swipes the app away mid-stream.
     * Only triggers if the device supports PiP and a match is currently
     * selected (so the splash screen never enters PiP).
     */
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_PICTURE_IN_PICTURE) &&
            viewModel.activeMatchId.value != null
        ) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            runCatching { enterPictureInPictureMode(params) }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.setPipMode(isInPictureInPictureMode)
    }
}
