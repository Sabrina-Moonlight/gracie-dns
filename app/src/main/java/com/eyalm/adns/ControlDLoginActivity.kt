package com.eyalm.adns

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.eyalm.adns.data.Locales
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import com.eyalm.adns.ui.components.ExpressiveIcon
import com.eyalm.adns.ui.components.ResourceSettingRow
import com.eyalm.adns.ui.components.ToggleSettingRow
import com.eyalm.adns.ui.components.settings.EmptyStateCard
import com.eyalm.adns.ui.components.settings.ErrorStateCard
import com.eyalm.adns.ui.components.settings.SettingsSectionLabel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eyalm.adns.data.controld.ControlDEndpoint
import com.eyalm.adns.data.controld.ControlDFilter
import androidx.compose.material3.Switch
import com.eyalm.adns.data.provider.DnsProviderSelection
import com.eyalm.adns.data.provider.PrivateDnsHostname
import com.eyalm.adns.data.provider.SavedCustomDnsStore
import com.eyalm.adns.viewmodel.SettingsViewModel
import androidx.compose.runtime.collectAsState
import com.eyalm.adns.ui.components.ActionSettingRow
import com.eyalm.adns.ui.components.SegmentPosition
import com.eyalm.adns.ui.components.segmentPosition
import com.eyalm.adns.ui.screens.settings.SettingsScreenScaffold
import com.eyalm.adns.data.controld.ControlDFailureKind
import com.eyalm.adns.data.controld.ControlDRepository
import com.eyalm.adns.data.controld.ControlDResult
import com.eyalm.adns.data.controld.ControlDTokenStore
import com.eyalm.adns.data.localization.AppLocaleRepository
import com.eyalm.adns.ui.theme.AdnsTheme
import kotlinx.coroutines.launch

