package com.nocta.vault.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nocta.vault.VaultViewModel
import com.nocta.vault.data.Entry
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(vm: VaultViewModel) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    var query by rememberSaveable { mutableStateOf("") }
    var searching by rememberSaveable { mutableStateOf(false) }
    var onlyFavorites by rememberSaveable { mutableStateOf(false) }
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    var sheetOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Entry?>(null) }

    val shown = remember(vm.entries, query, onlyFavorites) {
        vm.entries
            .filter { e ->
                (!onlyFavorites || e.favorite) &&
                    (query.isBlank() ||
                        e.title.contains(query, true) ||
                        e.username.contains(query, true) ||
                        e.url.contains(query, true))
            }
            .sortedWith(compareByDescending<Entry> { it.favorite }.thenBy { it.title.lowercase() })
    }
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    BackHandler(enabled = searching) {
        searching = false
        query = ""
    }

    fun toast(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    AnimatedContent(
                        targetState = searching,
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                        label = "barTitle",
                    ) { isSearching ->
                        if (isSearching) {
                            val focus = remember { FocusRequester() }
                            LaunchedEffect(Unit) { focus.requestFocus() }
                            TextField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = { Text("Buscar…") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                ),
                            )
                        } else {
                            Column {
                                Text("Nocta", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    when (vm.entries.size) {
                                        0 -> "Bóveda vacía"
                                        1 -> "1 elemento"
                                        else -> "${vm.entries.size} elementos"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                },
                actions = {
                    AnimatedContent(
                        targetState = searching,
                        transitionSpec = { (scaleIn(tween(200)) + fadeIn(tween(200))) togetherWith (scaleOut(tween(120)) + fadeOut(tween(120))) },
                        label = "barActions",
                    ) { isSearching ->
                        Row {
                            if (isSearching) {
                                IconButton(onClick = { searching = false; query = "" }) {
                                    Icon(Icons.Rounded.Close, "Cerrar búsqueda")
                                }
                            } else {
                                IconButton(onClick = { searching = true }) { Icon(Icons.Rounded.Search, "Buscar") }
                                IconButton(onClick = { vm.lock() }) { Icon(Icons.Rounded.Lock, "Bloquear") }
                                IconButton(onClick = { vm.openSettings() }) { Icon(Icons.Rounded.Settings, "Ajustes") }
                            }
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editing = null; sheetOpen = true },
                expanded = fabExpanded,
                icon = { Icon(Icons.Rounded.Add, null) },
                text = { Text("Nueva") },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(selected = !onlyFavorites, onClick = { onlyFavorites = false }, label = { Text("Todas") })
                FilterChip(
                    selected = onlyFavorites,
                    onClick = { onlyFavorites = true },
                    label = { Text("Favoritas") },
                    leadingIcon = { Icon(Icons.Rounded.Star, null, Modifier.size(18.dp)) },
                )
            }
            if (shown.isEmpty()) {
                EmptyState(hasEntries = vm.entries.isNotEmpty(), modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(shown, key = { it.id }) { entry ->
                        val index = shown.indexOf(entry)
                        Staggered(if (index < 8) index else 0, Modifier.animateItem()) {
                            EntryCard(
                                entry = entry,
                                expanded = expandedId == entry.id,
                                onToggle = { expandedId = if (expandedId == entry.id) null else entry.id },
                                onCopyUser = {
                                    copySecret(context, "Usuario", entry.username)
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    toast("Usuario copiado")
                                },
                                onCopyPass = {
                                    copySecret(context, "Contraseña", entry.password)
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    toast("Contraseña copiada · se borra en 30 s")
                                },
                                onFavorite = { vm.toggleFavorite(entry.id) },
                                onEdit = { editing = entry; sheetOpen = true },
                                onDelete = {
                                    vm.delete(entry.id)
                                    if (expandedId == entry.id) expandedId = null
                                    scope.launch {
                                        snackbar.currentSnackbarData?.dismiss()
                                        val result = snackbar.showSnackbar(
                                            "Eliminada «${entry.title}»",
                                            actionLabel = "Deshacer",
                                            duration = SnackbarDuration.Short,
                                        )
                                        if (result == SnackbarResult.ActionPerformed) vm.upsert(entry)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (sheetOpen) {
        EntrySheet(
            initial = editing,
            onDismiss = { sheetOpen = false },
            onSave = { entry ->
                vm.upsert(entry)
                sheetOpen = false
            },
        )
    }
}

@Composable
private fun EmptyState(hasEntries: Boolean, modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "empty")
    val bob by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "emptyBob",
    )
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(96.dp)
                .graphicsLayer { translationY = bob * density }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (hasEntries) Icons.Rounded.Search else Icons.Rounded.Lock,
                null,
                Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            if (hasEntries) "Sin resultados" else "Aún no hay contraseñas",
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (hasEntries) "Prueba con otra búsqueda o filtro." else "Toca «Nueva» para guardar la primera.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Avatar(title: String) {
    val palette = remember {
        listOf(0xFF5C6BC0, 0xFF26A69A, 0xFFEF6C00, 0xFFAB47BC, 0xFF42A5F5, 0xFFEC407A, 0xFF66BB6A).map { Color(it) }
    }
    val color = palette[(title.hashCode() and Int.MAX_VALUE) % palette.size]
    Box(
        Modifier.size(48.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            title.firstOrNull()?.uppercase() ?: "?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}

@Composable
private fun EntryCard(
    entry: Entry,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCopyUser: () -> Unit,
    onCopyPass: () -> Unit,
    onFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var reveal by remember(expanded) { mutableStateOf(false) }
    LaunchedEffect(reveal) {
        if (reveal) {
            delay(8000)
            reveal = false
        }
    }
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (expanded) scheme.secondaryContainer else scheme.surfaceContainerHigh,
        tween(300),
        label = "cardColor",
    )
    val arrow by animateFloatAsState(if (expanded) 180f else 0f, spring(dampingRatio = 0.7f), label = "arrow")

    Card(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(entry.title)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(entry.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        entry.username.ifBlank { entry.url.ifBlank { "Sin usuario" } },
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (entry.favorite) {
                    Icon(Icons.Rounded.Star, null, Modifier.size(20.dp), tint = Color(0xFFF59E0B))
                    Spacer(Modifier.width(6.dp))
                }
                Icon(
                    Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Contraer" else "Expandir",
                    modifier = Modifier.graphicsLayer { rotationZ = arrow },
                    tint = scheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = scheme.outlineVariant)
                    if (entry.username.isNotBlank()) {
                        DetailRow("Usuario", entry.username) {
                            IconButton(onClick = onCopyUser) { Icon(Icons.Rounded.ContentCopy, "Copiar usuario") }
                        }
                    }
                    DetailRow(
                        "Contraseña",
                        if (reveal) entry.password else "•".repeat(minOf(entry.password.length, 14).coerceAtLeast(6)),
                        monospace = true,
                    ) {
                        IconButton(onClick = { reveal = !reveal }) {
                            AnimatedContent(
                                targetState = reveal,
                                transitionSpec = { (scaleIn(tween(160)) + fadeIn(tween(160))) togetherWith (scaleOut(tween(100)) + fadeOut(tween(100))) },
                                label = "reveal",
                            ) { r ->
                                Icon(
                                    if (r) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    if (r) "Ocultar" else "Mostrar",
                                )
                            }
                        }
                        IconButton(onClick = onCopyPass) { Icon(Icons.Rounded.ContentCopy, "Copiar contraseña") }
                    }
                    if (entry.url.isNotBlank()) DetailRow("Sitio", entry.url) {}
                    if (entry.notes.isNotBlank()) DetailRow("Notas", entry.notes) {}
                    Row(
                        Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = onFavorite) {
                            Icon(if (entry.favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (entry.favorite) "Quitar" else "Favorita")
                        }
                        TextButton(onClick = onEdit) {
                            Icon(Icons.Rounded.Edit, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Editar")
                        }
                        TextButton(onClick = onDelete) {
                            Icon(Icons.Rounded.Delete, null, Modifier.size(18.dp), tint = scheme.error)
                            Spacer(Modifier.width(6.dp))
                            Text("Borrar", color = scheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    monospace: Boolean = false,
    actions: @Composable RowScope.() -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            AnimatedContent(
                targetState = value,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "detailValue",
            ) { v ->
                Text(
                    v,
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = if (monospace) FontFamily.Monospace else null,
                )
            }
        }
        actions()
    }
}
