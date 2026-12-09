package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.DeepSpaceCard
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/** Full-screen activation gate — nothing else is reachable until license is valid. */
@Composable
fun ActivationScreen(
  isLoading: Boolean,
  errorMessage: String?,
  deviceId: String,
  onActivate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var keyInput by remember { mutableStateOf("") }
  val focusManager = LocalFocusManager.current

  Box(
    modifier = modifier.fillMaxSize().background(DeepSpaceBg),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Default.Lock,
        contentDescription = null,
        tint = NeonGreen,
        modifier = Modifier.size(56.dp),
      )

      Spacer(Modifier.height(16.dp))

      Text(
        text = "Activation Required",
        color = TextPrimary,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
      )

      Spacer(Modifier.height(8.dp))

      Text(
        text = "Enter your license key to unlock the app.\nThis key will be bound to this device.",
        color = TextSecondary,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        lineHeight = 20.sp,
      )

      Spacer(Modifier.height(32.dp))

      OutlinedTextField(
        value = keyInput,
        onValueChange = { keyInput = it.uppercase() },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        enabled = !isLoading,
        placeholder = {
          Text("XXXX-XXXX-XXXX-XXXX", color = TextSecondary.copy(alpha = 0.6f))
        },
        leadingIcon = {
          Icon(Icons.Default.VpnKey, contentDescription = null, tint = NeonGreen)
        },
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            imeAction = ImeAction.Done,
          ),
        keyboardActions =
          KeyboardActions(
            onDone = {
              focusManager.clearFocus()
              if (keyInput.isNotBlank() && !isLoading) onActivate(keyInput)
            },
          ),
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonGreen,
            unfocusedBorderColor = Color(0xFF2A3441),
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = NeonGreen,
            focusedContainerColor = DeepSpaceCard,
            unfocusedContainerColor = DeepSpaceCard,
          ),
      )

      if (!errorMessage.isNullOrBlank()) {
        Spacer(Modifier.height(12.dp))
        Text(
          text = errorMessage,
          color = NeonRed,
          fontSize = 13.sp,
          textAlign = TextAlign.Center,
        )
      }

      Spacer(Modifier.height(24.dp))

      Button(
        onClick = {
          focusManager.clearFocus()
          onActivate(keyInput)
        },
        enabled = !isLoading && keyInput.isNotBlank(),
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = NeonGreen,
            contentColor = Color(0xFF0B0F14),
            disabledContainerColor = NeonGreen.copy(alpha = 0.35f),
            disabledContentColor = Color(0xFF0B0F14).copy(alpha = 0.5f),
          ),
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = Color(0xFF0B0F14),
            strokeWidth = 2.dp,
          )
        } else {
          Text(text = "Activate", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
      }

      Spacer(Modifier.height(28.dp))

      Text(text = "Device ID", color = TextSecondary.copy(alpha = 0.7f), fontSize = 11.sp)
      Text(
        text = deviceId,
        color = TextSecondary.copy(alpha = 0.5f),
        fontSize = 11.sp,
        fontFamily = MaterialTheme.typography.bodySmall.fontFamily,
      )
    }
  }
}
