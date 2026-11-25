package com.yaku.app.network

import io.ktor.client.HttpClient

expect fun createHttpClient(): HttpClient
