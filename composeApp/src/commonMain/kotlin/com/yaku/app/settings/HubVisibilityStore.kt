package com.yaku.app.settings

import com.yaku.app.hub.hubVisibilityKey
import com.yaku.app.hub.isHubCardVisible
import com.yaku.app.hub.setHubCardVisible
import com.yaku.app.hub.toggleableHubCards

interface HubVisibilityStore {
    fun isVisible(key: String): Boolean

    fun setVisible(key: String, visible: Boolean)
}

object PlatformHubVisibilityStore : HubVisibilityStore {
    override fun isVisible(key: String): Boolean = isHubCardVisible(key)

    override fun setVisible(key: String, visible: Boolean) = setHubCardVisible(key, visible)
}

internal val toggleableHubKeys: List<String> =
    toggleableHubCards.mapNotNull { hubVisibilityKey(it.destination) }
