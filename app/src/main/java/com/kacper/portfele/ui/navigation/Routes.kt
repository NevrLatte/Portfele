package com.kacper.portfele.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object WalletListRoute

@Serializable
data class WalletFormRoute(val walletId: String? = null)

@Serializable
data class WalletDetailsRoute(val walletId: String)

@Serializable
data class EntryFormRoute(val walletId: String, val entryId: String? = null)

@Serializable
data object SettingsRoute