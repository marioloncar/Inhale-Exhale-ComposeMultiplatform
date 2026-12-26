package com.autogenie.inhaleexhale.data.trainings.source.remote

import com.autogenie.inhaleexhale.data.trainings.source.remote.dto.CatalogDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

/**
 * The catalog is a static JSON file in this repository (`catalog/trainings.json`), served by GitHub.
 * Editing that file and pushing to `main` updates the exercises in every installed app.
 */
const val CATALOG_URL =
    "https://raw.githubusercontent.com/marioloncar/Inhale-Exhale-ComposeMultiplatform/main/catalog/trainings.json"

fun interface TrainingsRemoteSource {

    /** Throws on network, HTTP or parsing errors. */
    suspend fun fetchCatalog(): CatalogDto
}

class TrainingsRemoteSourceImpl(
    private val client: HttpClient,
    private val url: String = CATALOG_URL,
) : TrainingsRemoteSource {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun fetchCatalog(): CatalogDto {
        val response = client.get(url)
        check(response.status.isSuccess()) { "Catalog request failed: HTTP ${response.status.value}" }
        return json.decodeFromString(response.bodyAsText())
    }
}
