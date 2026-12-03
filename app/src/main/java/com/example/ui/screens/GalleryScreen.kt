package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GalleryItem
import com.example.data.ShowcasePhoto
import com.example.data.StudioCatalog
import com.example.data.UiState
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmSilver

@Composable
fun GalleryScreen(
    selectedFilter: String,
    cloudGalleryState: UiState<List<GalleryItem>>,
    onSelectFilter: (String) -> Unit,
    onAddCloudPhoto: (String, String, String, String, (Boolean, String?) -> Unit) -> Unit,
    onDeleteCloudPhoto: (String) -> Unit,
    onBookCategory: (String) -> Unit
) {
    var selectedPhoto by remember { mutableStateOf<ShowcasePhoto?>(null) }
    var showAddPhotoDialog by remember { mutableStateOf(false) }

    val cloudShowcasePhotos = remember(cloudGalleryState) {
        when (cloudGalleryState) {
            is UiState.Success -> cloudGalleryState.data.map { item ->
                ShowcasePhoto(
                    id = "cloud_${item.id}",
                    title = item.title,
                    category = item.category,
                    galleryFilter = StudioCatalog.mapCategoryToFilter(item.category),
                    subtitle = item.caption.ifBlank { "Cloud portfolio photo · SK Photography" },
                    remoteUrl = item.imageUrl,
                    cloudDocId = item.id
                )
            }
            else -> emptyList()
        }
    }

    val combinedPhotos = remember(cloudShowcasePhotos, selectedFilter) {
        val all = cloudShowcasePhotos + StudioCatalog.curatedShowcasePhotos
        if (selectedFilter == "All") {
            all
        } else {
            all.filter { it.galleryFilter.equals(selectedFilter, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("gallery_screen_list"),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                SectionHeader(
                    eyebrow = "VISUAL ARCHIVE",
                    title = "Photo Galleries",
                    subtitle = "Album samples, wedding stories, modeling & party highlights.",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    onClick = { showAddPhotoDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    color = DeepGoldContainer,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("gallery_add_cloud_photo_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = stringResource(R.string.action_add_photo),
                            tint = LuminousGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelLarge,
                            color = LuminousGold
                        )
                    }
                }
            }
        }

        // Filter Chips across all required galleries
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StudioCatalog.GALLERY_FILTER_TABS) { tab ->
                    val isSelected = selectedFilter == tab
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectFilter(tab) },
                        label = {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier.testTag("gallery_filter_${tab.lowercase().replace(" ", "_")}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = VelvetSurface,
                            labelColor = WarmSilver
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = ChampagneGold.copy(alpha = 0.35f)
                        )
                    )
                }
            }
        }

        // Cloud Sync Status Banner
        item {
            when (cloudGalleryState) {
                is UiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = ChampagneGold
                        )
                        Text(
                            text = "Syncing cloud portfolio items…",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSilver
                        )
                    }
                }
                is UiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = cloudGalleryState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${combinedPhotos.size} curated & cloud visuals",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSilver
                            )
                        }
                        if (cloudGalleryState.data.isNotEmpty()) {
                            Text(
                                text = "${cloudGalleryState.data.size} cloud synced",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminousGold
                            )
                        }
                    }
                }
            }
        }

        if (combinedPhotos.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VelvetSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Collections,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No photos in $selectedFilter yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Add custom studio cloud photos or browse all galleries.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSilver
                        )
                        GoldOutlinedButton(
                            text = "Show All Photos",
                            onClick = { onSelectFilter("All") },
                            tag = "gallery_reset_filter_button"
                        )
                    }
                }
            }
        } else {
            // Editorial 2-column gallery showcase with hero first item
            val heroPhoto = combinedPhotos.first()
            val remainingPhotos = combinedPhotos.drop(1)

            item(key = "hero_${heroPhoto.id}") {
                GalleryFeatureCard(
                    photo = heroPhoto,
                    onClick = { selectedPhoto = heroPhoto },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            items(remainingPhotos.chunked(2)) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { photo ->
                        GalleryGridCard(
                            photo = photo,
                            onClick = { selectedPhoto = photo },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    selectedPhoto?.let { photo ->
        FullScreenPhotoDialog(
            photo = photo,
            onDismiss = { selectedPhoto = null },
            onBookStyle = onBookCategory,
            onDeleteCloudPhoto = if (photo.cloudDocId != null) onDeleteCloudPhoto else null
        )
    }

    if (showAddPhotoDialog) {
        AddCloudPhotoDialog(
            onDismiss = { showAddPhotoDialog = false },
            onSave = { title, category, url, caption, onDone ->
                onAddCloudPhoto(title, category, url, caption) { ok, err ->
                    onDone(ok, err)
                    if (ok) showAddPhotoDialog = false
                }
            }
        )
    }
}

@Composable
private fun GalleryFeatureCard(
    photo: ShowcasePhoto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = VelvetSurface,
        border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .testTag("gallery_feature_${photo.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (photo.remoteUrl != null) {
                AsyncImage(
                    model = photo.remoteUrl,
                    contentDescription = photo.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (photo.imageRes != null) {
                Image(
                    painter = painterResource(id = photo.imageRes),
                    contentDescription = photo.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.88f))
                        )
                    )
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ObsidianBlack.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
            ) {
                Text(
                    text = if (photo.cloudDocId != null) "${photo.category.uppercase()} · CLOUD" else photo.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = LuminousGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = photo.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = photo.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GalleryGridCard(
    photo: ShowcasePhoto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = VelvetSurface,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.3f)),
        modifier = modifier
            .aspectRatio(0.84f)
            .testTag("gallery_card_${photo.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (photo.remoteUrl != null) {
                AsyncImage(
                    model = photo.remoteUrl,
                    contentDescription = photo.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (photo.imageRes != null) {
                Image(
                    painter = painterResource(id = photo.imageRes),
                    contentDescription = photo.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.88f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = photo.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
                Text(
                    text = photo.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCloudPhotoDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, (Boolean, String?) -> Unit) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(StudioCatalog.CLOUD_GALLERY_CATEGORIES.first()) }
    var imageUrl by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = LuminousGold,
        cursorColor = ChampagneGold
    )

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = VelvetSurface,
        title = {
            Text(
                text = "Add Cloud Gallery Photo",
                style = MaterialTheme.typography.headlineSmall,
                color = LuminousGold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Save a studio sample image URL to Firebase Firestore for instant gallery updates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSilver
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Photo Title") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cloud_photo_title_input")
                )
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it; errorMsg = null },
                    label = { Text("Image URL (https://...)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cloud_photo_url_input")
                )
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Caption (Optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSilver
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioCatalog.CLOUD_GALLERY_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = ElevatedCard,
                                labelColor = WarmSilver
                            )
                        )
                    }
                }
                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = if (isSaving) "Saving…" else "Save Photo",
                enabled = !isSaving,
                onClick = {
                    isSaving = true
                    errorMsg = null
                    onSave(title, category, imageUrl, caption) { ok, err ->
                        isSaving = false
                        if (!ok) errorMsg = err
                    }
                },
                tag = "cloud_photo_save_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Cancel", color = WarmSilver)
            }
        }
    )
}
