package com.otimizadordroid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.otimizadordroid.data.db.AppEntity
import com.otimizadordroid.data.db.OptimizationStatus
import com.otimizadordroid.data.repository.CompileMode
import com.otimizadordroid.ui.components.GlassButton
import com.otimizadordroid.ui.components.GlassCard
import com.otimizadordroid.ui.components.GlowButton
import com.otimizadordroid.ui.components.LiquidProgressBar
import com.otimizadordroid.ui.i18n.LocalStrings
import com.otimizadordroid.ui.i18n.Strings
import com.otimizadordroid.viewmodel.OptimizeUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ProgressSection { MAIN, EXCEPTIONS }

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ProgressScreen(
    state: OptimizeUiState,
    allApps: List<AppEntity>,
    excludedApps: List<AppEntity>,
    isRefreshingApps: Boolean,
    includeSystemApps: Boolean,
    lastAddedPackages: Set<String>,
    isActive: Boolean,
    animationsEnabled: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onNewOptimization: () -> Unit,
    onToggleSelect: (String) -> Unit,
    onClearSelection: () -> Unit,
    onToggleExcluded: (String) -> Unit,
    onAddSelectionToExceptions: () -> Unit,
    onRemoveSelectionFromList: () -> Unit,
    onHideFromList: (String) -> Unit,
    onToggleExceptionSelection: (String) -> Unit,
    onClearExceptionSelection: () -> Unit,
    onSelectAllExceptions: (List<String>) -> Unit,
    onRemoveExceptionSelection: () -> Unit,
    onAddAppsToList: (Set<String>) -> Unit,
    onRefreshApps: () -> Unit,
    onToggleSystemApps: () -> Unit,
    onDismissNeedsOptimization: (String) -> Unit
) {
    val strings = LocalStrings.current
    var section by remember { mutableStateOf(ProgressSection.MAIN) }

    // Same fix as SettingsScreen: reset to MAIN as soon as this tab isn't the visible
    // one, so leftover sub-navigation state here can't confuse the system back
    // button/gesture on another tab.
    androidx.compose.runtime.LaunchedEffect(isActive) {
        if (!isActive) section = ProgressSection.MAIN
    }

    BackHandler(enabled = section != ProgressSection.MAIN) { section = ProgressSection.MAIN }

    AnimatedContent(
        targetState = section,
        transitionSpec = {
            val goingIn = targetState != ProgressSection.MAIN
            if (goingIn) {
                (slideInHorizontally(initialOffsetX = { it }) + fadeIn())
                    .togetherWith(slideOutHorizontally(targetOffsetX = { -it }) + fadeOut())
            } else {
                (slideInHorizontally(initialOffsetX = { -it }) + fadeIn())
                    .togetherWith(slideOutHorizontally(targetOffsetX = { it }) + fadeOut())
            }
        },
        label = "optimize-nav"
    ) { targetSection ->
        when (targetSection) {
            ProgressSection.MAIN -> MainOptimizeScreen(
                state = state,
                allApps = allApps,
                excludedCount = excludedApps.size,
                isRefreshingApps = isRefreshingApps,
                includeSystemApps = includeSystemApps,
                lastAddedPackages = lastAddedPackages,
                animationsEnabled = animationsEnabled,
                strings = strings,
                onStart = onStart,
                onPause = onPause,
                onNewOptimization = onNewOptimization,
                onToggleSelect = onToggleSelect,
                onClearSelection = onClearSelection,
                onToggleExcluded = onToggleExcluded,
                onAddSelectionToExceptions = onAddSelectionToExceptions,
                onRemoveSelectionFromList = onRemoveSelectionFromList,
                onHideFromList = onHideFromList,
                onOpenExceptions = { section = ProgressSection.EXCEPTIONS },
                onAddAppsToList = onAddAppsToList,
                onRefreshApps = onRefreshApps,
                onToggleSystemApps = onToggleSystemApps,
                onDismissNeedsOptimization = onDismissNeedsOptimization
            )

            ProgressSection.EXCEPTIONS -> ExceptionListScreen(
                apps = excludedApps,
                selection = state.exceptionSelection,
                strings = strings,
                onBack = { section = ProgressSection.MAIN },
                onToggleSelect = onToggleExceptionSelection,
                onClearSelection = onClearExceptionSelection,
                onSelectAll = { onSelectAllExceptions(excludedApps.map { it.packageName }) },
                onRemoveOne = onToggleExcluded,
                onRemoveSelected = onRemoveExceptionSelection
            )
        }
    }
}

