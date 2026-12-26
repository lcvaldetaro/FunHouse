package com.gepetto.funhouse.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import club.gepetto.composeutils.GcTheme
import club.gepetto.composeutils.scaffold.GcAdaptiveScaffold
import club.gepetto.composeutils.sysBackgroundColor
import club.gepetto.composeutils.sysForegroundColor
import com.funhouse.feature.funhouseenginekotlin.net.DiscoveredHost
import com.funhouse.feature.funhouseenginekotlin.utils.defaultFunhouseGame
import com.funhouse.shared.common.generated.resources.*
import com.funhouse.shared.common.models.DEFAULT_GAME_PORT
import com.funhouse.shared.common.models.NetworkFailure
import com.funhouse.shared.common.utils.getGameIconResource
import com.gepetto.funhouse.intentprocessors.FunHouseAction
import com.gepetto.funhouse.intentprocessors.FunHouseState
import com.gepetto.funhouse.intentprocessors.LobbyError
import com.gepetto.funhouse.intentprocessors.LobbyStep
import com.gepetto.funhouse.ui.common.FunHouseTopBar
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiplayerLobbyContent(
    state: FunHouseState.MultiplayerLobby,
    onClickAction: (FunHouseAction) -> Unit,
    modifier: Modifier = Modifier
) {
    GcAdaptiveScaffold(
        modifier = modifier.fillMaxSize(),
        customNav = NavigationSuiteType.None,
        gcNavButtons = persistentListOf(),
        foregroundColor = sysForegroundColor(),
        backgroundColor = sysBackgroundColor(),
        topBar = {
            FunHouseTopBar(
                label = state.game.title,
                hasBackArrow = true,
                backgroundColor = sysBackgroundColor(),
                foregroundColor = sysForegroundColor(),
                onClickAction = onClickAction
            )
        }
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (state.step) {
                LobbyStep.CHOOSE -> LobbyChooseCard(
                    state = state,
                    onClickAction = onClickAction
                )
                LobbyStep.JOIN -> LobbyJoinCard(
                    state = state,
                    onClickAction = onClickAction
                )
            }
        }
    }
}

@Composable
fun LobbyChooseCard(
    state: FunHouseState.MultiplayerLobby,
    onClickAction: (FunHouseAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val fg = sysForegroundColor()
    val bg = sysBackgroundColor()
    // On short windows (phones in landscape) a smaller icon keeps both buttons visible without scrolling.
    val windowHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    val iconSize = if (windowHeight < 480.dp) 72.dp else 144.dp

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = bg,
            contentColor = fg
        ),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.error != null) {
                LobbyErrorBanner(
                    error = state.error,
                    canHost = state.canHost,
                    showJoinActions = false,
                    onClickAction = onClickAction
                )
            }

            Image(
                painter = painterResource(getGameIconResource(state.game.nickName)),
                contentDescription = state.game.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(iconSize)
                    .clip(RoundedCornerShape(16.dp))
            )

            Text(
                text = stringResource(Res.string.mp_lobby_question),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = { onClickAction(FunHouseAction.MpHostChosen) },
                    enabled = state.canHost,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(Res.string.mp_host_button))
                }
                Text(
                    text = if (state.canHost) {
                        stringResource(Res.string.mp_host_desc)
                    } else {
                        stringResource(Res.string.mp_host_web_unavailable)
                    },
                    fontSize = 13.sp,
                    color = fg.copy(alpha = 0.8f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = { onClickAction(FunHouseAction.MpJoinChosen) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(Res.string.mp_join_button))
                }
                Text(
                    text = stringResource(Res.string.mp_join_desc),
                    fontSize = 13.sp,
                    color = fg.copy(alpha = 0.8f)
                )
            }

            Text(
                text = stringResource(Res.string.mp_hint_same_network),
                fontSize = 13.sp,
                color = fg.copy(alpha = 0.75f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LobbyJoinCard(
    state: FunHouseState.MultiplayerLobby,
    onClickAction: (FunHouseAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val fg = sysForegroundColor()
    val bg = sysBackgroundColor()
    val isNative = state.canHost

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = bg,
            contentColor = fg
        ),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.error != null) {
                LobbyErrorBanner(
                    error = state.error,
                    canHost = state.canHost,
                    showJoinActions = true,
                    onClickAction = onClickAction
                )
            }

            if (isNative) {
                if (state.searching) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = stringResource(Res.string.mp_join_searching),
                            fontSize = 15.sp,
                            color = fg
                        )
                    }
                }

                if (state.hosts.isNotEmpty()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        state.hosts.forEachIndexed { index, host ->
                            if (index > 0) {
                                HorizontalDivider(color = fg.copy(alpha = 0.15f))
                            }
                            DiscoveredHostRow(
                                host = host,
                                onClick = { onClickAction(FunHouseAction.MpHostPicked(host)) }
                            )
                        }
                    }
                } else if (!state.searching) {
                    Text(
                        text = stringResource(Res.string.mp_join_none_found),
                        fontSize = 15.sp,
                        color = fg.copy(alpha = 0.85f)
                    )
                }

                if (!state.searching || !state.manualEntryOpen) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!state.searching) {
                            OutlinedButton(
                                onClick = { onClickAction(FunHouseAction.MpSearchAgain) }
                            ) {
                                Text(text = stringResource(Res.string.mp_join_search_again))
                            }
                        }
                        if (!state.manualEntryOpen) {
                            OutlinedButton(
                                onClick = { onClickAction(FunHouseAction.MpManualEntryOpened) }
                            ) {
                                Text(text = stringResource(Res.string.mp_join_enter_address))
                            }
                        }
                    }
                }
            }

            if (state.manualEntryOpen || !isNative) {
                if (isNative) {
                    HorizontalDivider(color = fg.copy(alpha = 0.15f))
                }
                ManualAddressSection(
                    manualAddress = state.manualAddress,
                    manualPort = state.manualPort,
                    addressError = state.addressError,
                    portError = state.portError,
                    onConnect = { addr, port ->
                        onClickAction(FunHouseAction.MpManualConnect(addr, port))
                    }
                )
            }
        }
    }
}

