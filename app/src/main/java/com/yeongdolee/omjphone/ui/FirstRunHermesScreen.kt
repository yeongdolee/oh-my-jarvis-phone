package com.yeongdolee.omjphone.ui

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import com.yeongdolee.omjphone.R
import com.yeongdolee.omjphone.backend.*
import com.yeongdolee.omjphone.data.SettingsRepository
import com.yeongdolee.omjphone.ui.theme.*
import kotlinx.coroutines.*

@Composable
fun FirstRunHermesScreen(
    settings: SettingsRepository,
    onComplete: () -> Unit,
) {
    val context = LocalContext.current
    val backendRepository = remember(context.applicationContext) {
        BackendRepository.getInstance(context.applicationContext)
    }
    val scope = rememberCoroutineScope()

    var host by rememberSaveable { mutableStateOf("") }
    var port by rememberSaveable { mutableStateOf("8642") }
    var apiKey by rememberSaveable { mutableStateOf("") }
    var useTls by rememberSaveable { mutableStateOf(false) }
    var isTesting by remember { mutableStateOf(false) }
    var showProgress by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = OnboardingTextPrimary,
        unfocusedTextColor = OnboardingTextPrimary,
        focusedLabelColor = OnboardingGradientMid,
        unfocusedLabelColor = OnboardingTextSecondary,
        focusedBorderColor = OnboardingGradientMid,
        unfocusedBorderColor = OnboardingBorder,
        cursorColor = OnboardingGradientMid,
        focusedPlaceholderColor = OnboardingTextSecondary,
        unfocusedPlaceholderColor = OnboardingTextSecondary,
    )

    fun testConnection() {
        if (isTesting) return
        val hostValue = host.trim()
        val portValue = port.toIntOrNull()?.takeIf { it in 1..65535 }
        val keyValue = apiKey.trim()
        if (hostValue.isBlank() || portValue == null || keyValue.isBlank()) {
            statusMessage = context.getString(R.string.first_run_invalid_input)
            statusIsError = true
            return
        }

        val authority = if (hostValue.contains(':') && !hostValue.startsWith("[")) {
            "[$hostValue]"
        } else {
            hostValue
        }
        val scheme = if (useTls) "https" else "http"
        val config = AgentBackendConfig(
            displayName = context.getString(R.string.av_backend_hermes),
            type = BackendType.HERMES_API_SERVER,
            isPrimary = true,
            baseUrl = "$scheme://$authority:$portValue",
            apiKeyOrToken = keyValue,
            host = hostValue,
            port = portValue,
            useTls = useTls,
        )

        scope.launch {
            isTesting = true
            showProgress = false
            statusMessage = context.getString(R.string.av_connection_testing)
            statusIsError = false
            val progressJob = launch {
                delay(1_000)
                showProgress = true
            }
            try {
                val result = withContext(Dispatchers.IO) {
                    AgentClientFactory.create(config).testConnection()
                }
                statusMessage = result.message
                statusIsError = !result.ok || result.modelName == null
                if (result.ok && result.modelName != null) {
                    backendRepository.upsert(config.copy(modelName = result.modelName))
                    settings.hasCompletedSetup = true
                    Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                    onComplete()
                }
            } finally {
                progressJob.cancel()
                showProgress = false
                isTesting = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(OnboardingGradientStart, OnboardingGradientMid, OnboardingGradientEnd),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(OnboardingSurface)
                    .border(1.dp, OnboardingBorder, RoundedCornerShape(24.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.first_run_hermes_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnboardingTextPrimary,
                )
                Text(
                    text = stringResource(R.string.first_run_hermes_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnboardingTextSecondary,
                )

                OutlinedTextField(
                    value = host,
                    onValueChange = {
                        host = it
                        statusMessage = null
                        statusIsError = false
                    },
                    label = { Text(stringResource(R.string.first_run_host_label)) },
                    placeholder = { Text("10.0.2.2") },
                    enabled = !isTesting,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next,
                    ),
                )
                OutlinedTextField(
                    value = port,
                    onValueChange = {
                        port = it.filter(Char::isDigit)
                        statusMessage = null
                        statusIsError = false
                    },
                    label = { Text(stringResource(R.string.first_run_port_label)) },
                    enabled = !isTesting,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        statusMessage = null
                        statusIsError = false
                    },
                    label = { Text(stringResource(R.string.first_run_api_key_label)) },
                    enabled = !isTesting,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.backend_use_tls),
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnboardingTextPrimary,
                    )
                    Switch(
                        checked = useTls,
                        onCheckedChange = {
                            useTls = it
                            statusMessage = null
                            statusIsError = false
                        },
                        enabled = !isTesting,
                    )
                }

                Button(
                    onClick = ::testConnection,
                    enabled = !isTesting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OnboardingGradientMid,
                        contentColor = OnboardingSurface,
                    ),
                ) {
                    if (showProgress) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = OnboardingSurface,
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                    }
                    Text(stringResource(R.string.test_connection_button))
                }

                statusMessage?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (statusIsError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            OnboardingTextPrimary
                        },
                    )
                }
            }
        }
    }
}