@Composable
private fun MainOptimizeScreen(
    state: OptimizeUiState,
    allApps: List<AppEntity>,
    excludedCount: Int,
    isRefreshingApps: Boolean,
    includeSystemApps: Boolean,
    lastAddedPackages: Set<String>,
    animationsEnabled: Boolean,
    strings: Strings,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onNewOptimization: () -> Unit,
    onToggleSelect: (String) -> Unit,
    onClearSelection: () -> Unit,
    onToggleExcluded: (String) -> Unit,
    onAddSelectionToExceptions: () -> Unit,
    onRemoveSelectionFromList: () -> Unit,
    onHideFromList: (String) -> Unit,
    onOpenExceptions: () -> Unit,
    onAddAppsToList: (Set<String>) -> Unit,
    onRefreshApps: () -> Unit,
    onToggleSystemApps: () -> Unit,
    onDismissNeedsOptimization: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var selectedApp by remember { mutableStateOf<AppEntity?>(null) }
    var flashPackage by remember { mutableStateOf<String?>(null) }
    var showAddAppDialog by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val selectionActive = state.selectedPackages.isNotEmpty()

    // Excluded apps no longer live inside state.apps at all (see AppDao's queries -
    // they're filtered out of the main list entirely, only visible in Apps Restritos),
    // so their count has to come in from outside rather than being counted here.
    val relevantApps = state.apps
    val doneCount = relevantApps.count {
        it.status == OptimizationStatus.OPTIMIZED || it.status == OptimizationStatus.SKIPPED
    }

    LaunchedEffect(flashPackage) {
        if (flashPackage != null) {
            delay(700)
            flashPackage = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (selectionActive) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.selectedCount(state.selectedPackages.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onRemoveSelectionFromList) {
                        Icon(Icons.Filled.RemoveCircleOutline, contentDescription = strings.removeSelectionFromList, tint = scheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onAddSelectionToExceptions) {
                        Icon(Icons.Filled.Block, contentDescription = strings.addSelectionToExceptions, tint = scheme.error)
                    }
                    IconButton(onClick = onClearSelection) {
                        Icon(Icons.Filled.Close, contentDescription = strings.cancelSelection, tint = scheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.globalStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                        RefreshButton(isRefreshing = isRefreshingApps, text = strings.refreshAppsButton, onClick = onRefreshApps)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.percentCompleted((state.globalProgress * 100).toInt()),
                            style = MaterialTheme.typography.headlineLarge,
                            color = scheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Visible,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        OptimizationStatusIndicator(state = state, strings = strings)
                    }
                    Spacer(Modifier.height(4.dp))
                    LiquidProgressBar(progress = state.globalProgress, animated = state.isRunning)
                    Text(
                        text = strings.optimizingCount(doneCount, relevantApps.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        // "Pesquisar" sits directly above "Apps Restritos", "Adicionar app" above "Apps
        // do Sistema" - both rows split into the same two equal-weight columns so they
        // line up as a proper grid instead of drifting apart (SpaceBetween on the top
        // row used to push those two to the far edges while the bottom row split down
        // the middle, so nothing actually lined up).
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillButton(
                    text = strings.searchAppsButton,
                    icon = Icons.Filled.Search,
                    active = true,
                    iconColor = Color(0xFF4A90E2),
                    modifier = Modifier.weight(1f),
                    onClick = { showSearch = !showSearch }
                )
                PillButton(
                    text = strings.addAppButton,
                    icon = Icons.Filled.Add,
                    active = true,
                    iconColor = Color(0xFF4A90E2),
                    modifier = Modifier.weight(1f),
                    onClick = { showAddAppDialog = true }
                )
            }
            if (showSearch) {
                androidx.compose.material3.OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(strings.addAppSearchPlaceholder) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color(0xFF4A90E2)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = null)
                            }
                        }
                    },
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF4A90E2),
                        unfocusedBorderColor = scheme.outline,
                        focusedTextColor = scheme.onSurface,
                        unfocusedTextColor = scheme.onSurface
                    )
                )
            }
            if (!selectionActive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PillButton(
                        text = strings.restrictedAppsCount(excludedCount),
                        icon = Icons.Filled.Block,
                        active = false,
                        iconColor = Color(0xFFE74C3C),
                        modifier = Modifier.weight(1f),
                        onClick = onOpenExceptions
                    )
                    PillButton(
                        text = strings.systemAppsButton,
                        icon = Icons.Filled.Android,
                        active = includeSystemApps,
                        iconColor = Color(0xFF00BCD4),
                        modifier = Modifier.weight(1f),
                        onClick = onToggleSystemApps
                    )
                }
            }
        }

        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()

        val displayedApps = remember(state.apps, searchQuery) {
            if (searchQuery.isBlank()) state.apps
            else state.apps.filter { it.appName.contains(searchQuery.trim(), ignoreCase = true) }
        }

        // Auto-scrolls to the first newly-added app so the user sees the green
        // confirmation flash without having to manually scroll to find it.
        LaunchedEffect(lastAddedPackages) {
            if (lastAddedPackages.isNotEmpty()) {
                val index = state.apps.indexOfFirst { it.packageName in lastAddedPackages }
                if (index >= 0) {
                    coroutineScope.launch { listState.animateScrollToItem(index) }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(displayedApps, key = { it.packageName }) { app ->
                val isSelected = app.packageName in state.selectedPackages
                val rowContent = @Composable {
                    AppRow(
                        app = app,
                        isCurrent = app.status == OptimizationStatus.OPTIMIZING,
                        isSelected = isSelected,
                        selectionActive = selectionActive,
                        flash = app.packageName == flashPackage,
                        justAdded = app.packageName in lastAddedPackages,
                        animationsEnabled = animationsEnabled,
                        strings = strings,
                        onClick = {
                            if (selectionActive) {
                                onToggleSelect(app.packageName)
                            } else {
                                selectedApp = app
                                if (app.needsOptimization) onDismissNeedsOptimization(app.packageName)
                            }
                        },
                        onLongClick = { onToggleSelect(app.packageName) }
                    )
                }
                // Swipe gestures only make sense outside multi-select mode (where a tap
                // already means something different) - while selecting, just show the
                // plain row with no swipe wrapper at all.
                if (selectionActive) {
                    rowContent()
                } else {
                    SwipeableAppRow(
                        strings = strings,
                        onSwipeRight = { onHideFromList(app.packageName) },
                        onSwipeLeft = { onToggleExcluded(app.packageName) },
                        content = rowContent
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!selectionActive) {
                GlassButton(text = strings.newOptimization, onClick = onNewOptimization)
            }
            GlowButton(
                text = when {
                    state.isRunning -> strings.pauseOptimization
                    selectionActive -> strings.optimizeSelected(state.selectedPackages.size)
                    else -> strings.startOptimization
                },
                onClick = if (state.isRunning) onPause else onStart
            )
        }
    }

    selectedApp?.let { app ->
        AppDetailDialog(
            app = app,
            strings = strings,
            onToggleExcluded = {
                onToggleExcluded(app.packageName)
                flashPackage = app.packageName
                selectedApp = null
            },
            onDismiss = { selectedApp = null }
        )
    }

    if (showAddAppDialog) {
        AddAppDialog(
            apps = allApps,
            strings = strings,
            onConfirm = { packages ->
                onAddAppsToList(packages)
                showAddAppDialog = false
            },
            onDismiss = { showAddAppDialog = false }
        )
    }
}

/** Search picker for finding and targeting apps that aren't visible in the main list -
 *  most commonly system apps hidden by the "Incluir apps do sistema" filter. Searches
 *  the FULL unfiltered app list (see [com.otimizadordroid.viewmodel.OptimizerViewModel.allApps]),
 *  not just what's currently shown. Tap to check one or more apps, then confirm with the
 *  "Adicionar à lista" button - they're pinned into the main list and queued to compile. */
@Composable
private fun AddAppDialog(apps: List<AppEntity>, strings: Strings, onConfirm: (Set<String>) -> Unit, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf(setOf<String>()) }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.appName.contains(query.trim(), ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurfaceVariant,
        title = { Text(strings.addAppDialogTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(strings.addAppSearchPlaceholder) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    keyboardOptions = KeyboardOptions.Default,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = scheme.primary,
                        unfocusedBorderColor = scheme.outline,
                        focusedTextColor = scheme.onSurface,
                        unfocusedTextColor = scheme.onSurface
                    )
                )
                if (filtered.isEmpty()) {
                    Text(strings.addAppEmpty, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filtered, key = { it.packageName }) { app ->
                            val isChecked = app.packageName in picked
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(if (isChecked) Modifier.background(scheme.primaryContainer.copy(alpha = 0.15f)) else Modifier)
                                    .clickable {
                                        picked = if (isChecked) picked - app.packageName else picked + app.packageName
                                    }
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SelectionCheckbox(isChecked)
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(scheme.surfaceContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AppIcon(packageName = app.packageName, modifier = Modifier.size(22.dp))
                                }
                                Text(text = app.appName, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
                            }
                        }
                    }
                }
                if (picked.isNotEmpty()) {
                    GlowButton(
                        text = strings.addAppConfirmButton(picked.size),
                        onClick = { onConfirm(picked) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.appDetailClose, color = scheme.primary)
            }
        }
    )
}

