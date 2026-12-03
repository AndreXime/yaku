package com.yaku.app

import kotlin.test.Test
import kotlin.test.assertTrue

class AppVersionTest {
    @Test
    fun versionNameComesFromGradlePropertiesAsSemver() {
        assertTrue(Regex("""\d+\.\d+\.\d+""").matches(APP_VERSION_NAME), APP_VERSION_NAME)
    }
}
