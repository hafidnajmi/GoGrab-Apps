package com.example.go_grabapps.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.model.ChatMessage
import com.example.go_grabapps.model.FAQItem
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
    viewModel: CartViewModel,
    onBackClick: () -> Unit
) {
    val faqs by viewModel.faqs.collectAsState()
    val context = LocalContext.current
    var showOutletHours by remember { mutableStateOf(false) }
    var showLiveChatSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Help & Support",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            // Live Chat Bottom Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderColor)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 12.dp)
                        .height(Dimens.ButtonHeight)
                        .clip(ButtonShape)
                        .background(PrimaryDark)
                        .clickable { showLiveChatSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiIcon(name = "chat-dots-fill", size = 18.dp, tint = CardSurface)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Start Live Chat",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = CardSurface
                        )
                    }
                }
            }
        },
        containerColor = CreamBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 16.dp)
        ) {
            Text(
                text = "Contact Support",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Contact Card 1: WhatsApp
            ContactCard(
                iconName = "whatsapp",
                title = "WhatsApp Student Care",
                subtitle = "Instant message with campus care team",
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("https://wa.me/6281298765432")
                    }
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Contact Card 2: Email Support
            ContactCard(
                iconName = "envelope-fill",
                title = "Email Support",
                subtitle = "support@gograbcoffee.com",
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:support@gograbcoffee.com")
                    }
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Contact Card 3: Outlets Hours Accordion
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, CardShape)
                    .clickable { showOutletHours = !showOutletHours }
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SageLight),
                                contentAlignment = Alignment.Center
                            ) {
                                BiIcon(name = "clock-fill", size = 18.dp, tint = PrimaryTeal)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Campus Outlets Hours",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Daily operating hours for all counters",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        val rotation by animateFloatAsState(if (showOutletHours) 180f else 0f, label = "rot")
                        BiIcon(name = "chevron-down", size = 16.dp, tint = TextSecondary, modifier = Modifier.rotate(rotation))
                    }

                    AnimatedVisibility(visible = showOutletHours) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            HorizontalDivider(color = BorderColor)
                            Spacer(modifier = Modifier.height(10.dp))

                            OutletHoursRow("PresUniv Student Center", "07:00 AM – 08:00 PM")
                            OutletHoursRow("PresUniv Building A Lobby", "07:30 AM – 06:00 PM")
                            OutletHoursRow("Jababeka Residence Counter", "08:00 AM – 09:00 PM")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // FAQ Section
            Text(
                text = "Frequently Asked Questions",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            faqs.forEach { faq ->
                FAQAccordionCard(
                    faq = faq,
                    onToggle = { viewModel.toggleFAQ(faq.id) }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        // Live Chat Bottom Sheet
        if (showLiveChatSheet) {
            ModalBottomSheet(
                onDismissRequest = { showLiveChatSheet = false },
                containerColor = PrimaryDark,
                shape = BottomSheetShape
            ) {
                LiveChatSheetContent(
                    viewModel = viewModel,
                    onClose = { showLiveChatSheet = false }
                )
            }
        }
    }
}

@Composable
private fun ContactCard(
    iconName: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardSurface)
            .border(1.dp, BorderColor, CardShape)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SageLight),
                    contentAlignment = Alignment.Center
                ) {
                    BiIcon(name = iconName, size = 18.dp, tint = PrimaryTeal)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = title,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            BiIcon(name = "chevron-right", size = 16.dp, tint = TextSecondary)
        }
    }
}

@Composable
private fun OutletHoursRow(outlet: String, hours: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = outlet,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            color = TextPrimary
        )
        Text(
            text = hours,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = PrimaryTeal
        )
    }
}

@Composable
private fun FAQAccordionCard(
    faq: FAQItem,
    onToggle: () -> Unit
) {
    val rotation by animateFloatAsState(if (faq.isExpanded) 180f else 0f, label = "faqRot")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardSurface)
            .border(1.dp, BorderColor, CardShape)
            .clickable(onClick = onToggle)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = faq.question,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                BiIcon(
                    name = "chevron-down",
                    size = 16.dp,
                    tint = TextSecondary,
                    modifier = Modifier.rotate(rotation)
                )
            }

            AnimatedVisibility(visible = faq.isExpanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = BorderColor)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = faq.answer,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveChatSheetContent(
    viewModel: CartViewModel,
    onClose: () -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(520.dp)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(PrimaryTeal),
                    contentAlignment = Alignment.Center
                ) {
                    BiIcon(name = "headset", size = 16.dp, tint = CardSurface)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Go-Grab Live Chat",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = CardSurface
                    )
                    Text(
                        text = "Barista & Student Care Team",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        color = AccentSalmon
                    )
                }
            }

            Text(
                text = "Close",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = TanText,
                modifier = Modifier.clickable(onClick = onClose)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = BorderColor)
        Spacer(modifier = Modifier.height(12.dp))

        // Message List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatMessageBubble(msg = msg)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input Field
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(PillShape)
                    .background(CreamBackground)
                    .border(1.dp, BorderColor, PillShape)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                BasicTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = TextPrimary
                    ),
                    decorationBox = { innerText ->
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Ask anything about your order or rewards...",
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                        innerText()
                    }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrimaryDark)
                    .clickable {
                        if (inputText.isNotBlank()) {
                            viewModel.sendChatMessage(inputText)
                            inputText = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                BiIcon(name = "send-fill", size = 16.dp, tint = CardSurface)
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(msg: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .clip(CardShape)
                .background(if (msg.isFromUser) PrimaryDark else TealLight)
                .padding(12.dp)
        ) {
            Text(
                text = msg.text,
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = if (msg.isFromUser) CardSurface else TextPrimary,
                lineHeight = 18.sp
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun HelpScreenPreview() {
    GoGrabTheme {
        HelpScreen(
            viewModel = CartViewModel(),
            onBackClick = {}
        )
    }
}
