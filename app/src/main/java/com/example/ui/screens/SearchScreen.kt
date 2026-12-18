package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.model.CatalogSortMode
import com.example.model.CatalogYearFilter
import com.example.model.SearchContentScope
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.smartsearch.SmartMediaType
import com.example.smartsearch.SmartPlaybackSource
import com.example.smartsearch.SmartSearchEpisode
import com.example.smartsearch.SmartSearchItem
import com.example.smartsearch.SmartSearchUiState
import com.example.smartsearch.VexoraSmartSearchScreen
import com.example.ui.VexoraUiState

@Composable
fun SearchScreen(
    uiState: VexoraUiState,
    smartState: SmartSearchUiState = SmartSearchUiState(),
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit = onQueryChange,
    onSelectScope: (SearchContentScope) -> Unit = {},
    onSelectSmartMediaType: (SmartMediaType) -> Unit = {},
    onSelectGenre: (SeriesGenre) -> Unit = {},
    onSelectYearFilter: (CatalogYearFilter) -> Unit = {},
    onSelectSortMode: (CatalogSortMode) -> Unit = {},
    onToggleOnlyPlayable: () -> Unit = {},
    onClearFilters: () -> Unit = {},
    onLoadNextSmartPage: () -> Unit = {},
    onRetrySmartSearch: () -> Unit = {},
    onOpenSmartItem: (SmartSearchItem) -> Unit = {},
    onPlaySmartItemDirect: (SmartSearchItem) -> Unit = {},
    onCloseSmartDetail: () -> Unit = {},
    onRetrySmartDetailSources: () -> Unit = {},
    onPlaySmartDetailSource: (SmartSearchItem, SmartPlaybackSource) -> Unit = { _, _ -> },
    onPlaySmartDetailEpisode: (SmartSearchItem, SmartSearchEpisode) -> Unit = { _, _ -> },
    onRemoveRecentQuery: (String) -> Unit = {},
    onClearRecentQueries: () -> Unit = {},
    onBackClick: () -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavoriteChannel: (TvChannel) -> Unit,
    modifier: Modifier = Modifier
) {
    VexoraSmartSearchScreen(
        smartState = smartState,
        liveChannels = uiState.searchMatchingChannels,
        favoriteIds = uiState.favoriteIds,
        activeScope = uiState.searchScope,
        onQueryChange = onQueryChange,
        onSubmitQuery = onSubmitQuery,
        onSelectScope = onSelectScope,
        onSelectMediaType = onSelectSmartMediaType,
        onSelectGenre = onSelectGenre,
        onSelectYearFilter = onSelectYearFilter,
        onSelectSortMode = onSelectSortMode,
        onToggleOnlyPlayable = onToggleOnlyPlayable,
        onClearFilters = onClearFilters,
        onLoadNextPage = onLoadNextSmartPage,
        onRetrySearch = onRetrySmartSearch,
        onOpenItem = onOpenSmartItem,
        onPlayItemDirect = onPlaySmartItemDirect,
        onCloseDetail = onCloseSmartDetail,
        onRetryDetailSources = onRetrySmartDetailSources,
        onPlayDetailSource = onPlaySmartDetailSource,
        onPlayDetailEpisode = onPlaySmartDetailEpisode,
        onRemoveRecentQuery = onRemoveRecentQuery,
        onClearRecentQueries = onClearRecentQueries,
        onPlayChannel = onPlayChannel,
        onToggleFavoriteChannel = onToggleFavoriteChannel,
        onBackClick = onBackClick,
        modifier = modifier
    )
}
