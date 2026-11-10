package com.jimenezgarciaca.recipes4android

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorCredentials
import com.jimenezgarciaca.recipes4android.ui.route.navigation.PrimaryNavigation
import com.jimenezgarciaca.recipes4android.ui.theme.AppTheme
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun App(
    /**
     * calls when AppViewModel was created
     */
    onVmCreated: (vm: AppViewModel) -> Unit = { },

    /**
     * calls before potential onboarding. Aborts onboarding if true is returned
     */
    onBeforeCredentialsCheck: (credentials: TandoorCredentials?) -> Boolean = { false },

    /**
     * after onboarding checks and completed onboarding
     */
    onLaunched: () -> Unit = { }
) {
    val vm: AppViewModel = koinViewModel {
        parametersOf(
            AppViewModelArgs(
                onBeforeCredentialsCheck = onBeforeCredentialsCheck,
                onLaunched = onLaunched
            )
        )
    }
    remember(vm) { vm.also { onVmCreated(it) } }

    val density = LocalDensity.current

    val alphaAnim = Animatable(1f)
    LaunchedEffect(vm.uiState.blockUI) {
        alphaAnim.animateTo(if (vm.uiState.blockUI) 0f else 1f, tween(200))
    }

    val isOnline by vm.isOnline.collectAsState()

    AppTheme {
        Surface(
            Modifier.fillMaxSize()
                .alpha(alphaAnim.value)
        ) {
            if (alphaAnim.value > 0f) PrimaryNavigation(vm = vm)

            Box {
                if (!isOnline) Box(
                    modifier = Modifier
                        .height(with(density) {
                            WindowInsets.statusBars.getTop(density).toDp()
                        })
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.errorContainer)
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        vm.init()
    }
}
