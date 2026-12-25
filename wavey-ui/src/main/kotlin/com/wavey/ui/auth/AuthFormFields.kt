package com.wavey.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun AuthHeader(isDark: Boolean, title: String, accent: String, detail: String) {
    val accentColor = WaveyPalette.accentLabel(isDark)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .width(20.dp)
                    .height(1.dp)
                    .background(accentColor),
            )
            Text(
                text = "DEIN WAVEY-KONTO",
                color = accentColor,
                style = WaveyTypography.mono(size = 12f, weight = FontWeight.Bold).copy(letterSpacing = 1.8.sp),
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = buildAnnotatedString {
                append("$title\n")
                withStyle(
                    SpanStyle(
                        color = accentColor,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Normal,
                        fontStyle = FontStyle.Italic,
                    ),
                ) { append(accent) }
            },
            color = WaveyPalette.primaryText(isDark),
            style = WaveyTypography.display(size = 40f, weight = FontWeight.SemiBold).copy(
                lineHeight = 42.sp,
                letterSpacing = (-1.2).sp,
            ),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = detail,
            color = WaveyPalette.secondaryText(isDark),
            style = WaveyTypography.body(size = 15f).copy(lineHeight = 23.sp),
        )
    }
}

@Composable
internal fun WaveyTextField(
    isDark: Boolean,
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    leadingIcon: ImageVector,
    errorText: String? = null,
    hintText: String? = null,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
) {
    val errorColor = if (isDark) WaveyPalette.voiceOrange else WaveyPalette.terracotta
    val secondary = WaveyPalette.secondaryText(isDark)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = WaveyPalette.primaryText(isDark),
            style = WaveyTypography.body(size = 14f, weight = FontWeight.SemiBold),
            modifier = Modifier.padding(bottom = 8.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = WaveyTypography.body(size = 15f),
            placeholder = { Text(text = placeholder, color = secondary, style = WaveyTypography.body(size = 15f)) },
            leadingIcon = {
                Icon(imageVector = leadingIcon, contentDescription = null, tint = secondary, modifier = Modifier.size(19.dp))
            },
            trailingIcon = if (isPassword && onTogglePasswordVisibility != null) {
                {
                    IconButton(onClick = onTogglePasswordVisibility) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (passwordVisible) "Passwort verbergen" else "Passwort anzeigen",
                            tint = secondary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            } else {
                null
            },
            singleLine = true,
            isError = errorText != null,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { onImeAction() }, onNext = { onImeAction() }),
            shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = WaveyPalette.cardSurface(isDark),
                unfocusedContainerColor = WaveyPalette.cardSurface(isDark),
                focusedBorderColor = WaveyPalette.accentLabel(isDark),
                unfocusedBorderColor = WaveyPalette.border(isDark),
                errorBorderColor = errorColor,
                focusedTextColor = WaveyPalette.primaryText(isDark),
                unfocusedTextColor = WaveyPalette.primaryText(isDark),
                cursorColor = WaveyPalette.accentLabel(isDark),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        val supporting = errorText ?: hintText
        if (supporting != null) {
            Text(
                text = supporting,
                color = if (errorText != null) errorColor else secondary,
                style = WaveyTypography.body(size = 13f),
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}
