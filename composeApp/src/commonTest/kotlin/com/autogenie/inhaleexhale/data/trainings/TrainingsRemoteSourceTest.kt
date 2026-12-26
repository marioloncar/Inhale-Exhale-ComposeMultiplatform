package com.autogenie.inhaleexhale.data.trainings

import com.autogenie.inhaleexhale.data.trainings.source.remote.TrainingsRemoteSourceImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TrainingsRemoteSourceTest {

    private fun source(status: HttpStatusCode, body: String) =
        TrainingsRemoteSourceImpl(HttpClient(MockEngine { respond(body, status) }), url = "https://example.test/catalog.json")

    @Test
    fun parsesCatalogAndIgnoresUnknownFields() = runTest {
        val body = """
            {"version": 4, "updatedBy": "someone", "trainings": [
              {"id": "box", "name": "Box", "category": "Focus", "summary": "", "description": "",
               "cycles": 4, "steps": [{"type": "inhale", "duration": 4}, {"type": "exhale", "duration": 4}]}
            ]}
        """.trimIndent()

        val catalog = source(HttpStatusCode.OK, body).fetchCatalog()

        assertEquals(4, catalog.version)
        assertEquals(listOf("box"), catalog.trainings.map { it.id })
    }

    @Test
    fun failsOnHttpError() = runTest {
        assertFailsWith<IllegalStateException> {
            source(HttpStatusCode.NotFound, "Not Found").fetchCatalog()
        }
    }

    @Test
    fun failsOnMalformedJson() = runTest {
        assertFailsWith<Exception> {
            source(HttpStatusCode.OK, "{ not json").fetchCatalog()
        }
    }
}
