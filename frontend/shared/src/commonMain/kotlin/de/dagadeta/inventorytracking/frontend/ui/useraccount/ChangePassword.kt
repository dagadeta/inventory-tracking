package de.dagadeta.inventorytracking.frontend.ui.useraccount

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction.Companion.Done
import androidx.compose.ui.text.input.ImeAction.Companion.Next
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val changePasswordHeaderTag = "change-password"
const val currentPasswordTag = "current-password"
const val newPasswordTag = "new-password"
const val newPasswordRepeatedTag = "new-password-repeated"
const val cancelButtonTag = "cancel"
const val submitButtonTag = "submit"

@Composable
fun ChangePassword(
    onCancelClick: () -> Unit,
    onSubmitClick: (currentPassword: String, newPassword: String) -> Unit,
    modifier: Modifier = Modifier,
) {
  val currentPassword = rememberTextFieldState()
  val newPassword = rememberTextFieldState()
  val newPasswordRepeated = rememberTextFieldState()
  val submitEnabled = newPassword.text.appliesToRules(newPasswordRepeated.text)

  Column(modifier = modifier) {
    Text(
        text = "Change Password",
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.testTag(changePasswordHeaderTag),
    )
    PasswordTextField(
        state = currentPassword,
        labelText = "Current Password",
        keyboardImeAction = Next,
        modifier = Modifier.fillMaxWidth().testTag(currentPasswordTag),
    )
    Spacer(modifier = Modifier.height(10.dp))
    PasswordTextField(
        state = newPassword,
        labelText = "New Password",
        keyboardImeAction = Next,
        modifier = Modifier.fillMaxWidth().testTag(newPasswordTag),
    )
    Spacer(modifier = Modifier.height(10.dp))
    PasswordTextField(
        state = newPasswordRepeated,
        labelText = "Repeat New Password",
        keyboardImeAction = Done,
        onKeyboardAction = {
          if (submitEnabled)
              onSubmitClick(currentPassword.text.toString(), newPassword.text.toString())
        },
        modifier = Modifier.fillMaxWidth().testTag(newPasswordRepeatedTag),
    )
    Spacer(modifier = Modifier.height(16.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
    ) {
      Button(
          onClick = { onCancelClick() },
          modifier = Modifier.testTag(cancelButtonTag),
      ) {
        Text("Cancel")
      }
      Spacer(Modifier.width(8.dp))
      Button(
          onClick = { onSubmitClick(currentPassword.text.toString(), newPassword.text.toString()) },
          modifier = Modifier.testTag(submitButtonTag),
          enabled = submitEnabled,
      ) {
        Text("Submit")
      }
    }
  }
}

private fun CharSequence.appliesToRules(repeated: CharSequence) = isNotBlank() && this == repeated
