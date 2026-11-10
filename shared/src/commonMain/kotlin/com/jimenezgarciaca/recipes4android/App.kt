package com.jimenezgarciaca.recipes4android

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.jimenezgarciaca.recipes4android.ui.route.navigation.PrimaryNavigation
import com.jimenezgarciaca.recipes4android.ui.theme.AppTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    val vm: AppViewModel = koinViewModel()

    val density = LocalDensity.current

    val isOnline by vm.isOnline.collectAsState()

    AppTheme {
        Surface(Modifier.fillMaxSize()) {
            PrimaryNavigation(vm = vm)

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
