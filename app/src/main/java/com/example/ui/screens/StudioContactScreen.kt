package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StudioCatalog
import com.example.data.StudioSetting
import com.example.data.UiState
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.QuickContactStrip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkLogoBadge
import com.example.ui.components.dialStudioPhone
import com.example.ui.components.openGoogleMaps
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
fun StudioContactScreen(
    signedInEmail: String?,
    studioLocationState: UiState<StudioSetting?>,
    onSaveStudioAddress: (String, String, String, String, (Boolean, String?) -> Unit) -> Unit,
    onSignOutClick: () -> Unit
) {
    val context = LocalContext.current
    var showEditAddressDialog by remember { mutableStateOf(false) }

    val activeSetting = (studioLocationState as? UiState.Success)?.data
    val displayAddress = activeSetting?.addressLine?.ifBlank { null } ?: StudioCatalog.DEFAULT_ADDRESS_LINE
    val displayCity = activeSetting?.city?.ifBlank { null } ?: StudioCatalog.DEFAULT_CITY
    val displayMapsQuery = activeSetting?.mapsQuery?.ifBlank { null } ?: StudioCatalog.DEFAULT_MAPS_QUERY
    val displayHours = activeSetting?.studioHours?.ifBlank { null } ?: StudioCatalog.DEFAULT_STUDIO_HOURS

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("studio_contact_screen_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Brand & About Us Header Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = VelvetSurface,
                border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(DeepGoldContainer.copy(alpha = 0.65f), VelvetSurface)
                            )
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SkLogoBadge(size = 86.dp)
                    Text(
                        text = stringResource(R.string.brand_wordmark),
                        style = MaterialTheme.typography.headlineLarge,
                        color = LuminousGold,
                        letterSpacing = 2.4.sp
                    )
                    Text(
                        text = "ABOUT OUR STUDIO",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Founded by Sunil Nawhare, SK Photography is a luxury visual storytelling and fine-art album atelier. From royal Indian weddings and romantic pre-wedding films to editorial modeling portfolios and archival NT & Karizma album printing at ₹600 per sheet, every frame is composed with timeless elegance.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSilver
                    )
                }
            }
        }

        // Owner & Contact Us Details Card
        item {
            SectionHeader(
                eyebrow = "CONTACT US",
                title = "Studio Owner & Desk",
                subtitle = "Reach Sunil Nawhare directly for bookings, album orders & shoots."
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VelvetSurface,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_details_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ContactInfoRow(
                        icon = Icons.Rounded.Person,
                        label = "OWNER & LEAD PHOTOGRAPHER",
                        value = StudioCatalog.OWNER_NAME
                    )
                    GoldHairlineDivider()
                    ContactInfoRow(
                        icon = Icons.Rounded.Call,
                        label = "MOBILE & WHATSAPP",
                        value = "+91 ${StudioCatalog.OWNER_MOBILE}"
                    )
                    GoldHairlineDivider()
                    ContactInfoRow(
                        icon = Icons.Rounded.Email,
                        label = "STUDIO EMAIL",
                        value = StudioCatalog.OWNER_EMAIL
                    )
                    GoldHairlineDivider()
                    ContactInfoRow(
                        icon = Icons.Rounded.Schedule,
                        label = "STUDIO HOURS",
                        value = displayHours
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    QuickContactStrip(
                        onWhatsAppClick = {
                            openWhatsAppEnquiry(
                                context,
                                "Hello Sunil Nawhare (SK Photography), I would like to connect regarding a photography shoot / album order."
                            )
                        },
                        onCallClick = { dialStudioPhone(context) },
                        onEmailClick = {
                            sendStudioEmail(
                                context,
                                "Studio Enquiry - SK Photography",
                                "Hello Sunil Nawhare,\n\nI would like to enquire about SK Photography services.\n"
                            )
                        }
                    )
                }
            }
        }

        // Google Maps Studio Location Section (Customizable by Owner)
        item {
            SectionHeader(
                eyebrow = "STUDIO LOCATION",
                title = "Find Us on Google Maps",
                subtitle = "Owner can add or update the studio address anytime."
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VelvetSurface,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_maps_card")
            ) {
                Column {
                    // Architectural dark-gold studio map preview header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .background(ObsidianBlack)
                            .drawBehind {
                                val step = 28.dp.toPx()
                                val lineColor = Color(0x22D4AF37)
                                var x = 0f
                                while (x < size.width) {
                                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                                    x += step
                                }
                                var y = 0f
                                while (y < size.height) {
                                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                                    y += step
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ChampagneGold,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = "SK Photography studio map pin",
                                        tint = ObsidianBlack,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VelvetSurface.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "SK PHOTOGRAPHY STUDIO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuminousGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = displayAddress,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = displayCity,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSilver
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GoldPrimaryButton(
                                text = stringResource(R.string.action_open_maps),
                                icon = Icons.Rounded.Map,
                                onClick = { openGoogleMaps(context, displayMapsQuery) },
                                modifier = Modifier.weight(1f),
                                tag = "open_google_maps_button"
                            )
                            GoldOutlinedButton(
                                text = "Edit Address",
                                icon = Icons.Rounded.EditLocationAlt,
                                onClick = { showEditAddressDialog = true },
                                modifier = Modifier.weight(1f),
                                tag = "edit_studio_address_button"
                            )
                        }
                    }
                }
            }
        }

        // Studio Craftsmanship Pillars (About Us highlights)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StudioPillarTile(
                    icon = Icons.Rounded.CameraAlt,
                    title = "8 Specialties",
                    subtitle = "Weddings, Albums, Modeling & Events",
                    modifier = Modifier.weight(1f)
                )
                StudioPillarTile(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "₹600 / Sheet",
                    subtitle = "NT & Karizma Design & Print",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Account & Sign Out Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedCard,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SIGNED IN ACCOUNT",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Text(
                            text = signedInEmail ?: "Google Account Active",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    TextButton(
                        onClick = onSignOutClick,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = LuminousGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_sign_out),
                            color = LuminousGold
                        )
                    }
                }
            }
        }
    }

    if (showEditAddressDialog) {
        EditStudioAddressDialog(
            initialAddress = activeSetting?.addressLine ?: "",
            initialCity = activeSetting?.city ?: "",
            initialMapsQuery = activeSetting?.mapsQuery ?: "",
            initialHours = activeSetting?.studioHours ?: StudioCatalog.DEFAULT_STUDIO_HOURS,
            onDismiss = { showEditAddressDialog = false },
            onSave = { addr, city, query, hours, onDone ->
                onSaveStudioAddress(addr, city, query, hours) { ok, err ->
                    onDone(ok, err)
                    if (ok) showEditAddressDialog = false
                }
            }
        )
    }
}

