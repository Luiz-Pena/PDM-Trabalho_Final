package com.example.trabalhofinal.data.remote

import android.net.http.HttpResponseCache.install
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.api.Send.install
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

// object = unica instancia
object KtorClient {
    private const val BASE_URL = "https://wger.de/"

    val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }

        install(DefaultRequest) {
            url(BASE_URL)
            header(HttpHeaders.UserAgent, "TrabalhoFinalApp/1.0 (Android; luizh@example.com)")
            header(HttpHeaders.Accept, "application/json")
        }
    }
}
