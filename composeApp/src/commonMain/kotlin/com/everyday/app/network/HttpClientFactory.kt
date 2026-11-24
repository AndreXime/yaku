package com.everyday.app.network

import io.ktor.client.HttpClient

expect fun createHttpClient(): HttpClient