@Composable
fun DiscoveredHostRow(
    host: DiscoveredHost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fg = sysForegroundColor()
    val handleText = host.hostHandle?.takeIf { it.isNotBlank() }
        ?: stringResource(Res.string.mp_join_unknown_host)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = handleText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg
            )
            Text(
                text = "${host.address}:${host.port}",
                fontSize = 14.sp,
                color = fg.copy(alpha = 0.8f)
            )
            if (!host.gameKnown) {
                Text(
                    text = stringResource(Res.string.mp_join_unknown_game),
                    fontSize = 12.sp,
                    color = fg.copy(alpha = 0.65f)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "›",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = fg.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun ManualAddressSection(
    manualAddress: String,
    manualPort: String,
    addressError: Boolean,
    portError: Boolean,
    onConnect: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val fg = sysForegroundColor()
    var address by rememberSaveable(manualAddress, manualPort) { mutableStateOf(manualAddress) }
    var port by rememberSaveable(manualAddress, manualPort) { mutableStateOf(manualPort) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = fg,
        unfocusedTextColor = fg,
        errorTextColor = fg,
        focusedLabelColor = fg,
        unfocusedLabelColor = fg.copy(alpha = 0.75f),
        cursorColor = fg
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text(stringResource(Res.string.mp_join_address_label)) },
            singleLine = true,
            isError = addressError,
            supportingText = if (addressError) {
                {
                    Text(
                        text = stringResource(Res.string.mp_invalid_address),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                autoCorrectEnabled = false,
                capitalization = KeyboardCapitalization.None,
                imeAction = ImeAction.Next
            ),
            colors = textFieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = port,
            onValueChange = { port = it },
            label = { Text(stringResource(Res.string.mp_join_port_label)) },
            singleLine = true,
            isError = portError,
            supportingText = if (portError) {
                {
                    Text(
                        text = stringResource(Res.string.mp_invalid_port),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { onConnect(address, port) }
            ),
            colors = textFieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(2.dp))

        Button(
            onClick = { onConnect(address, port) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(Res.string.mp_join_connect))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LobbyErrorBanner(
    error: LobbyError,
    canHost: Boolean,
    showJoinActions: Boolean,
    onClickAction: (FunHouseAction) -> Unit
) {
    val message = when (error.reason) {
        NetworkFailure.NO_WIFI -> stringResource(Res.string.mp_error_no_wifi)
        NetworkFailure.PORT_IN_USE -> stringResource(
            Res.string.mp_error_port_in_use,
            error.port ?: DEFAULT_GAME_PORT
        )
        NetworkFailure.SERVER_START_FAILED -> stringResource(
            Res.string.mp_error_server,
            error.detail
        )
        NetworkFailure.CONNECT_FAILED -> stringResource(
            Res.string.mp_error_connect,
            error.address.orEmpty(),
            error.port ?: DEFAULT_GAME_PORT
        )
        NetworkFailure.WRONG_GAME -> stringResource(
            Res.string.mp_error_wrong_game,
            error.address.orEmpty(),
            error.port ?: DEFAULT_GAME_PORT
        )
        NetworkFailure.REJECTED -> stringResource(
            Res.string.mp_error_rejected,
            error.detail
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        if (showJoinActions) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { onClickAction(FunHouseAction.MpRetry) }) {
                    Text(text = stringResource(Res.string.retry))
                }
                OutlinedButton(onClick = { onClickAction(FunHouseAction.MpManualEntryOpened) }) {
                    Text(text = stringResource(Res.string.mp_change_address))
                }
                if (canHost) {
                    OutlinedButton(onClick = { onClickAction(FunHouseAction.MpHostChosen) }) {
                        Text(text = stringResource(Res.string.mp_host_instead))
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun LobbyChoosePreview() {
    GcTheme {
        MultiplayerLobbyContent(
            state = FunHouseState.MultiplayerLobby(
                game = defaultFunhouseGame,
                step = LobbyStep.CHOOSE
            ),
            onClickAction = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun LobbyChooseWebPreview() {
    GcTheme {
        MultiplayerLobbyContent(
            state = FunHouseState.MultiplayerLobby(
                game = defaultFunhouseGame,
                step = LobbyStep.CHOOSE,
                canHost = false
            ),
            onClickAction = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun LobbyJoinSearchingWithHostsPreview() {
    GcTheme {
        MultiplayerLobbyContent(
            state = FunHouseState.MultiplayerLobby(
                game = defaultFunhouseGame,
                step = LobbyStep.JOIN,
                searching = true,
                hosts = listOf(
                    DiscoveredHost(
                        address = "192.168.1.23",
                        port = 8082,
                        hostHandle = "Luiz",
                        gameNickName = "funhouse",
                        gameKnown = true,
                        hostId = "a1b2c3d4"
                    ),
                    DiscoveredHost(
                        address = "192.168.1.45",
                        port = 8082,
                        hostHandle = null,
                        gameNickName = null,
                        gameKnown = false
                    )
                )
            ),
            onClickAction = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun LobbyJoinNoneFoundManualOpenPreview() {
    GcTheme {
        MultiplayerLobbyContent(
            state = FunHouseState.MultiplayerLobby(
                game = defaultFunhouseGame,
                step = LobbyStep.JOIN,
                searching = false,
                hosts = emptyList(),
                manualEntryOpen = true,
                manualAddress = "192.168.1.20",
                manualPort = "8082"
            ),
            onClickAction = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun LobbyJoinConnectFailedPreview() {
    GcTheme {
        MultiplayerLobbyContent(
            state = FunHouseState.MultiplayerLobby(
                game = defaultFunhouseGame,
                step = LobbyStep.JOIN,
                searching = false,
                manualEntryOpen = true,
                manualAddress = "192.168.1.99",
                manualPort = "8082",
                error = LobbyError(
                    reason = NetworkFailure.CONNECT_FAILED,
                    address = "192.168.1.99",
                    port = 8082
                )
            ),
            onClickAction = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun DiscoveredHostRowPreview() {
    GcTheme {
        Surface(color = sysBackgroundColor()) {
            DiscoveredHostRow(
                host = DiscoveredHost(
                    address = "192.168.1.23",
                    port = 8082,
                    hostHandle = "Luiz",
                    gameNickName = "funhouse",
                    gameKnown = true
                ),
                onClick = {}
            )
        }
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun ManualAddressSectionPreview() {
    GcTheme {
        Surface(color = sysBackgroundColor()) {
            ManualAddressSection(
                manualAddress = "192.168.1.999",
                manualPort = "99999",
                addressError = true,
                portError = true,
                onConnect = { _, _ -> }
            )
        }
    }
}
