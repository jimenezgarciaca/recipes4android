@file:OptIn(ExperimentalTime::class)

package com.jimenezgarciaca.recipes4android.ui.view.recipe.details

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarDefaults.floatingToolbarVerticalNestedScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.APP_KEYWORD_FLAG_PREFIX
import com.jimenezgarciaca.recipes4android.KeepScreenOn
import com.jimenezgarciaca.recipes4android.TestTagRepository
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorIngredient
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeywordOverview
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorStep
import com.jimenezgarciaca.recipes4android.api.tandoor.rememberTandoorRequestState
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorUser
import com.jimenezgarciaca.recipes4android.formatDuration
import com.jimenezgarciaca.recipes4android.launchTimerHandler
import com.jimenezgarciaca.recipes4android.launchWebsiteHandler
import com.jimenezgarciaca.recipes4android.parseTandoorDate
import com.jimenezgarciaca.recipes4android.toHumanReadableDateLabel
import com.jimenezgarciaca.recipes4android.ui.TandoorRequestErrorHandler
import com.jimenezgarciaca.recipes4android.ui.component.alert.FullSizeAlertPane
import com.jimenezgarciaca.recipes4android.ui.component.buttons.BackButton
import com.jimenezgarciaca.recipes4android.ui.component.icons.FiveStarIconRow
import com.jimenezgarciaca.recipes4android.ui.component.model.ingredient.IngredientsList
import com.jimenezgarciaca.recipes4android.ui.component.model.ingredient.SendToShoppingButton
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.RecipeInfoBlob
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.RecipePropertiesCard
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.button.RecipeFavoriteButton
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.step.RecipeStepCard
import com.jimenezgarciaca.recipes4android.ui.component.model.servings.ServingsSelector
import com.jimenezgarciaca.recipes4android.ui.dialog.LaunchTimerInfoBottomSheet
import com.jimenezgarciaca.recipes4android.ui.dialog.LaunchTimerRangeBottomSheet
import com.jimenezgarciaca.recipes4android.ui.dialog.recipe.RecipeLinkDialog
import com.jimenezgarciaca.recipes4android.ui.dialog.recipe.rememberRecipeLinkDialogState
import com.jimenezgarciaca.recipes4android.ui.dialog.rememberLaunchTimerInfoBottomSheetState
import com.jimenezgarciaca.recipes4android.ui.dialog.rememberLaunchTimerRangeBottomSheetState
import com.jimenezgarciaca.recipes4android.ui.layout.ResponsiveSideBySideLayout
import com.jimenezgarciaca.recipes4android.ui.state.ErrorLoadingSuccessState
import com.jimenezgarciaca.recipes4android.ui.state.rememberErrorLoadingSuccessState
import com.jimenezgarciaca.recipes4android.ui.theme.Typography
import com.jimenezgarciaca.recipes4android.ui.view.ViewParameters
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.action_open_original
import com.jimenezgarciaca.recipes4android.resources.action_open_source
import com.jimenezgarciaca.recipes4android.resources.action_start_cooking
import com.jimenezgarciaca.recipes4android.resources.common_by
import com.jimenezgarciaca.recipes4android.resources.common_okay
import com.jimenezgarciaca.recipes4android.resources.common_review
import com.jimenezgarciaca.recipes4android.resources.common_source
import com.jimenezgarciaca.recipes4android.resources.common_time_wait
import com.jimenezgarciaca.recipes4android.resources.common_time_work
import com.jimenezgarciaca.recipes4android.resources.common_unknown
import com.jimenezgarciaca.recipes4android.resources.recipe_not_found
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

