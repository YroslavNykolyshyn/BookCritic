package com.bc.home.book_to_read.list

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.bc.core.theme.AppTheme
import com.bc.core.theme.DMSerifDisplay
import com.bc.core.widgets.AppActionButton
import com.bc.core.widgets.AppTopBar
import com.bc.core.widgets.ButtonStyle
import com.bc.core.widgets.SwipeItemType
import com.bc.core.widgets.SwipeableBookItem
import com.bc.home.BookToReadUIItem
import com.bc.model.repository.BookGenres
import com.bc.model.repository.RecommendedBook

@Composable
fun BookToReadListScreen(
    uiState: BookToReadListUiState,
    onAction: (BookToReadListUIAction) -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Your to read shelf", onAction = {
                    onAction(BookToReadListUIAction.OnBackClicked)
                })
        }) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = AppTheme.dimensions.paddingBig)
        ) {
            items(
                items = uiState.books,
                key = { it.id },
            ) { book ->
                SwipeableBookItem(
                    bookId = book.id,
                    startAction = SwipeItemType.Delete,
                    onStartAction = { onAction(BookToReadListUIAction.OnDeleteBookToRead(book)) }
                ) { cardModifier ->
                    BookToReadUIItem(
                        modifier = cardModifier,
                        book = book,
                        onClick = {
                            // No action needed
                        },
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Add a book",
                        icon = Icons.Default.Add,
                        onClick = {
                            onAction(BookToReadListUIAction.OnAddBookToRead)
                        },
                        style = ButtonStyle.White,
                    )

                    AppActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Find next read",
                        onClick = {
                            onAction(BookToReadListUIAction.OnAddRecommendationBook)
                        },
                        style = ButtonStyle.Primary,
                    )
                }
            }

            item {
                if (uiState.recommendation.isVisible) {
                    RecommendationSheet(state = uiState, onAction = onAction)
                }
            }
        }
        if (uiState.isOfflineDialogVisible) {
            OfflineDialog(
                onOpenSettings = { onAction(BookToReadListUIAction.OnDismissOfflineDialog) },
                onDismiss = { onAction(BookToReadListUIAction.OnDismissOfflineDialog) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationSheet(
    state: BookToReadListUiState,
    onAction: (BookToReadListUIAction) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val bookToReadState = state.recommendation
    val canAddMore = bookToReadState.selectedGenres.size < MAX_GENRES
    val predefinedIds = remember { BookGenres.predefined.map { it.id }.toSet() }
    val customSelected = bookToReadState.selectedGenres.filter { it.id !in predefinedIds }
    val error = bookToReadState.error

    ModalBottomSheet(
        onDismissRequest = { onAction(BookToReadListUIAction.OnDismissRecommendations) },
        sheetState = sheetState,
        containerColor = AppTheme.colors.surface,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = "What do you feel like reading?",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = DMSerifDisplay),
                )
            }
            item {
                Text(
                    text = "Pick up to $MAX_GENRES genres · ${bookToReadState.selectedGenres.size}/$MAX_GENRES",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (BookGenres.predefined + customSelected).forEach { genre ->
                        val selected = bookToReadState.selectedGenres.any { it.id == genre.id }
                        GenreTile(
                            label = genre.name,
                            selected = selected,
                            enabled = selected || canAddMore,
                            onClick = { onAction(BookToReadListUIAction.OnGenreToggled(genre)) },
                        )
                    }
                    if (!bookToReadState.isAddingCustomGenre) {
                        GenreTile(
                            label = "Add new genre",
                            selected = false,
                            enabled = canAddMore,
                            outlined = true,
                            leadingIcon = Icons.Default.Add,
                            onClick = { onAction(BookToReadListUIAction.OnAddCustomGenreClicked) },
                        )
                    }
                }
            }

            if (bookToReadState.isAddingCustomGenre) {
                item {
                    CustomGenreField(
                        value = bookToReadState.customGenreInput,
                        onValueChange = { onAction(BookToReadListUIAction.OnCustomGenreInputChanged(it)) },
                        onConfirm = { onAction(BookToReadListUIAction.OnConfirmCustomGenre) },
                        onCancel = { onAction(BookToReadListUIAction.OnCancelCustomGenre) },
                    )
                }
            }

            item {
                Button(
                    onClick = { onAction(BookToReadListUIAction.OnSearchRecommendations) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !bookToReadState.isLoading && !bookToReadState.isSaving &&
                            (bookToReadState.selectedGenres.isNotEmpty() || bookToReadState.customGenreInput.isNotBlank()),
                ) { Text("Find books") }
            }

            if (bookToReadState.isSaving) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }

            when {
                bookToReadState.isLoading -> item {
                    Box(Modifier
                        .fillMaxWidth()
                        .padding(24.dp), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                error != null -> item { Text(error, color = MaterialTheme.colorScheme.error) }
                bookToReadState.hasSearched && state.books.isEmpty() -> item {
                    Text("No books found. Try different or broader genres.")
                }
                else -> items(state.recommendation.books, key = { it.id }) { book ->
                    RecommendedBookRow(
                        book = book,
                        onClick = { onAction(BookToReadListUIAction.OnRecommendedBookPicked(book)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun GenreTile(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    outlined: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    val background = when {
        selected -> AppTheme.colors.primary
        else -> Color.Transparent
    }
    val textColor = when {
        selected -> Color.White
        else -> AppTheme.colors.primary
    }
    val borderColor = when {
        selected -> Color.Transparent
        outlined -> colors.outline
        else -> AppTheme.colors.primary
    }

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Checkbox,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        when {
            selected -> Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
            leadingIcon != null -> Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
        )
    }
}

@Composable
private fun CustomGenreField(
    value: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            singleLine = true,
            label = { Text("Your genre") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onConfirm() }),
            trailingIcon = {
                IconButton(onClick = onConfirm, enabled = value.isNotBlank()) {
                    Icon(Icons.Default.Check, contentDescription = "Add genre")
                }
            },
        )
        IconButton(onClick = onCancel) {
            Icon(Icons.Default.Close, contentDescription = "Cancel")
        }
    }
}

@Composable
private fun RecommendedBookRow(book: RecommendedBook, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = book.coverUrl,
            contentDescription = book.title,
            modifier = Modifier
                .size(width = 56.dp, height = 84.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                book.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                book.author,
                style = MaterialTheme.typography.bodyMedium,
                color = AppTheme.colors.secondary
            )
            Text("${book.pageCount} pages", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun OfflineDialog(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    AlertDialog(
        containerColor = AppTheme.colors.surface,
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.WifiOff, contentDescription = null) },
        title = { Text("You're offline") },
        text = { Text("Turn on Wi-Fi or mobile data to get book recommendations.") },
        confirmButton = {
            TextButton(onClick = {
                context.openInternetSettings()
                onOpenSettings()
            }) { Text("Open settings") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Not now") }
        },
    )
}

private fun Context.openInternetSettings() {
    val intent = Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}


private const val MAX_GENRES = 3