/** Dedicated sub-page (not a dialog) listing every excluded app, reached from the
 *  "Exceções (N)" link. Supports the same long-press multi-select pattern as the main
 *  list, for bulk removal via [onRemoveSelected]. */
@Composable
private fun ExceptionListScreen(
    apps: List<AppEntity>,
    selection: Set<String>,
    strings: Strings,
    onBack: () -> Unit,
    onToggleSelect: (String) -> Unit,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onRemoveOne: (String) -> Unit,
    onRemoveSelected: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val selectionActive = selection.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = strings.backAction, tint = scheme.onSurface)
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = strings.restrictedAppsCount(apps.size),
                style = MaterialTheme.typography.headlineLarge,
                color = scheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }

        if (apps.isNotEmpty()) {
            // Quick bulk select/deselect - much faster than long-pressing every row
            // individually when the user wants to clear out most/all exceptions. A
            // real bordered button of its own row now, instead of a bare text link
            // squeezed into the header next to a title that can already run long.
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(scheme.primaryContainer.copy(alpha = 0.2f))
                        .clickable(onClick = if (selectionActive) onClearSelection else onSelectAll)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (selectionActive) Icons.Filled.Close else Icons.Filled.Check,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (selectionActive) strings.deselectAllButton else strings.selectAllButton,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (selectionActive) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.exceptionSelectedCount(selection.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = onRemoveSelected) {
                    Text(strings.removeSelectedExceptions, color = scheme.error)
                }
            }
        }

        if (apps.isEmpty()) {
            Text(
                text = strings.exceptionListEmpty,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(apps, key = { it.packageName }) { app ->
                    val isSelected = app.packageName in selection
                    ExceptionRow(
                        app = app,
                        isSelected = isSelected,
                        selectionActive = selectionActive,
                        onClick = { if (selectionActive) onToggleSelect(app.packageName) else onRemoveOne(app.packageName) },
                        onLongClick = { onToggleSelect(app.packageName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExceptionRow(
    app: AppEntity,
    isSelected: Boolean,
    selectionActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        active = isSelected,
        cornerRadius = 16.dp,
        onClick = onClick,
        onLongClick = onLongClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectionActive) {
                    SelectionCheckbox(isSelected)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(scheme.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(packageName = app.packageName, modifier = Modifier.size(28.dp))
                }
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            if (!selectionActive) {
                Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = scheme.onSurfaceVariant)
                }
            }
        }
    }
}

/**
 * In-memory cache of already-decoded app icons, keyed by package name.
 *
 * Without this, scrolling a long app list would re-decode and re-convert the same
 * icon Drawable into a Bitmap every single time a row scrolls back into view -
 * wasted CPU work that shows up as jank on lists with 100+ apps (like this app's own
 * "158 aplicativos detectados"). A small capped cache means each icon is decoded once.
 */
private object AppIconCache {
    private const val MAX_ENTRIES = 400
    private val cache = object : LinkedHashMap<String, androidx.compose.ui.graphics.ImageBitmap>(MAX_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, androidx.compose.ui.graphics.ImageBitmap>?): Boolean =
            size > MAX_ENTRIES
    }

    @Synchronized
    fun get(packageName: String): androidx.compose.ui.graphics.ImageBitmap? = cache[packageName]

    @Synchronized
    fun put(packageName: String, bitmap: androidx.compose.ui.graphics.ImageBitmap) {
        cache[packageName] = bitmap
    }
}

/** Loads the real installed-app icon via PackageManager; falls back to a generic glyph
 *  if the package can't be resolved (e.g. it was uninstalled after the list was built).
 *
 *  Decoding happens off the main thread (Dispatchers.IO) and is cached, so scrolling a
 *  long list never blocks a frame re-decoding an icon it already showed before. */
@Composable
private fun AppIcon(packageName: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var bitmap by remember(packageName) { mutableStateOf(AppIconCache.get(packageName)) }

    LaunchedEffect(packageName) {
        if (bitmap == null) {
            val decoded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    // A ~48dp icon at typical density is well under 200px - decoding at
                    // full mipmap resolution (often 192px+) would just waste memory.
                    context.packageManager.getApplicationIcon(packageName)
                        .toBitmap(width = 128, height = 128)
                        .asImageBitmap()
                }.getOrNull()
            }
            if (decoded != null) {
                AppIconCache.put(packageName, decoded)
                bitmap = decoded
            }
        }
    }

    if (bitmap != null) {
        Image(bitmap = bitmap!!, contentDescription = null, modifier = modifier)
    } else {
        Icon(
            imageVector = Icons.Filled.Android,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
        )
    }
}

