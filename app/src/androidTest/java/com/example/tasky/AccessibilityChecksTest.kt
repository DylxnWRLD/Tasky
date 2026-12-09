package com.example.tasky

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.tasky.ui.auth.LoginScreen
import com.example.tasky.ui.auth.LoginState
import com.example.tasky.ui.auth.RegisterScreen
import com.example.tasky.ui.auth.RegisterState
import com.example.tasky.ui.theme.TaskyTheme
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckResult.AccessibilityCheckResultType
import com.google.android.apps.common.testing.accessibility.framework.integrations.espresso.AccessibilityValidator
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas automatizadas de accesibilidad con el Accessibility Test Framework (ATF)
 * de Android, el mismo motor que usa Accessibility Scanner.
 *
 * Ejecutar con:
 *   ./gradlew :app:connectedDebugAndroidTest
 *
 * Nota: las pruebas de pantallas reales usan un validador que también convierte en
 * fallo las advertencias (WARNING), para que el contraste insuficiente quede
 * registrado como evidencia y no pase desapercibido.
 */
@RunWith(AndroidJUnit4::class)
class AccessibilityChecksTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private fun validadorEstricto(): AccessibilityValidator =
        AccessibilityValidator()
            .setRunChecksFromRootView(true)
            .setThrowExceptionFor(AccessibilityCheckResultType.WARNING)

    /**
     * Ejemplo mínimo correcto: comprueba que el arnés funciona.
     * Un botón con texto tiene nombre accesible y tamaño suficiente, así que pasa.
     */
    @Test
    fun uiAccesibleBasica_pasaLasComprobaciones() {
        composeTestRule.setContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {},
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Publicar chamba")
                }
            }
        }

        composeTestRule.enableAccessibilityChecks()
        composeTestRule.onRoot().tryPerformAccessibilityChecks()
    }

    @Test
    fun loginScreen_revisaAccesibilidad() {
        composeTestRule.setContent {
            TaskyTheme {
                LoginScreen(
                    state = LoginState(),
                    onEmailChange = {},
                    onPasswordChange = {},
                    onLogin = {},
                    onNavigateToRegister = {},
                    onNavigateToForgotPassword = {}
                )
            }
        }

        composeTestRule.enableAccessibilityChecks(validadorEstricto())
        composeTestRule.onRoot().tryPerformAccessibilityChecks()
    }

    @Test
    fun loginScreenConError_revisaAccesibilidad() {
        composeTestRule.setContent {
            TaskyTheme {
                LoginScreen(
                    state = LoginState(
                        email = "usuario@tasky.com",
                        password = "1234",
                        error = "Credenciales incorrectas"
                    ),
                    onEmailChange = {},
                    onPasswordChange = {},
                    onLogin = {},
                    onNavigateToRegister = {},
                    onNavigateToForgotPassword = {}
                )
            }
        }

        composeTestRule.enableAccessibilityChecks(validadorEstricto())
        composeTestRule.onRoot().tryPerformAccessibilityChecks()
    }

    @Test
    fun registerScreen_revisaAccesibilidad() {
        composeTestRule.setContent {
            TaskyTheme {
                RegisterScreen(
                    state = RegisterState(),
                    onEmailChange = {},
                    onNameChange = {},
                    onPasswordChange = {},
                    onRoleChange = {},
                    onRegister = {},
                    onNavigateToLogin = {}
                )
            }
        }

        composeTestRule.enableAccessibilityChecks(validadorEstricto())
        composeTestRule.onRoot().tryPerformAccessibilityChecks()
    }
}
