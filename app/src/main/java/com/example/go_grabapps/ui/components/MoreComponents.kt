package com.example.go_grabapps.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.model.ClaimedVoucher
import com.example.go_grabapps.ui.theme.*

@Composable
fun StatusChip(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    hasDot: Boolean = false,
    dotColor: Color = contentColor
) {
    Box(
        modifier = modifier
            .clip(PillShape)
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (hasDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = contentColor
            )
        }
    }
}

@Composable
fun PriceText(
    price: Long,
    modifier: Modifier = Modifier,
    fontSize: Int = 16,
    color: Color = PriceBrown
) {
    val formatted = "Rp" + String.format("%,d", price).replace(',', '.')
    Text(
        text = formatted,
        modifier = modifier,
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize.sp,
        color = color
    )
}

@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 32.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Decrease button
        Box(
            modifier = Modifier
                .size(buttonSize)
                .clip(RoundedCornerShape(8.dp))
                .background(CardSurface)
                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                .clickable(onClick = onDecrease),
            contentAlignment = Alignment.Center
        ) {
            BiIcon(name = "dash-lg", size = 14.dp, tint = TextPrimary)
        }

        Text(
            text = quantity.toString(),
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        // Increase button
        Box(
            modifier = Modifier
                .size(buttonSize)
                .clip(RoundedCornerShape(8.dp))
                .background(PrimaryDark)
                .clickable(onClick = onIncrease),
            contentAlignment = Alignment.Center
        ) {
            BiIcon(name = "plus-lg", size = 14.dp, tint = CardSurface)
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextPrimary
        )

        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                modifier = Modifier.clickable(onClick = onActionClick),
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = PrimaryTeal
            )
        }
    }
}

@Composable
fun ProductImage(
    @DrawableRes imageResId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    shape: RoundedCornerShape = ProductImageShape
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(BorderColor.copy(alpha = 0.5f))
    ) {
        Image(
            painter = painterResource(id = imageResId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun VoucherQRDialog(
    voucher: ClaimedVoucher,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PrimaryDark,
        shape = CardShape,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BiIcon(name = "qr-code-scan", size = 20.dp, tint = PrimaryTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Voucher Ready!",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = CardSurface
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = voucher.reward.name,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = AccentSalmon
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Scannable QR Code Image
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .clip(CardShape)
                        .background(CardSurface)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = voucher.qrImageResId),
                        contentDescription = "Voucher QR Code",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Voucher Code Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PillShape)
                        .background(TealLight)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = voucher.voucherCode,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PrimaryTeal,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Show this QR code or voucher code to the barista at any President University counter to claim your reward.",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = CreamBackground,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${voucher.expiryDate} · PresUniv Counters",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = TanText
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = ButtonShape,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
            ) {
                Text(
                    text = "Done / Save Voucher",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = CardSurface
                )
            }
        }
    )
}