@Composable
private fun ContactInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = DeepGoldContainer,
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = LuminousGold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StudioPillarTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = VelvetSurface,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = LuminousGold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = WarmSilver
            )
        }
    }
}

@Composable
private fun EditStudioAddressDialog(
    initialAddress: String,
    initialCity: String,
    initialMapsQuery: String,
    initialHours: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, (Boolean, String?) -> Unit) -> Unit
) {
    var addressLine by remember { mutableStateOf(initialAddress) }
    var city by remember { mutableStateOf(initialCity) }
    var mapsQuery by remember { mutableStateOf(initialMapsQuery) }
    var studioHours by remember { mutableStateOf(initialHours) }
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
                text = stringResource(R.string.action_edit_address),
                style = MaterialTheme.typography.headlineSmall,
                color = LuminousGold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Save your studio address & Google Maps query in Firebase.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSilver
                )
                OutlinedTextField(
                    value = addressLine,
                    onValueChange = { addressLine = it; errorMsg = null },
                    label = { Text("Studio Street Address *") },
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_address_input")
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it; errorMsg = null },
                    label = { Text("City & State *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_city_input")
                )
                OutlinedTextField(
                    value = mapsQuery,
                    onValueChange = { mapsQuery = it },
                    label = { Text("Google Maps Search Query") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = studioHours,
                    onValueChange = { studioHours = it },
                    label = { Text("Studio Business Hours") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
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
                text = if (isSaving) "Saving…" else "Save Address",
                enabled = !isSaving,
                onClick = {
                    isSaving = true
                    errorMsg = null
                    onSave(addressLine, city, mapsQuery, studioHours) { ok, err ->
                        isSaving = false
                        if (!ok) errorMsg = err
                    }
                },
                tag = "save_studio_address_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Cancel", color = WarmSilver)
            }
        }
    )
}