/** Pantalla para iniciar sesión en ControlD pegando un token de API. */
class ControlDLoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Locales.sync(this, AppLocaleRepository(this).selectedTag())
        enableEdgeToEdge()
        setContent {
            AdnsTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ControlDLoginScreen(onBack = { finish() })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ControlDLoginScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { ControlDTokenStore.getInstance(context) }
    val scope = rememberCoroutineScope()
    var connected by remember { mutableStateOf(store.hasToken()) }
    var token by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<ControlDFailureKind?>(null) }
    val settingsViewModel: SettingsViewModel = viewModel()
    val currentSelection by settingsViewModel.selectedProvider.collectAsState()
    val endpoints = remember { mutableStateListOf<ControlDEndpoint>() }
    var endpointsLoading by remember { mutableStateOf(false) }
    var endpointsFailed by remember { mutableStateOf(false) }
    val profileFilters = remember { mutableStateMapOf<String, List<ControlDFilter>?>() }
    var editingProfile by remember { mutableStateOf<String?>(null) }
    var filterChangeFailed by remember { mutableStateOf(false) }

    var reloadKey by remember { mutableStateOf(0) }
    var tokenVisible by remember { mutableStateOf(false) }

    LaunchedEffect(connected, reloadKey) {
        if (!connected) return@LaunchedEffect
        endpointsLoading = true
        endpointsFailed = false
        val result = ControlDRepository(tokenProvider = { store.getToken() }).getEndpoints()
        endpointsLoading = false
        when (result) {
            is ControlDResult.Success -> {
                endpoints.clear()
                endpoints.addAll(result.value)
            }
            is ControlDResult.Failure -> endpointsFailed = true
        }
        endpoints.mapNotNull { it.profileId }.distinct().forEach { id ->
            profileFilters[id] = (ControlDRepository(tokenProvider = { store.getToken() })
                .getFilters(id) as? ControlDResult.Success)?.value
        }
    }

    SettingsScreenScaffold(
        onBack = onBack,
        title = stringResource(R.string.controld_title),
        description = stringResource(
            if (connected) R.string.controld_endpoints_help else R.string.controld_token_help
        ),
    ) {
        if (connected) {
            if (endpointsLoading) {
                item(key = "cd_loading") {
                    LinearWavyProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    )
                }
            }
            if (endpointsFailed) {
                item(key = "cd_error") {
                    ErrorStateCard(
                        text = stringResource(R.string.controld_endpoints_error),
                        onRetry = { reloadKey++ },
                    )
                }
            }
            if (!endpointsLoading && !endpointsFailed && endpoints.isEmpty()) {
                item(key = "cd_empty") {
                    EmptyStateCard(text = stringResource(R.string.controld_endpoints_empty))
                }
            }
            if (endpoints.isNotEmpty()) {
                item(key = "cd_devices_label") {
                    SettingsSectionLabel(text = stringResource(R.string.controld_devices), topPadding = 0.dp)
                }
            }
            itemsIndexed(endpoints.toList(), key = { _, e -> "cd_ep_" + e.id }) { index, endpoint ->
                val host = endpoint.dotHost?.let { PrivateDnsHostname.parse(it)?.ascii }
                val selected = host != null &&
                    (currentSelection as? DnsProviderSelection.Custom)?.hostname == host
                val lines = listOfNotNull(
                    endpoint.profileName,
                    host ?: stringResource(R.string.controld_endpoint_no_host),
                ).joinToString("\n")
                ResourceSettingRow(
                    title = endpoint.name,
                    description = lines,
                    selected = selected,
                    enabled = host != null,
                    alignment = Alignment.CenterVertically,
                    position = segmentPosition(index, endpoints.size),
                    leading = { ExpressiveIcon(Icons.Default.Dns, selected = selected) },
                    onClick = {
                        host?.let {
                            SavedCustomDnsStore.add(context, it, endpoint.name)
                            settingsViewModel.setProvider(DnsProviderSelection.Custom(it))
                        }
                    },
                )
                Spacer(Modifier.height(4.dp))
            }

            val profiles = endpoints.mapNotNull { e -> e.profileId?.let { it to e.profileName } }
                .distinctBy { it.first }
            profiles.forEach { (pid, pname) ->
                val list = profileFilters[pid]
                if (!profileFilters.containsKey(pid)) return@forEach
                item(key = "cd_pf_head_$pid") {
                    SettingsSectionLabel(text = pname ?: pid)
                }
                val active = list?.filter { it.enabled }
                item(key = "cd_pf_sum_$pid") {
                    ResourceSettingRow(
                        title = when {
                            list == null -> stringResource(R.string.controld_filters_error)
                            active.isNullOrEmpty() -> stringResource(R.string.controld_filters_none)
                            else -> stringResource(R.string.controld_filters_active)
                        },
                        description = active?.takeIf { it.isNotEmpty() }
                            ?.joinToString(", ") { it.name },
                        alignment = Alignment.CenterVertically,
                        leading = { ExpressiveIcon(Icons.Default.FilterList) },
                        position = if (!list.isNullOrEmpty()) SegmentPosition.First else SegmentPosition.Single,
                    )
                    Spacer(Modifier.height(4.dp))
                }
                if (!list.isNullOrEmpty()) {
                    val editing = editingProfile == pid
                    item(key = "cd_pf_edit_$pid") {
                        ActionSettingRow(
                            title = stringResource(
                                if (editing) R.string.controld_filters_done else R.string.controld_filters_edit
                            ),
                            position = if (editing) SegmentPosition.Middle else SegmentPosition.Last,
                            onClick = {
                                editingProfile = if (editing) null else pid
                                filterChangeFailed = false
                            },
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    if (editing) {
                        if (filterChangeFailed) {
                            item(key = "cd_pf_err_$pid") {
                                Text(
                                    text = stringResource(R.string.controld_filter_change_error),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }
                        }
                        itemsIndexed(list, key = { _, f -> "cd_pf_${pid}_" + f.id }) { fi, filter ->
                            ToggleSettingRow(
                                title = filter.name,
                                checked = filter.enabled,
                                position = if (fi == list.size - 1) SegmentPosition.Last else SegmentPosition.Middle,
                                toggle = { checked, onChange ->
                                    Switch(checked = checked, onCheckedChange = onChange)
                                },
                                onCheckedChange = { wanted ->
                                    filterChangeFailed = false
                                    scope.launch {
                                        val result = ControlDRepository(
                                            tokenProvider = { store.getToken() }
                                        ).setFilterEnabled(pid, filter.id, wanted)
                                        if (result is ControlDResult.Success) {
                                            profileFilters[pid] = profileFilters[pid]?.map {
                                                if (it.id == filter.id) it.copy(enabled = wanted) else it
                                            }
                                        } else {
                                            filterChangeFailed = true
                                        }
                                    }
                                },
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }

            item(key = "cd_signout") {
                Column(modifier = Modifier.padding(top = 24.dp)) {
                    ActionSettingRow(
                        title = stringResource(R.string.controld_sign_out),
                        leading = { ExpressiveIcon(Icons.AutoMirrored.Filled.Logout) },
                        onClick = {
                            store.clear()
                            endpoints.clear()
                            profileFilters.clear()
                            editingProfile = null
                            connected = false
                        },
                    )
                }
            }
        } else {
            item(key = "cd_token") {
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it; error = null },
                    label = { Text(stringResource(R.string.controld_token_label)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { tokenVisible = !tokenVisible }) {
                            Icon(
                                imageVector = if (tokenVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = stringResource(
                                    if (tokenVisible) R.string.hide_password else R.string.show_password
                                ),
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (tokenVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = error != null,
                    supportingText = error?.let {
                        {
                            Text(
                                stringResource(
                                    when (it) {
                                        ControlDFailureKind.InvalidToken -> R.string.controld_error_invalid
                                        ControlDFailureKind.Forbidden -> R.string.controld_error_forbidden
                                        ControlDFailureKind.Network -> R.string.controld_error_network
                                        ControlDFailureKind.Server,
                                        ControlDFailureKind.BadResponse -> R.string.controld_error_other
                                    }
                                )
                            )
                        }
                    },
                    enabled = !loading,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (loading) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, bottom = 8.dp)
                    )
                } else {
                    Button(
                        onClick = {
                            val clean = token.trim()
                            if (clean.isEmpty() || loading) return@Button
                            loading = true
                            error = null
                            scope.launch {
                                val result = ControlDRepository(tokenProvider = { clean }).getAccount()
                                loading = false
                                when (result) {
                                    is ControlDResult.Success -> {
                                        store.saveToken(clean)
                                        token = ""
                                        connected = true
                                    }

                                    is ControlDResult.Failure -> error = result.kind
                                }
                            }
                        },
                        enabled = token.isNotBlank(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .height(48.dp),
                    ) {
                        Text(
                            stringResource(R.string.controld_check_and_save),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