/** Proof that optimization is real: shows the actual `pm compile` shell output for this
 *  app, captured verbatim from the privileged Shizuku process when it ran - plus the
 *  button to add/remove this app from the exception list. Tapping it immediately
 *  closes this dialog and returns to the list (the caller also triggers a brief flash
 *  highlight on that row as visual confirmation). */
@Composable
private fun AppDetailDialog(app: AppEntity, strings: Strings, onToggleExcluded: () -> Unit, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurfaceVariant,
        title = { Text(app.appName, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailField(strings.appDetailPackage, app.packageName)
                if (app.lastCompileMode != null) {
                    DetailField(strings.appDetailMode, modeDisplayName(app.lastCompileMode, strings))
                }
                if (app.lastOptimizedAt != null) {
                    val formatted = remember(app.lastOptimizedAt) {
                        SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(app.lastOptimizedAt))
                    }
                    DetailField(strings.appDetailTimestamp, formatted)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.appDetailLog,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(scheme.surfaceContainerLowest)
                        .padding(12.dp)
                ) {
                    Text(
                        text = app.lastResultLog?.takeIf { it.isNotBlank() } ?: strings.appDetailNoLog,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                        color = scheme.onSurface
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(scheme.surfaceContainer.copy(alpha = 0.6f))
                        .clickable(onClick = onToggleExcluded)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Block, contentDescription = null, tint = scheme.error)
                    Text(
                        text = if (app.isExcluded) strings.removeFromExceptions else strings.addToExceptions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.appDetailClose, color = scheme.primary)
            }
        }
    )
}

