package at.fhj.bettershopping.utility

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import at.fhj.bettershopping.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SignUpScreen(authRepository: AuthRepository, onSignUpSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var signUpError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.padding(dimensionResource(R.dimen.general_padding))
    ) {
        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.login_email_hint)) }
        )
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.login_password_hint)) },
            visualTransformation = PasswordVisualTransformation()
        )

        if (signUpError != null) {
            Text(text = signUpError!!, color = Color.Red)
        }
        Spacer(modifier = Modifier.padding(dimensionResource(R.dimen.general_padding)))

        Button(onClick = {
            CoroutineScope(Dispatchers.IO).launch {
                val success = authRepository.signUpWithEmail(email, password)
                withContext(Dispatchers.Main) {
                    if (success) onSignUpSuccess() else signUpError = "Sign-up failed"
                }
            }
        }) {
            Text(stringResource(R.string.signup_title))
        }
    }
}
