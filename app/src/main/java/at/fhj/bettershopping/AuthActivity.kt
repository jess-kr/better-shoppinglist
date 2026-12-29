package at.fhj.bettershopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import at.fhj.bettershopping.ui.components.Header
import at.fhj.bettershopping.utility.AuthRepository
import at.fhj.bettershopping.utility.LoginScreen
import at.fhj.bettershopping.utility.SignUpScreen

@Composable
fun AuthScreen(
    authRepository: AuthRepository,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSignUp by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Header(title = stringResource(R.string.welcome))
        Spacer(modifier = modifier.padding(dimensionResource(R.dimen.general_padding)))
        if (isSignUp) {
            SignUpScreen(
                authRepository = authRepository,
                onSignUpSuccess = onAuthSuccess
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.general_padding)))

            TextButton(onClick = { isSignUp = false }) {
                Text(text = stringResource(R.string.switch_to_login))
            }
        } else {
            LoginScreen(
                authRepository = authRepository,
                onLoginSuccess = onAuthSuccess
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { isSignUp = true }) {
                Text(text = stringResource(R.string.switch_to_signup))
            }
        }
    }
}
