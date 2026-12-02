package net.albertopedron.eguasti.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarColors
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import eguasti.composeapp.generated.resources.Res
import eguasti.composeapp.generated.resources.navigate_back
import eguasti.composeapp.generated.resources.search_clear
import eguasti.composeapp.generated.resources.search_hint
import eguasti.composeapp.generated.resources.search_title
import net.albertopedron.eguasti.data.model.GeocodingSuggestion
import net.albertopedron.eguasti.ui.theme.EGuastiTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = viewModel { SearchViewModel() },
    onNavigateToMap: () -> Unit = {},
    onNavigateToMapAt: (latitude: Double, longitude: Double) -> Unit = { _, _ -> },
) {
    val suggestions by viewModel.suggestions.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.location.collect { location ->
            onNavigateToMapAt(location.latitude, location.longitude)
        }
    }

    SearchScreen(
        onQueryChange = viewModel::onQueryChange,
        suggestions = suggestions,
        onSuggestionClick = viewModel::onSuggestionClick,
        onNavigateToMap = onNavigateToMap,
    )
}

@Composable
private fun SearchScreen(
    onQueryChange: (String) -> Unit,
    suggestions: List<GeocodingSuggestion>,
    onSuggestionClick: (GeocodingSuggestion) -> Unit,
    onNavigateToMap: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        topBar = { SearchTopBar(onNavigateToMap) },
    ) { innerPadding ->
        SearchContent(
            onQueryChange = onQueryChange,
            suggestions = suggestions,
            onSuggestionClick = onSuggestionClick,
            contentPadding = innerPadding,
        )
    }
}

@Composable
private fun SearchTopBar(navigateBack: () -> Unit) {
    TopAppBar(
        title = { Text(stringResource(Res.string.search_title)) },
        navigationIcon = {
            IconButton(onClick = navigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.navigate_back))
            }
        },
    )
}

@Composable
private fun SearchContent(
    onQueryChange: (String) -> Unit,
    suggestions: List<GeocodingSuggestion>,
    onSuggestionClick: (GeocodingSuggestion) -> Unit,
    contentPadding: PaddingValues,
) {
    val textFieldState = rememberTextFieldState()
    val focusRequester = remember { FocusRequester() }

    SideEffect(Unit) {
        focusRequester.requestFocus()
    }

    SideEffect(textFieldState.text) {
        onQueryChange(textFieldState.text.toString())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 16.dp),
    ) {
        SearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    textFieldState = textFieldState,
                    searchBarState = rememberSearchBarState(),
                    onSearch = { suggestions.firstOrNull()?.let(onSuggestionClick) },
                    modifier = Modifier.focusRequester(focusRequester),
                    trailingIcon = {
                        if (textFieldState.text.isNotEmpty()) {
                            IconButton(onClick = { textFieldState.clearText() }) {
                                Icon(Icons.Default.Close, stringResource(Res.string.search_clear))
                            }
                        }
                    },
                    placeholder = { Text(stringResource(Res.string.search_hint)) },
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        )

        if (suggestions.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = suggestions, key = { it.key }) { suggestion ->
                    SuggestionItem(
                        suggestion = suggestion,
                        onClick = { onSuggestionClick(suggestion) },
                    )
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    inputField: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = SearchBarDefaults.inputFieldShape,
    colors: SearchBarColors = SearchBarDefaults.colors(),
    tonalElevation: Dp = SearchBarDefaults.TonalElevation,
    shadowElevation: Dp = SearchBarDefaults.ShadowElevation,
) {
    SearchBarImpl(
        inputField = inputField,
        modifier = modifier,
        shape = shape,
        containerColor = colors.containerColor,
        contentColor = contentColorFor(colors.containerColor),
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
    )
}

@Composable
private fun SearchBarImpl(
    inputField: @Composable () -> Unit,
    modifier: Modifier,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    tonalElevation: Dp,
    shadowElevation: Dp,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        content = inputField,
    )
}

@Composable
private fun SuggestionItem(
    suggestion: GeocodingSuggestion,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = CircleShape,
                    ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.size(12.dp))

            Text(
                text = suggestion.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun SearchScreenPreview() {
    EGuastiTheme {
        SearchScreen(
            onQueryChange = {},
            suggestions = listOf(
                GeocodingSuggestion(text = "Via Roma, Comacchio, Ferrara", key = "k1"),
                GeocodingSuggestion(text = "Piazza Duomo, Milano", key = "k2"),
                GeocodingSuggestion(text = "Via dei Condotti, Roma", key = "k3"),
            ),
            onSuggestionClick = {},
            onNavigateToMap = {},
        )
    }
}