@Composable
private fun DetailField(label: String, value: String) {
    val scheme = MaterialTheme.colorScheme
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
    }
}

/**
 * Wraps a row with swipe-to-act gestures: swipe right removes the app from the main
 * list (same as long-press -> "Remover da lista"), swipe left adds it to Apps
 * Restritos (same as the exclude toggle in its detail dialog). Both are one-tap
 * shortcuts for actions that already exist elsewhere in the UI - this doesn't add any
 * new capability, just a faster gesture for the two most common ones.
 *
 * Built on Material3's own SwipeToDismissBox rather than a hand-rolled drag detector -
 * it already handles the touch-slop/direction-confirmation logic Compose needs to
 * correctly tell "the user means to swipe this row" apart from "the user means to
 * swipe between tabs" (this screen lives inside a HorizontalPager, which also listens
 * for horizontal drags) - a hand-rolled version would risk exactly the accidental
 * tab-change the swipe needs to avoid.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableAppRow(
    strings: Strings,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    content: @Composable () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> onSwipeRight()
                SwipeToDismissBoxValue.EndToStart -> onSwipeLeft()
                SwipeToDismissBoxValue.Settled -> {}
            }
            // Always let the box settle back to center - the row itself disappears on
            // its own once the underlying data changes (hidden/excluded apps drop out
            // of this list's query), so we don't need SwipeToDismissBox's own
            // "stay dismissed" state to also try to remove it.
            false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val (icon, color, alignment, description) = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> ActionVisual(Icons.Filled.VisibilityOff, Color(0xFF757575), Alignment.CenterStart, strings.removeSelectionFromList)
                SwipeToDismissBoxValue.EndToStart -> ActionVisual(Icons.Filled.Block, Color(0xFFE74C3C), Alignment.CenterEnd, strings.addToExceptions)
                SwipeToDismissBoxValue.Settled -> ActionVisual(null, Color.Transparent, Alignment.Center, null)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(color.copy(alpha = 0.18f))
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                if (icon != null) {
                    Icon(imageVector = icon, contentDescription = description, tint = color)
                }
            }
        },
        content = { content() }
    )
}

private data class ActionVisual(
    val icon: androidx.compose.ui.graphics.vector.ImageVector?,
    val color: Color,
    val alignment: Alignment,
    val description: String?
)

@Composable
private fun AppRow(
    app: AppEntity,
    isCurrent: Boolean,
    isSelected: Boolean,
    selectionActive: Boolean,
    flash: Boolean,
    justAdded: Boolean,
    animationsEnabled: Boolean,
    strings: Strings,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val contentAlpha = if (app.isExcluded) 0.5f else 1f

    // Brief highlight pulse right after this app is added to/removed from the
    // exception list from the detail dialog - visual confirmation the action landed.
    val flashAlpha = remember { Animatable(0f) }
    LaunchedEffect(flash, animationsEnabled) {
        if (flash) {
            if (animationsEnabled) {
                flashAlpha.snapTo(0.55f)
                flashAlpha.animateTo(0f, animationSpec = tween(650))
            } else {
                flashAlpha.snapTo(0f)
            }
        }
    }

    // Green highlight that eases in when this app was just added via the "+" picker,
    // holds, then eases back out on its own once ViewModel clears lastAddedPackages a
    // few seconds later - confirms which apps landed without needing to scroll to find
    // them. FastOutSlowIn gives it a softer, more polished feel than a linear fade.
    val justAddedAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (justAdded) 0.32f else 0f,
        animationSpec = if (animationsEnabled) {
            tween(if (justAdded) 450 else 900, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        } else {
            tween(0)
        },
        label = "just-added-alpha"
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            active = isCurrent || isSelected,
            cornerRadius = 16.dp,
            onClick = onClick,
            onLongClick = onLongClick
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectionActive) {
                            SelectionCheckbox(isSelected)
                        }
                        Box(
                            modifier = Modifier.size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(scheme.surfaceContainer.copy(alpha = contentAlpha)),
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(packageName = app.packageName, modifier = Modifier.size(28.dp))
                            }
                            // Small system-app badge so the user can tell at a glance
                            // which rows are system apps once "Apps do Sistema" is on.
                            if (app.isSystemApp) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(scheme.surfaceContainerHighest)
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Android,
                                        contentDescription = strings.systemAppsButton,
                                        tint = Color(0xFF00BCD4),
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                        Column {
                            Text(
                                text = app.appName,
                                style = MaterialTheme.typography.titleMedium,
                                color = scheme.onSurface.copy(alpha = contentAlpha),
                                maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (app.isExcluded) strings.excludedLabel else statusLabel(app, strings),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (app.isExcluded) scheme.error else scheme.onSurfaceVariant
                            )
                        }
                    }
                    if (!selectionActive) {
                        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                            if (app.isExcluded) {
                                Icon(Icons.Filled.Block, contentDescription = strings.excludedLabel, tint = scheme.error)
                            } else {
                                StatusIcon(app.status, app.needsOptimization, animationsEnabled)
                            }
                        }
                    }
                }
                if (!app.isExcluded) {
                    LiquidProgressBar(
                        progress = if (app.status == OptimizationStatus.OPTIMIZED || app.status == OptimizationStatus.SKIPPED) 1f
                        else if (app.status == OptimizationStatus.OPTIMIZING) 0.5f else 0f,
                        animated = app.status == OptimizationStatus.OPTIMIZING
                    )
                }
            }
        }
        if (flashAlpha.value > 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(scheme.primary.copy(alpha = flashAlpha.value))
            )
        }
        if (justAddedAlpha > 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF2ECC71).copy(alpha = justAddedAlpha))
            )
        }
    }
}

@Composable
private fun SelectionCheckbox(selected: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (selected) scheme.primary else scheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(16.dp))
        }
    }
}

/**
 * Colored status dot + short single-line label for the global status card - replaces
 * the old text chip, which could wrap awkwardly ("PROCESS" / "ANDO") when squeezed for
 * horizontal space next to the percentage text. Orange and blinking while a batch is
 * actively running, solid green once it finishes at 100%, gray otherwise (idle/paused).
 */
