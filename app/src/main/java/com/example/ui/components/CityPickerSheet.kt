package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CitySearchResult
import com.example.ui.theme.LocalAppResources
import com.example.ui.theme.appString
import com.example.ui.theme.asString
import com.example.ui.viewmodel.CitySearchUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CityPickerSheet(
    searchState: CitySearchUiState,
    onSearchQueryChange: (String) -> Unit,
    onCitySelected: (CitySearchResult) -> Unit,
    onQuickCitySelected: (String) -> Unit,
    onUseGpsClicked: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val resources = LocalAppResources.current
    var query by rememberSaveable { mutableStateOf("") }
    val popularCities = listOf(
        appString(R.string.city_kyiv),
        appString(R.string.city_lviv),
        appString(R.string.city_odesa),
        appString(R.string.city_kharkiv),
        appString(R.string.city_dnipro),
        appString(R.string.city_ivano_frankivsk)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = appString(R.string.city_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    onSearchQueryChange(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input"),
                placeholder = { Text(appString(R.string.city_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            query = ""
                            onSearchQueryChange("")
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = appString(R.string.clear_search_cd))
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    onUseGpsClicked()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_gps_button"),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(appString(R.string.use_gps_button))
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (searchState) {
                is CitySearchUiState.Idle -> {
                    Text(
                        text = appString(R.string.popular_cities_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        popularCities.forEach { city ->
                            AssistChip(
                                onClick = {
                                    onQuickCitySelected(city)
                                    onDismiss()
                                },
                                label = { Text(city) },
                                modifier = Modifier.testTag("quick_city_$city")
                            )
                        }
                    }
                }

                is CitySearchUiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                        Spacer(modifier = Modifier.size(12.dp))
                        Text(appString(R.string.searching_cities), style = MaterialTheme.typography.bodyMedium)
                    }
                }

                is CitySearchUiState.Error -> {
                    Text(
                        text = searchState.message.asString(resources),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }

                is CitySearchUiState.Results -> {
                    if (searchState.items.isEmpty()) {
                        Text(
                            text = appString(R.string.no_cities_found),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 300.dp)
                        ) {
                            items(searchState.items, key = { it.id }) { item ->
                                ListItem(
                                    headlineContent = { Text(item.name) },
                                    supportingContent = item.displaySubtitle.takeIf { it.isNotBlank() }?.let {
                                        { Text(it) }
                                    },
                                    leadingContent = {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null)
                                    },
                                    modifier = Modifier
                                        .clickable {
                                            onCitySelected(item)
                                            onDismiss()
                                        }
                                        .testTag("city_result_${item.id}")
                                )
                                HorizontalDivider(thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}