val RecipeServingsAmountSaveMap = mutableMapOf<Int, Double>()

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun ViewRecipeDetails(
    p: ViewParameters,

    client: TandoorClient?,
    recipeId: Int,

    navigationIcon: @Composable (() -> Unit)? = null,
    prependContent: @Composable () -> Unit = { },

    isDialog: Boolean = false,
    overridePaddingValues: PaddingValues? = null,
    offsetFab: Boolean = false,

    onClickKeyword: (keyword: TandoorKeywordOverview) -> Unit = {},
    onClickUser: (user: TandoorUser) -> Unit = {},
    onServingsChange: (servings: Double) -> Unit = {},

    overrideServings: Double? = null
) {
    val websiteHandler = launchWebsiteHandler()

    val coroutineScope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current

    // settings
    val ingredientsShowFractionalValues =
        p.vm.settings.getIngredientsShowFractionalValues.collectAsState(initial = true)
    val propertiesShowFractionalValues =
        p.vm.settings.getPropertiesShowFractionalValues.collectAsState(initial = true)

    var pageLoadingState by rememberErrorLoadingSuccessState()

    val launchTimerInfoBottomSheetState = rememberLaunchTimerInfoBottomSheetState()
    val launchTimerRangeBottomSheetState = rememberLaunchTimerRangeBottomSheetState()
    val launchTimerHandler = launchTimerHandler(
        vm = p.vm,
        infoBottomSheetState = launchTimerInfoBottomSheetState,
        rangeBottomSheetState = launchTimerRangeBottomSheetState
    )

    val recipeOverview = client?.container?.recipeOverview?.get(recipeId)
    if(recipeOverview == null) {
        FullSizeAlertPane(
            imageVector = Icons.Rounded.SearchOff,
            contentDescription = stringResource(Res.string.recipe_not_found),
            text = stringResource(Res.string.recipe_not_found)
        )

        return
    }

    LaunchedEffect(overrideServings) {
        if(overrideServings == null) return@LaunchedEffect
        RecipeServingsAmountSaveMap[recipeOverview.id] = overrideServings
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(state = rememberTopAppBarState())
    val appBarTitleAlphaAnim = remember { Animatable(0f) }
    var titleCheckpointX by remember { mutableFloatStateOf(0f) }

    // calculate top bar title visibility
    LaunchedEffect(recipeId) {
        while(true) {
            delay(50)

            val offset = (-scrollBehavior.state.contentOffset) - 200f
            if(offset > titleCheckpointX) {
                if(appBarTitleAlphaAnim.value == 0f) appBarTitleAlphaAnim.animateTo(1f, tween(500))
            } else {
                if(appBarTitleAlphaAnim.value == 1f) appBarTitleAlphaAnim.animateTo(0f, tween(500))
            }
        }
    }

    val recipe = p.vm.tandoorClient!!.container.recipe.getOrElse(recipeOverview.id) { null }

    val fetchRequestState = rememberTandoorRequestState()
    LaunchedEffect(recipeId) {
        pageLoadingState = ErrorLoadingSuccessState.LOADING

        fetchRequestState.wrapRequest {
            p.vm.tandoorClient?.recipe?.retrieve(
                id = recipeOverview.id
            )
        }
    }

    val recipeLinkDialogState = rememberRecipeLinkDialogState()

    // calculate ingredients list
    val sortedStepsList = remember { mutableStateListOf<TandoorStep>() }
    val sortedIngredientsList = remember { mutableStateListOf<TandoorIngredient>() }
    val sortedAndMergedIngredientsList = remember { mutableStateListOf<TandoorIngredient>() }

    // sort steps and ingredients
    LaunchedEffect(recipe) {
        val beginLoading = Clock.System.now().toEpochMilliseconds()

        sortedIngredientsList.clear()
        sortedAndMergedIngredientsList.clear()
        if(recipe == null) return@LaunchedEffect

        sortedStepsList.clear()

        // adding delay to fix issue where markdown content wasn't updated accordingly when deleting steps
        delay(50)

        sortedStepsList.addAll(recipe.sortSteps())

        sortedStepsList.forEach {
            sortedIngredientsList.addAll(it.ingredients)

            // merge ingredients if they have equal food, unit and note
            it.ingredients.forEachIndexed { index, ingredient ->
                val duplicateIngredientIndex =
                    sortedAndMergedIngredientsList.indexOfFirst { duplIngredient ->
                        if(duplIngredient.is_header) return@indexOfFirst false
                        if(duplIngredient.no_amount) return@indexOfFirst false
                        if(ingredient.food?.id != duplIngredient.food?.id) return@indexOfFirst false
                        if(ingredient.unit?.id != duplIngredient.unit?.id) return@indexOfFirst false
                        if(ingredient.note != duplIngredient.note) return@indexOfFirst false
                        return@indexOfFirst true
                    }

                if(duplicateIngredientIndex != -1) {
                    val shouldMerge = (index..duplicateIngredientIndex).none { index ->
                        sortedIngredientsList[index].is_header
                    }

                    if(shouldMerge) {
                        val duplicateIngredient =
                            sortedAndMergedIngredientsList[duplicateIngredientIndex]

                        sortedAndMergedIngredientsList.removeAt(duplicateIngredientIndex)
                        sortedAndMergedIngredientsList.add(
                            duplicateIngredientIndex,
                            TandoorIngredient(
                                id = -1,
                                food = ingredient.food,
                                unit = ingredient.unit,
                                amount = ingredient.amount + duplicateIngredient.amount,
                                note = ingredient.note,
                                order = -1,
                                is_header = ingredient.is_header,
                                no_amount = ingredient.no_amount,
                                original_text = "-1"
                            )
                        )

                        return@forEachIndexed
                    }
                }

                sortedAndMergedIngredientsList.add(ingredient)
            }
        }

        val delay = 400 - (Clock.System.now().toEpochMilliseconds() - beginLoading)
        if(delay > 0L) delay(delay)

        pageLoadingState = ErrorLoadingSuccessState.SUCCESS
    }

    var servingsValue by remember { mutableDoubleStateOf(1.0) }
    var servingsFactor by remember { mutableDoubleStateOf(0.0) }

    LaunchedEffect(recipe) {
        if(recipe == null) return@LaunchedEffect
        servingsValue = RecipeServingsAmountSaveMap[recipe.id] ?: recipe.servings.toDouble()
    }

    LaunchedEffect(servingsValue) {
        servingsFactor = servingsValue / (recipe?.servings ?: 1).toDouble()
        onServingsChange(servingsValue)

        if(recipe == null) return@LaunchedEffect
        RecipeServingsAmountSaveMap[recipe.id] = servingsValue
    }

    @Composable
    fun SourceButton() {
        var showSourceDialog by remember { mutableStateOf(false) }
        if(showSourceDialog) AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            icon = { Icon(Icons.Rounded.Link, stringResource(Res.string.common_source)) },
            title = { Text(text = stringResource(Res.string.common_source)) },
            text = { Text(text = recipe?.source_url ?: stringResource(Res.string.common_unknown)) },
            confirmButton = {
                Button(
                    onClick = { showSourceDialog = false }
                ) {
                    Text(text = stringResource(Res.string.common_okay))
                }
            }
        )

        Box(
            Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            OutlinedButton(
                onClick = {
                    try {
                        websiteHandler(recipe?.source_url!!)
                    } catch(e: Exception) {
                        showSourceDialog = true
                    }
                }
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.OpenInNew,
                    stringResource(Res.string.action_open_source)
                )

                Spacer(Modifier.width(8.dp))

                Text(stringResource(Res.string.action_open_original))
            }
        }
    }

    val scrollState = rememberScrollState()
    var expandedToolbar by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    if(navigationIcon != null) {
                        navigationIcon()
                    } else {
                        BackButton(
                            modifier = Modifier.testTag(TestTagRepository.ACTION_CLOSE_RECIPE.name),
                            onBack = p.back,
                            overlay = true
                        )
                    }
                },
                title = {
                    Text(
                        text = recipeOverview.name,
                        Modifier.alpha(appBarTitleAlphaAnim.value),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                },
                scrollBehavior = scrollBehavior,
                windowInsets = when(isDialog) {
                    true -> WindowInsets()
                    else -> TopAppBarDefaults.windowInsets
                }
            )
        },
        floatingActionButton = {
            HorizontalFloatingToolbar(
                modifier = if(offsetFab) {
                    Modifier.offset(y = -(80.dp))
                } else {
                    Modifier
                },
                expanded = expandedToolbar,
                content = {
                    RecipeFavoriteButton(
                        recipeOverview = recipeOverview,
                        favoritesViewModel = p.vm.favorites
                    )
                },
                floatingActionButton = {
                    FloatingToolbarDefaults.StandardFloatingActionButton(
                        onClick = {
                            p.vm.navHostController?.navigate("recipe/${recipeOverview.id}/cook/${servingsValue}")
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                        }
                    ) {
                        Icon(
                            Icons.Rounded.LocalDining,
                            stringResource(Res.string.action_start_cooking)
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = when(isDialog) {
            true -> WindowInsets()
            else -> ScaffoldDefaults.contentWindowInsets
        }
    ) { pvOg ->
        val pv = overridePaddingValues ?: pvOg

        Column(
            Modifier
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .floatingToolbarVerticalNestedScroll(
                    expanded = expandedToolbar,
                    onExpand = { expandedToolbar = true },
                    onCollapse = { expandedToolbar = false }
                )
                .padding(
                    bottom = pv.calculateBottomPadding()
                )
                .verticalScroll(scrollState)
        ) {
            var notEnoughSpace by remember { mutableStateOf(false) }

            // sin imagen de cabecera: solo el hueco de la barra superior
            Spacer(Modifier.height(pv.calculateTopPadding()))

            var disableSideBySideLayout by remember { mutableStateOf(false) }

            ResponsiveSideBySideLayout(
                rightMinWidth = 300.dp,
                rightMaxWidth = 500.dp,
                leftMinWidth = 300.dp,
                disable = disableSideBySideLayout,
                leftLayout = { enoughSpace ->
                    notEnoughSpace = !enoughSpace

                    Column(
                        Modifier
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 16.dp,
                                bottom = 8.dp
                            )
                    ) {
                        Text(
                            modifier = Modifier
                                .onGloballyPositioned { lc ->
                                    titleCheckpointX = lc.boundsInRoot().bottom
                                }
                                .fillMaxWidth(),
                            text = recipeOverview.name,
                            style = Typography().titleLarge,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(8.dp))

                        Box(
                            Modifier
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                modifier = Modifier.run {
                                    when(recipeOverview.created_by) {
                                        null -> this
                                        else -> clip(RoundedCornerShape(4.dp)).clickable {
                                            onClickUser(recipeOverview.created_by)
                                        }
                                    }
                                },
                                text = buildAnnotatedString {
                                    if(recipeOverview.created_by != null) {
                                        append(stringResource(Res.string.common_by))
                                        append(" ")

                                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                            append(recipeOverview.created_by.display_name)
                                        }

                                        append(" — ")
                                    }

                                    append(
                                        recipeOverview.created_at.parseTandoorDate()
                                            .toHumanReadableDateLabel()
                                    )
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }

                        recipeOverview.created_by?.let {

                        }
                    }

                    prependContent()

                    FlowRow(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        val workingTime = recipe?.working_time ?: 1
                        if(workingTime > 0) RecipeInfoBlob(
                            icon = Icons.Rounded.Person,
                            label = stringResource(Res.string.common_time_work),
                            loadingState = pageLoadingState
                        ) {
                            Text(
                                text = workingTime.formatDuration()
                            )
                        }

                        val waitingTime = recipe?.waiting_time ?: 1
                        if(waitingTime > 0) RecipeInfoBlob(
                            icon = Icons.Rounded.Pause,
                            label = stringResource(Res.string.common_time_wait),
                            loadingState = pageLoadingState
                        ) {
                            Text(
                                text = waitingTime.formatDuration()
                            )
                        }

                        if(recipe == null || recipe.rating != null) RecipeInfoBlob(
                            icon = Icons.Rounded.Stars,
                            label = stringResource(Res.string.common_review),
                            loadingState = pageLoadingState
                        ) {
                            FiveStarIconRow(
                                rating = recipe?.rating ?: 5.0
                            )
                        }
                    }

                    LazyRow(
                        Modifier.padding(bottom = 8.dp)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(
                            8.dp,
                            Alignment.CenterHorizontally
                        )
                    ) {
                        items(
                            recipeOverview.keywords.size,
                            key = { recipeOverview.keywords[it].id })
                        { index ->
                            val keywordOverview = recipeOverview.keywords[index]
                            if(keywordOverview.label.startsWith(APP_KEYWORD_FLAG_PREFIX)) return@items

                            FilterChip(onClick = {
                                onClickKeyword(keywordOverview)
                            }, label = {
                                Text(keywordOverview.label)
                            }, selected = true)
                        }
                    }

                    SelectionContainer {
                        Text(
                            text = recipeOverview.description ?: "",
                            Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 16.dp
                            )
                        )
                    }

                    if(enoughSpace) SourceButton()
                }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ServingsSelector(
                        value = servingsValue,
                        label = recipe?.servings_text ?: "",
                        loadingState = pageLoadingState
                    ) { value ->
                        servingsValue = value
                    }

                    // lista completa siempre, también con un solo paso: los ingredientes
                    // van antes que las instrucciones
                    Box(
                        Modifier.padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        )
                    ) {
                        IngredientsList(
                            list = sortedAndMergedIngredientsList,
                            factor = servingsFactor,
                            loadingState = pageLoadingState,
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            enableTickingOff = true,
                            showFractionalValues = ingredientsShowFractionalValues.value,
                            onOpenRecipe = { recipe ->
                                coroutineScope.launch {
                                    fetchRequestState.wrapRequest {
                                        // fetch full recipe using id and show recipe link dialog

                                        val recipe = client.recipe.retrieve(recipe.id)
                                        recipeLinkDialogState.open(recipe.toOverview())
                                    }
                                }
                            },
                            onNotEnoughSpace = {
                                disableSideBySideLayout = true
                            }
                        )
                    }

                    if(pageLoadingState == ErrorLoadingSuccessState.SUCCESS && sortedAndMergedIngredientsList.isNotEmpty()) SendToShoppingButton(
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        ingredients = sortedAndMergedIngredientsList,
                        scale = servingsFactor
                    )
                }
            }

            if (pageLoadingState == ErrorLoadingSuccessState.LOADING) {
                repeat(3) {
                    RecipeStepCard(
                        Modifier
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 16.dp
                            )
                            .fillMaxWidth(),
                        loadingState = pageLoadingState,
                        servingsFactor = servingsFactor,
                        showFractionalValues = ingredientsShowFractionalValues.value,
                        onClickRecipeLink = { },
                        onOpenRecipeId = { },
                        onStartTimer = { fromSeconds, toSeconds, timerName ->
                            launchTimerHandler(fromSeconds, toSeconds, timerName)
                        }
                    )
                }
            } else {
                var index = 0
                sortedStepsList.forEach { step ->
                    RecipeStepCard(
                        Modifier
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 16.dp
                            )
                            .fillMaxWidth(),
                        recipe = recipe,
                        step = step,
                        stepIndex = index,
                        hideIngredients = step.ingredients.size == sortedIngredientsList.size,
                        servingsFactor = servingsFactor,
                        enableTickingOff = true,
                        showFractionalValues = ingredientsShowFractionalValues.value,
                        onClickRecipeLink = { recipe ->
                            // show recipe link dialog
                            recipeLinkDialogState.open(recipe.toOverview())
                        },
                        onOpenRecipeId = { recipeId ->
                            coroutineScope.launch {
                                fetchRequestState.wrapRequest {
                                    // fetch recipe using id and show recipe link dialog

                                    val recipe = client.recipe.retrieve(recipeId)
                                    recipeLinkDialogState.open(recipe.toOverview())
                                }
                            }
                        },
                        onStartTimer = { fromSeconds, toSeconds, timerName ->
                            launchTimerHandler(fromSeconds, toSeconds, timerName)
                        }
                    )

                    index++
                }
            }

            RecipePropertiesCard(
                Modifier
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 16.dp
                    )
                    .fillMaxWidth(),
                recipe = recipe,
                servingsFactor = servingsFactor,
                prependContent = {
                    HorizontalDivider(
                        Modifier.padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        )
                    )
                },
                showFractionalValues = propertiesShowFractionalValues.value
            )

            if(notEnoughSpace){
                Box(modifier = Modifier.height(48.dp)){
                    if((recipe?.source_url ?: "").isNotBlank()){
                        SourceButton()
                    }
                }
                // add spacer against for FAP overlay
                Spacer(Modifier.height(48.dp))
            }
        }
    }

    RecipeLinkDialog(
        p = p,
        state = recipeLinkDialogState
    )

    LaunchTimerInfoBottomSheet(
        vm = p.vm,
        state = launchTimerInfoBottomSheetState
    )

    LaunchTimerRangeBottomSheet(
        state = launchTimerRangeBottomSheetState
    )

    TandoorRequestErrorHandler(fetchRequestState)

    // La pantalla no se bloquea mientras se muestra una receta.
    KeepScreenOn()
}