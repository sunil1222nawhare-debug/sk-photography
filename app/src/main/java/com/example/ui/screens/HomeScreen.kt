package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.PhotoAlbum
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PhotographyService
import com.example.data.ShowcasePhoto
import com.example.data.StudioCatalog
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.QuickContactStrip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkLogoBadge
import com.example.ui.components.dialStudioPhone
import com.example.ui.components.openWhatsAppEnquiry
import com.example.ui.components.sendStudioEmail
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmSilver

@Composable
fun HomeScreen(
    onOpenServices: () -> Unit,
    onOpenGalleryWithFilter: (String) -> Unit,
    onBookService: (String, Int) -> Unit,
    onOpenContact: () -> Unit
) {
    val context = LocalContext.current
    var previewPhoto by remember { mutableStateOf<ShowcasePhoto?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. Full-Bleed Editorial Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_wedding_hero_1796285324339),
                    contentDescription = "SK Photography signature luxury wedding portrait",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.62f),
                                    ObsidianBlack.copy(alpha = 0.28f),
                                    ObsidianBlack.copy(alpha = 0.85f),
                                    ObsidianBlack
                                )
                            )
                        )
                )

                // Top studio header bar with SK Logo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SkLogoBadge(size = 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.brand_wordmark),
                                style = MaterialTheme.typography.titleMedium,
                                color = LuminousGold,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "BY ${StudioCatalog.OWNER_NAME.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSilver,
                                letterSpacing = 1.2.sp
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenContact,
                        shape = RoundedCornerShape(20.dp),
                        color = ObsidianBlack.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("home_studio_badge")
                    ) {
                        Text(
                            text = "STUDIO INFO",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuminousGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Bottom hero typography & CTAs
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DeepGoldContainer.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = LuminousGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LUXURY PHOTOGRAPHY & FINE ART ALBUMS",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminousGold
                            )
                        }
                    }

                    Text(
                        text = "Timeless Stories.\nCrafted in Gold & Light.",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "NT & Karizma Albums, Royal Weddings, Pre-Wedding Films, Fashion Modeling & Editorial Portfolios.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSilver
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GoldPrimaryButton(
                            text = "Book a Shoot",
                            icon = Icons.Rounded.CalendarMonth,
                            onClick = { onBookService("Wedding Photography", 0) },
                            modifier = Modifier.weight(1f),
                            tag = "home_book_shoot_button"
                        )
                        GoldOutlinedButton(
                            text = "Explore Gallery",
                            icon = Icons.Rounded.Collections,
                            onClick = { onOpenGalleryWithFilter("All") },
                            modifier = Modifier.weight(1f),
                            tag = "home_explore_gallery_button"
                        )
                    }
                }
            }
        }

        // 2. Direct One-Tap Studio Contact Bar (WhatsApp / Call / Email)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickContactStrip(
                    onWhatsAppClick = {
                        openWhatsAppEnquiry(
                            context,
                            "Hello Sunil Nawhare (SK Photography), I would like to enquire about your photography & album services."
                        )
                    },
                    onCallClick = { dialStudioPhone(context) },
                    onEmailClick = {
                        sendStudioEmail(
                            context,
                            "Photography Enquiry - SK Photography",
                            "Hello Sunil,\n\nI would like to enquire about photography services / album printing.\n"
                        )
                    }
                )
            }
        }

        // 3. Prominent Album Sheet Pricing Highlight Card (₹600 / sheet)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("home_album_price_card"),
                shape = RoundedCornerShape(20.dp),
                color = VelvetSurface,
                border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    DeepGoldContainer.copy(alpha = 0.72f),
                                    VelvetSurface,
                                    ElevatedCard
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoAlbum,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "SIGNATURE ALBUM PRICE LIST",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold,
                                        letterSpacing = 1.6.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Album Sheet Design & Printing",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "NT Non-Tearable & Karizma Velvet Panoramic Sheets",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmSilver
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ChampagneGold,
                                modifier = Modifier.padding(start = 10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(R.string.album_price_rate),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = ObsidianBlack,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.album_price_unit).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ObsidianBlack,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        GoldHairlineDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GoldPrimaryButton(
                                text = "Order Album Sheets",
                                icon = Icons.Rounded.Book,
                                onClick = { onBookService("Album Design & Printing", 30) },
                                modifier = Modifier.weight(1f),
                                tag = "home_order_album_button"
                            )
                            GoldOutlinedButton(
                                text = "View Price List",
                                onClick = onOpenServices,
                                modifier = Modifier.weight(1f),
                                tag = "home_view_pricelist_button"
                            )
                        }
                    }
                }
            }
        }

        // 4. Signature Services Horizontal Showcase (All 8 Services)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    SectionHeader(
                        eyebrow = "8 Curated Specialties",
                        title = "Photography Services",
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = onOpenServices,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Transparent,
                        modifier = Modifier.testTag("home_see_all_services")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View All",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(StudioCatalog.services, key = { it.id }) { service ->
                        FeaturedServiceCard(
                            service = service,
                            onViewGallery = { onOpenGalleryWithFilter(service.galleryCategory) },
                            onBookNow = {
                                val defaultSheets = if (service.title.contains("Album")) 30 else 0
                                onBookService(service.title, defaultSheets)
                            }
                        )
                    }
                }
            }
        }

        // 5. Curated Studio Portfolio Highlights
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionHeader(
                    eyebrow = "Curated Visuals",
                    title = "Studio Portfolio",
                    subtitle = "Tap any photograph to inspect full-screen craftsmanship."
                )

                val featuredPhotos = StudioCatalog.curatedShowcasePhotos.take(4)
                featuredPhotos.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { photo ->
                            HomeGalleryTile(
                                photo = photo,
                                onClick = { previewPhoto = photo },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                GoldOutlinedButton(
                    text = "Open Full Studio Gallery",
                    icon = Icons.Rounded.Collections,
                    onClick = { onOpenGalleryWithFilter("All") },
                    modifier = Modifier.fillMaxWidth(),
                    tag = "home_full_gallery_button"
                )
            }
        }
    }

    previewPhoto?.let { selected ->
        FullScreenPhotoDialog(
            photo = selected,
            onDismiss = { previewPhoto = null },
            onBookStyle = { category -> onBookService(category, 0) }
        )
    }
}

@Composable
private fun FeaturedServiceCard(
    service: PhotographyService,
    onViewGallery: () -> Unit,
    onBookNow: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VelvetSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .width(268.dp)
            .testTag("home_service_card_${service.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clickable(onClick = onViewGallery)
            ) {
                Image(
                    painter = painterResource(id = service.imageRes),
                    contentDescription = service.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.78f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianBlack.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = service.priceNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminousGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                )
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = service.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldOutlinedButton(
                        text = "Gallery",
                        onClick = onViewGallery,
                        modifier = Modifier.weight(1f),
                        tag = "home_service_gallery_${service.id}"
                    )
                    GoldPrimaryButton(
                        text = "Book",
                        onClick = onBookNow,
                        modifier = Modifier.weight(1f),
                        tag = "home_service_book_${service.id}"
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeGalleryTile(
    photo: ShowcasePhoto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = VelvetSurface,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
        modifier = modifier
            .aspectRatio(0.88f)
            .testTag("home_gallery_tile_${photo.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (photo.imageRes != null) {
                Image(
                    painter = painterResource(id = photo.imageRes),
                    contentDescription = photo.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.85f))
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
