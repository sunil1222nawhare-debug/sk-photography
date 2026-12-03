package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Enquiry
import com.example.data.EnquiryStatus
import com.example.data.StudioCatalog
import com.example.data.UiState
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatInr
import com.example.ui.components.openWhatsAppEnquiry
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusCancelled
import com.example.ui.theme.StatusConfirmed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WhatsAppEmerald
import com.example.viewmodel.BookingFormState
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingScreen(
    formState: BookingFormState,
    enquiriesState: UiState<List<Enquiry>>,
    onUpdateForm: ((BookingFormState) -> BookingFormState) -> Unit,
    onSubmitEnquiry: () -> Unit,
    onCancelEnquiry: (String) -> Unit
) {
    val context = LocalContext.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = LuminousGold,
        cursorColor = ChampagneGold
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("booking_screen_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "RESERVATIONS & ORDERS",
                title = "Booking & Enquiry",
                subtitle = "Book photography dates or order NT & Karizma album printing (₹600/sheet)."
            )
        }

        // Booking Form Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VelvetSurface,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Select Service",
                        style = MaterialTheme.typography.titleSmall,
                        color = LuminousGold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudioCatalog.services.forEach { service ->
                            val selected = formState.selectedService == service.title
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onUpdateForm { state ->
                                        state.copy(
                                            selectedService = service.title,
                                            includeAlbumSheets = state.includeAlbumSheets ||
                                                service.title.contains("Album", ignoreCase = true)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = service.shortTitle,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = ElevatedCard,
                                    labelColor = WarmSilver
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = ChampagneGold.copy(alpha = 0.3f)
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = formState.customerName,
                        onValueChange = { value -> onUpdateForm { it.copy(customerName = value) } },
                        label = { Text("Your Full Name *") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_name_input")
                    )

                    OutlinedTextField(
                        value = formState.phone,
                        onValueChange = { value -> onUpdateForm { it.copy(phone = value) } },
                        label = { Text("Mobile / WhatsApp Number *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_phone_input")
                    )

                    OutlinedTextField(
                        value = formState.email,
                        onValueChange = { value -> onUpdateForm { it.copy(email = value) } },
                        label = { Text("Email Address (Optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_email_input")
                    )

                    OutlinedTextField(
                        value = formState.eventDate,
                        onValueChange = { value -> onUpdateForm { it.copy(eventDate = value) } },
                        label = { Text("Preferred Event / Shoot Date (e.g. 18 Feb 2027)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_date_input")
                    )

                    // Album Sheet Add-on (₹600 / sheet)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepGoldContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Album Sheet Design & Print",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = LuminousGold
                                    )
                                    Text(
                                        text = "₹600 per sheet (NT / Karizma)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmSilver
                                    )
                                }
                                Switch(
                                    checked = formState.includeAlbumSheets,
                                    onCheckedChange = { checked ->
                                        onUpdateForm { it.copy(includeAlbumSheets = checked) }
                                    },
                                    modifier = Modifier.testTag("booking_album_toggle"),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ObsidianBlack,
                                        checkedTrackColor = ChampagneGold
                                    )
                                )
                            }

                            if (formState.includeAlbumSheets) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = CircleShape, color = ElevatedCard) {
                                            IconButton(
                                                onClick = {
                                                    onUpdateForm {
                                                        it.copy(albumSheets = (it.albumSheets - 5).coerceAtLeast(5))
                                                    }
                                                },
                                                modifier = Modifier.testTag("booking_sheets_minus")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Remove,
                                                    contentDescription = "Decrease album sheets",
                                                    tint = LuminousGold
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${formState.albumSheets} sheets",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                        Surface(shape = CircleShape, color = ElevatedCard) {
                                            IconButton(
                                                onClick = {
                                                    onUpdateForm {
                                                        it.copy(albumSheets = (it.albumSheets + 5).coerceAtMost(500))
                                                    }
                                                },
                                                modifier = Modifier.testTag("booking_sheets_plus")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "Increase album sheets",
                                                    tint = LuminousGold
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = formatInr(formState.estimatedAlbumTotalInr),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = LuminousGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = formState.message,
                        onValueChange = { value -> onUpdateForm { it.copy(message = value) } },
                        label = { Text("Event Venue, Requirements & Notes") },
                        minLines = 3,
                        maxLines = 5,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_message_input")
                    )

                    if (!formState.feedbackMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (formState.isError) {
                                MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                            } else {
                                StatusConfirmed.copy(alpha = 0.16f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (formState.isError) {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
                                } else {
                                    StatusConfirmed.copy(alpha = 0.55f)
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (formState.isError) Icons.Rounded.Cancel else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (formState.isError) MaterialTheme.colorScheme.error else StatusConfirmed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = formState.feedbackMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (formState.isError) MaterialTheme.colorScheme.error else StatusConfirmed
                                )
                            }
                        }
                    }

                    GoldPrimaryButton(
                        text = if (formState.isSubmitting) "Submitting Enquiry…" else stringResource(R.string.action_submit_enquiry),
                        icon = Icons.Rounded.CalendarMonth,
                        enabled = !formState.isSubmitting,
                        onClick = onSubmitEnquiry,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "booking_submit_button"
                    )

                    // Direct WhatsApp summary shortcut
                    Surface(
                        onClick = {
                            val summary = buildString {
                                append("Hello Sunil Nawhare (SK Photography),\n")
                                append("Service: ${formState.selectedService}\n")
                                if (formState.customerName.isNotBlank()) append("Name: ${formState.customerName}\n")
                                if (formState.phone.isNotBlank()) append("Phone: ${formState.phone}\n")
                                if (formState.eventDate.isNotBlank()) append("Date: ${formState.eventDate}\n")
                                if (formState.includeAlbumSheets) {
                                    append("Album Sheets: ${formState.albumSheets} (Est. ${formatInr(formState.estimatedAlbumTotalInr)} @ ₹600/sheet)\n")
                                }
                                if (formState.message.isNotBlank()) append("Notes: ${formState.message}")
                            }
                            openWhatsAppEnquiry(context, summary)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = WhatsAppEmerald.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, WhatsAppEmerald.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("booking_whatsapp_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                tint = WhatsAppEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Send Directly on WhatsApp (9359827107)",
                                style = MaterialTheme.typography.labelLarge,
                                color = WhatsAppEmerald
                            )
                        }
                    }
                }
            }
        }

        // Synced Cloud Enquiries Section
        item {
            SectionHeader(
                eyebrow = "CLOUD SYNCED HISTORY",
                title = "My Studio Enquiries",
                subtitle = "Real-time booking requests saved securely in Firebase."
            )
        }

        when (enquiriesState) {
            is UiState.Loading -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = ChampagneGold,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Loading your enquiries…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSilver
                        )
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = enquiriesState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                if (enquiriesState.data.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = VelvetSurface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventNote,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "No booking enquiries yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Submit the form above to reserve dates or order album sheets.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmSilver
                                )
                            }
                        }
                    }
                } else {
                    items(enquiriesState.data, key = { it.id }) { enquiry ->
                        EnquiryHistoryCard(
                            enquiry = enquiry,
                            onCancel = { onCancelEnquiry(enquiry.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnquiryHistoryCard(
    enquiry: Enquiry,
    onCancel: () -> Unit
) {
    val status = enquiry.resolvedStatus()
    val statusColor = when (status) {
        EnquiryStatus.PENDING -> StatusPending
        EnquiryStatus.CONFIRMED -> StatusConfirmed
        EnquiryStatus.CANCELLED -> StatusCancelled
    }
    val displayTs = enquiry.updatedAt ?: enquiry.createdAt ?: Timestamp.now()
    val formattedDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        .format(displayTs.toDate())

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = VelvetSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("enquiry_card_${enquiry.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = enquiry.serviceCategory,
                    style = MaterialTheme.typography.titleMedium,
                    color = LuminousGold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = status.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "${enquiry.customerName} · ${enquiry.phone}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (enquiry.eventDate.isNotBlank()) {
                Text(
                    text = "Event Date: ${enquiry.eventDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSilver
                )
            }

            if (enquiry.albumSheets > 0L) {
                Text(
                    text = "Album Order: ${enquiry.albumSheets} sheets · Est. ${formatInr(enquiry.estimatedAmountInr.toInt())}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Medium
                )
            }

            if (enquiry.message.isNotBlank()) {
                Text(
                    text = enquiry.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSilver
                )
            }

            GoldHairlineDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmSilver
                )
                if (status == EnquiryStatus.PENDING) {
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier.testTag("cancel_enquiry_${enquiry.id}")
                    ) {
                        Text(
                            text = "Cancel Enquiry",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusCancelled
                        )
                    }
                }
            }
        }
    }
}