@Composable
private fun OptimizationStatusIndicator(state: OptimizeUiState, strings: Strings) {
    val scheme = MaterialTheme.colorScheme
    val isCompleted = !state.isRunning && !state.isPaused && state.globalProgress >= 1f
    val dotColor = when {
        state.isRunning -> Color(0xFFFF9800) // orange
        isCompleted -> Color(0xFF2ECC71)     // green
        else -> scheme.onSurfaceVariant
    }
    val label = when {
        state.isRunning -> strings.processing
        isCompleted -> strings.completedStatus
        state.isPaused -> strings.paused
        else -> strings.stopped
    }

    val infiniteTransition = rememberInfiniteTransition(label = "status-dot-blink")
    val blinkAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "blink-alpha"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(scheme.surfaceContainerHighest.copy(alpha = 0.8f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor.copy(alpha = if (state.isRunning) blinkAlpha else 1f))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurface,
            maxLines = 1,
            softWrap = false
        )
    }
}

/** A real labeled button ("Atualizar") whose icon spins while [isRefreshing] is true,
 *  so the user actually sees feedback that the app list is being re-scanned instead of
 *  a bare icon that's easy to miss/not recognize as a button. */
@Composable
private fun RefreshButton(isRefreshing: Boolean, text: String, onClick: () -> Unit) {
    val green = Color(0xFF2ECC71)
    val infiniteTransition = rememberInfiniteTransition(label = "refresh-spin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing)),
        label = "rotation"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(green.copy(alpha = 0.18f))
            .clickable(enabled = !isRefreshing, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = text,
            tint = green,
            modifier = Modifier
                .size(16.dp)
                .rotate(if (isRefreshing) rotation else 0f)
        )
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = green, fontWeight = FontWeight.SemiBold)
    }
}

