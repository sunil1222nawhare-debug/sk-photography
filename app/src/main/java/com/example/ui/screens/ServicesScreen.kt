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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.PhotoAlbum
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PhotographyService
import com.example.data.StudioCatalog
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatInr
import com.example.ui.components.openWhatsAppEnquiry
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WhatsAppEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServicesScreen(
    calculatorSheets: Int,
    onUpdateCalculatorSheets: (Int) -> Unit,
    onViewServiceGallery: (String) -> Unit,
    onBookService: (String, Int) -> Unit
) {
    val context = LocalContext.current
    val estimatedTotal = calculatorSheets * StudioCatalog.ALBUM_SHEET_PRICE_INR

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("services_screen_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Header
        item {
            SectionHeader(
                eyebrow = "SK PHOTOGRAPHY ATELIER",
                title = "Services & Price List",
                subtitle = "Bespoke photography coverage & archival album design crafted with luxury precision."
            )
        }

        // Dedicated Prominent Album Sheet Price List Section (₹600 per sheet)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = VelvetSurface,
                border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.75f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("album_price_list_section")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DeepGoldContainer.copy(alpha = 0.8f),
                                    VelvetSurface
                                )
                            )
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoAlbum,
                                contentDescription = null,
                                tint = LuminousGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ALBUM SHEET PRICE LIST",
                                style = MaterialTheme.typography.labelLarge,
                                color = LuminousGold,
                                letterSpacing = 1.6.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ChampagneGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "NT & KARIZMA",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminousGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Album Sheet Design & Printing",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Prominent ₹600 per sheet hero display
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianBlack.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "TRANSPARENT STUDIO RATE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmSilver
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = stringResource(R.string.album_price_rate),
                                        style = MaterialTheme.typography.displayLarge,
                                        color = LuminousGold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.album_price_unit),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                listOf(
                                    "Custom Design",
                                    "Pro Color Grading",
                                    "Archival Print"
                                ).forEach { item ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = item,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmSilver
                                        )
                                    }
                                }
                            }
                        }
                    }

                    GoldHairlineDivider()

                    // Interactive Sheet Cost Estimator
                    Text(
                        text = "Estimate Your Album Order",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = ElevatedCard,
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                            ) {
                                IconButton(
                                    onClick = { onUpdateCalculatorSheets(calculatorSheets - 5) },
                                    modifier = Modifier.testTag("sheet_decrement_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease sheets",
                                        tint = LuminousGold
                                    )
                                }
                            }
                            Text(
                                text = "$calculatorSheets Sheets",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            Surface(
                                shape = CircleShape,
                                color = ElevatedCard,
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                            ) {
                                IconButton(
                                    onClick = { onUpdateCalculatorSheets(calculatorSheets + 5) },
                                    modifier = Modifier.testTag("sheet_increment_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase sheets",
                                        tint = LuminousGold
                                    )
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "ESTIMATED TOTAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSilver
                            )
                            Text(
                                text = formatInr(estimatedTotal),
                                style = MaterialTheme.typography.headlineMedium,
                                color = LuminousGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(20, 30, 40, 50, 60).forEach { preset ->
                            FilterChip(
                                selected = calculatorSheets == preset,
                                onClick = { onUpdateCalculatorSheets(preset) },
                                label = { Text("$preset sheets") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = ElevatedCard,
                                    labelColor = WarmSilver
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = calculatorSheets == preset,
                                    borderColor = ChampagneGold.copy(alpha = 0.35f)
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GoldPrimaryButton(
                            text = "Enquire for $calculatorSheets Sheets",
                            icon = Icons.Rounded.CalendarMonth,
                            onClick = {
                                onBookService("Album Design & Printing", calculatorSheets)
                            },
                            modifier = Modifier.weight(1.3f),
                            tag = "album_price_enquire_button"
                        )
                        Surface(
                            onClick = {
                                openWhatsAppEnquiry(
                                    context,
                                    "Hello Sunil Nawhare (SK Photography), I want to order an album of $calculatorSheets sheets at ₹600/sheet (Estimated ${formatInr(estimatedTotal)}). Please share availability."
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = WhatsAppEmerald.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, WhatsAppEmerald.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(0.7f)
                                .height(48.dp)
                                .testTag("album_price_whatsapp_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "WhatsApp quote",
                                    tint = WhatsAppEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "WhatsApp",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WhatsAppEmerald
                                )
                            }
                        }
                    }
                }
            }
        }

        // All 8 Photography Service Sections
        item {
            SectionHeader(
                eyebrow = "COMPLETE STUDIO CATALOG",
                title = "All 8 Photography Services",
                subtitle = "Every service includes sample galleries and direct studio booking."
            )
        }

        itemsIndexed(StudioCatalog.services, key = { _, svc -> svc.id }) { index, service ->
            ServiceDetailCard(
                index = index + 1,
                service = service,
                onViewGallery = { onViewServiceGallery(service.galleryCategory) },
                onBookNow = {
                    val sheets = if (service.title.contains("Album", ignoreCase = true)) calculatorSheets else 0
                    onBookService(service.title, sheets)
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceDetailCard(
    index: Int,
    service: PhotographyService,
    onViewGallery: () -> Unit,
    onBookNow: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VelvetSurface,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("service_detail_card_${service.id}")
    ) {
        Column {
            // Large editorial photography banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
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
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    ObsidianBlack.copy(alpha = 0.9f)
                                )
                            )
                        )
                )

                // Service Number Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianBlack.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "0$index",
                        style = MaterialTheme.typography.labelMedium,
                        color = LuminousGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Price / Specialty Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DeepGoldContainer.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                ) {
                    Text(
                        text = service.priceNote,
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
                        text = service.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = service.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuminousGold
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSilver
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    service.highlights.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ElevatedCard,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GoldOutlinedButton(
                        text = stringResource(R.string.action_view_gallery),
                        icon = Icons.Rounded.Collections,
                        onClick = onViewGallery,
                        modifier = Modifier.weight(1f),
                        tag = "service_view_gallery_${service.id}"
                    )
                    GoldPrimaryButton(
                        text = stringResource(R.string.action_book_now),
                        icon = Icons.Rounded.CalendarMonth,
                        onClick = onBookNow,
                        modifier = Modifier.weight(1.15f),
                        tag = "service_book_now_${service.id}"
                    )
                }
            }
        }
    }
}
