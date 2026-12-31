package com.example.mymusic

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.mymusic.ui.App
import com.example.mymusic.ui.isReduceMotionEnabled
import kotlinx.coroutines.flow.MutableStateFlow

private object ColdStartTracker {
    var introShown = false
}

class MainActivity : ComponentActivity() {
    private val vm: PlayerViewModel by viewModels()
    private val openNowPlaying = MutableStateFlow(0)
    private val splashExited = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val shouldShowIntro = savedInstanceState == null &&
            !ColdStartTracker.introShown &&
            !isReduceMotionEnabled(this)
        if (shouldShowIntro) {
            ColdStartTracker.introShown = true
        }

        if (isReduceMotionEnabled(this)) {
            splashExited.value = true
        } else {
            splashScreen.setOnExitAnimationListener { provider ->
                val root = provider.view
                val icon = runCatching { provider.iconView }.getOrNull()
                val animators = buildList<Animator> {
                    add(ObjectAnimator.ofFloat(root, View.ALPHA, 1f, 0f))
                    if (icon != null) {
                        add(ObjectAnimator.ofFloat(icon, View.SCALE_X, 1f, 1.18f))
                        add(ObjectAnimator.ofFloat(icon, View.SCALE_Y, 1f, 1.18f))
                        add(ObjectAnimator.ofFloat(icon, View.ALPHA, 1f, 0f))
                    }
                }
                AnimatorSet().apply {
                    playTogether(animators)
                    duration = 220L
                    interpolator = DecelerateInterpolator()
                    addListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            provider.remove()
                            splashExited.value = true
                        }

                        override fun onAnimationCancel(animation: Animator) {
                            provider.remove()
                            splashExited.value = true
                        }
                    })
                    start()
                }
            }
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        handleIntent(intent)
        setContent {
            App(
                vm = vm,
                openNowPlaying = openNowPlaying,
                showColdIntroInitial = shouldShowIntro,
                splashExited = splashExited,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(PlaybackService.EXTRA_OPEN_NOW_PLAYING, false) == true) {
            intent.removeExtra(PlaybackService.EXTRA_OPEN_NOW_PLAYING)
            openNowPlaying.value += 1
        }
    }
}