/** Small pill button used for the row of quick actions above the app list ("+
 *  Adicionar app", "Apps Restritos", "Apps do Sistema"). [active] highlights it like a
 *  toggle (used for "Apps do Sistema", which reflects an on/off filter). */
@Composable
private fun PillButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    iconColor: Color? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val bg = if (active) (iconColor ?: scheme.primary).copy(alpha = 0.28f) else scheme.surfaceContainerHigh.copy(alpha = 0.7f)
    val fg = iconColor ?: (if (active) scheme.primary else scheme.onSurfaceVariant)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = text, tint = fg)
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatusIcon(status: OptimizationStatus, needsOptimization: Boolean, animationsEnabled: Boolean) {
    val scheme = MaterialTheme.colorScheme
    when {
        status == OptimizationStatus.OPTIMIZED ->
            Icon(Icons.Filled.CheckCircle, contentDescription = "Otimizado", tint = Color(0xFF2ECC71))
        status == OptimizationStatus.SKIPPED ->
            Icon(Icons.Filled.DoneAll, contentDescription = "Ignorado", tint = scheme.onSurfaceVariant)
        status == OptimizationStatus.ERROR ->
            Icon(Icons.Filled.Error, contentDescription = "Erro", tint = scheme.error)
        status == OptimizationStatus.OPTIMIZING ->
            Icon(Icons.Filled.Refresh, contentDescription = "Compilando", tint = scheme.primary)
        needsOptimization -> {
            // Just updated (Play Store or elsewhere) - blinks orange until re-optimized
            // or the user views/dismisses it, so it's easy to spot at a glance.
            val color = Color(0xFFFF9800)
            if (animationsEnabled) {
                val infiniteTransition = rememberInfiniteTransition(label = "needs-opt-blink")
                val alpha by infiniteTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 0.35f,
                    animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
                    label = "blink-alpha"
                )
                Icon(Icons.Filled.HourglassEmpty, contentDescription = "Precisa otimizar", tint = color.copy(alpha = alpha))
            } else {
                Icon(Icons.Filled.HourglassEmpty, contentDescription = "Precisa otimizar", tint = color)
            }
        }
        else -> Icon(Icons.Filled.HourglassEmpty, contentDescription = "Aguardando", tint = scheme.onSurfaceVariant)
    }
}

private fun modeDisplayName(flag: String?, strings: Strings): String = when (flag) {
    CompileMode.SPEED_PROFILE.flag -> strings.modeSpeedNormalTitle
    CompileMode.SPEED.flag -> strings.modeSpeedCompleteTitle
    CompileMode.EVERYTHING.flag -> strings.modeExtremeTitle
    else -> "-"
}

private fun statusLabel(app: AppEntity, strings: Strings): String = when (app.status) {
    OptimizationStatus.OPTIMIZED -> strings.statusOptimized(modeDisplayName(app.lastCompileMode, strings))
    OptimizationStatus.SKIPPED -> strings.statusSkipped
    OptimizationStatus.ERROR -> strings.statusError
    OptimizationStatus.OPTIMIZING -> strings.statusOptimizing
    OptimizationStatus.WAITING -> strings.statusWaiting
    OptimizationStatus.PENDING -> strings.statusPending
}
