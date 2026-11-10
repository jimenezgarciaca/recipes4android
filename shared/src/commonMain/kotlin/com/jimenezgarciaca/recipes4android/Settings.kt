@file:OptIn(ExperimentalTime::class)

package com.jimenezgarciaca.recipes4android

import androidx.lifecycle.ViewModel
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.Settings
import com.russhwolf.settings.coroutines.getBooleanFlow
import com.russhwolf.settings.coroutines.getLongFlow
import com.russhwolf.settings.coroutines.getStringFlow
import com.russhwolf.settings.observable.makeObservable
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorCredentials
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorTimeoutSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

const val KEY_SETTINGS_BEHAVIOR_HOME_SCREEN_SORTING =
    "behavior_home_screen_sorting"
const val KEY_SETTINGS_BEHAVIOR_INGREDIENTS_SHOW_FRACTIONAL_VALUES =
    "behavior_ingredients_show_fractional_values"
const val KEY_SETTINGS_BEHAVIOR_PROPERTIES_SHOW_FRACTIONAL_VALUES =
    "behavior_properties_show_fractional_values"

const val KEY_SETTINGS_ONBOARDING_COMPLETED = "onboarding_completed"
const val KEY_SETTINGS_TANDOOR_TIMEOUT_SETTINGS = "tandoor_timeout_settings"

const val KEY_SETTINGS_LATEST_VERSION_CHECK = "latest_version_check"

const val KEY_SETTINGS_FIRST_RUN_TIME = "first_run_time"

@OptIn(ExperimentalSettingsApi::class)
class SettingsViewModel : ViewModel() {

    val settings: Settings = Settings()
    private val obs: ObservableSettings = settings.makeObservable()
    private val secureStore = SecureCredentialStore()

    // first run time (since unix epoch in seconds)
    val getFirstRunTime: Flow<Long> =
        obs.getLongFlow(KEY_SETTINGS_FIRST_RUN_TIME, -1L)

    fun setFirstRunTime() =
        obs.putLong(KEY_SETTINGS_FIRST_RUN_TIME, Clock.System.now().epochSeconds)

    // latest version check
    val getLatestVersionCheck: Flow<String> =
        obs.getStringFlow(KEY_SETTINGS_LATEST_VERSION_CHECK, "")

    fun setLatestVersionCheck(version: String) =
        obs.putString(KEY_SETTINGS_LATEST_VERSION_CHECK, version)

    fun setOnboardingCompleted(done: Boolean) =
        obs.putBoolean(KEY_SETTINGS_ONBOARDING_COMPLETED, done)

    // credenciales: almacén cifrado con el Android Keystore
    val getTandoorCredentials: Flow<TandoorCredentials?> = secureStore.getCredentials()

    fun saveTandoorCredentials(credentials: TandoorCredentials?) =
        secureStore.saveCredentials(credentials?.copy(password = ""))

    // timeouts
    val getTandoorTimeoutSettings: Flow<TandoorTimeoutSettings> = obs.getStringFlow(
        KEY_SETTINGS_TANDOOR_TIMEOUT_SETTINGS, "{}"
    ).map { json.maybeDecodeFromString<TandoorTimeoutSettings>(it) ?: TandoorTimeoutSettings() }

    fun setTandoorTimeoutSettings(settings: TandoorTimeoutSettings) =
        obs.putString(KEY_SETTINGS_TANDOOR_TIMEOUT_SETTINGS, json.encodeToString(settings))

    val getHomeScreenSorting: Flow<String> =
        obs.getStringFlow(KEY_SETTINGS_BEHAVIOR_HOME_SCREEN_SORTING, "")

    fun setHomeScreenSorting(sorting: String) =
        obs.putString(KEY_SETTINGS_BEHAVIOR_HOME_SCREEN_SORTING, sorting)

    val getIngredientsShowFractionalValues: Flow<Boolean> =
        obs.getBooleanFlow(KEY_SETTINGS_BEHAVIOR_INGREDIENTS_SHOW_FRACTIONAL_VALUES, true)

    fun setIngredientsShowFractionalValues(show: Boolean) =
        obs.putBoolean(KEY_SETTINGS_BEHAVIOR_INGREDIENTS_SHOW_FRACTIONAL_VALUES, show)

    val getPropertiesShowFractionalValues: Flow<Boolean> =
        obs.getBooleanFlow(KEY_SETTINGS_BEHAVIOR_PROPERTIES_SHOW_FRACTIONAL_VALUES, true)

    fun setPropertiesShowFractionalValues(show: Boolean) =
        obs.putBoolean(KEY_SETTINGS_BEHAVIOR_PROPERTIES_SHOW_FRACTIONAL_VALUES, show)
}
