package de.dagadeta.inventorytracking.frontend.ui.useraccount

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode.Companion.System
import androidx.compose.foundation.text.input.TextObfuscationMode.Companion.Visible
import androidx.compose.material3.*
import androidx.compose.material3.TooltipAnchorPosition.Companion.Above
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType.Companion.Password
import androidx.compose.ui.text.input.KeyboardType.Companion.PasswordVisible
import inventory_tracking.frontend.shared.generated.resources.Res
import inventory_tracking.frontend.shared.generated.resources.visibility
import inventory_tracking.frontend.shared.generated.resources.visibility_off
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordTextField(
    state: TextFieldState,
    labelText: String,
    keyboardImeAction: ImeAction,
    onKeyboardAction: KeyboardActionHandler? = null,
    modifier: Modifier = Modifier,
) {
  var passwordHidden by rememberSaveable { mutableStateOf(true) }
  OutlinedSecureTextField(
      state = state,
      label = { Text(labelText) },
      keyboardOptions =
          KeyboardOptions(
              autoCorrectEnabled = false,
              keyboardType = if (passwordHidden) Password else PasswordVisible,
              imeAction = keyboardImeAction,
          ),
      textObfuscationMode = if (passwordHidden) System else Visible,
      onKeyboardAction = onKeyboardAction,
      trailingIcon = {
        val description = if (passwordHidden) "Show password" else "Hide password"
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(Above),
            tooltip = {
              PlainTooltip(
                  modifier =
                      Modifier.semantics {
                        liveRegion = LiveRegionMode.Assertive
                        paneTitle = description
                      },
              ) {
                Text(description)
              }
            },
            state = rememberTooltipState(),
        ) {
          IconButton(onClick = { passwordHidden = !passwordHidden }) {
            val visibilityIcon =
                if (passwordHidden) Res.drawable.visibility else Res.drawable.visibility_off
            Icon(painter = painterResource(visibilityIcon), contentDescription = description)
          }
        }
      },
      modifier = modifier,
  )
}
