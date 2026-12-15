package io.github.ugaikit.gemini4kt.samples

import io.github.ugaikit.gemini4kt.GeminiAI
import io.github.ugaikit.gemini4kt.TestHttpClientTracker
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Paths
import java.util.Base64
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TextToImageSampleTest {
    private val clientTracker = TestHttpClientTracker()

    private fun createGeminiAI(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): GeminiAI {
        val client =
            HttpClient(MockEngine) {
                engine {
                    addHandler(handler)
                }
                install(ContentNegotiation) {
                    json(
                        Json {
                            ignoreUnknownKeys = true
                            encodeDefaults = false
                            explicitNulls = false
                        },
                    )
                }
            }
        return GeminiAI(client = clientTracker.track(client), apiKey = "test-key")
    }

    @AfterEach
    fun closeClients() {
        clientTracker.closeAll()
    }

    @Test
    fun runSavesGeneratedImageToDisk() =
        runTest {
            val expectedBytes = "generated-image-bytes".toByteArray()
            val base64Image = Base64.getEncoder().encodeToString(expectedBytes)
            val outputPath = Files.createTempFile("gemini-image", ".png").toString()

            val ai =
                createGeminiAI { request ->
                    assertEquals(HttpMethod.Post, request.method)
                    assertTrue(request.url.toString().endsWith("/v1beta/interactions"))
                    assertEquals("test-key", request.headers["x-goog-api-key"])
                    assertEquals("2026-05-20", request.headers["Api-Revision"])

                    val body = (request.body as TextContent).text
                    assertTrue(body.contains("\"model\":\"gemini-nano-banana-3\""))
                    assertTrue(body.contains(""" "response_format":{"type":"image","mime_type":"image/png"} """.trim()))
                    val prompt = "Create a picture of a nano banana dish in a fancy restaurant with a Gemini theme"
                    assertTrue(body.contains(prompt))

                    respond(
                        """
                        {
                          "id":"v1_img",
                          "status":"completed",
                          "steps":[
                            {"type":"model_output","content":[{"type":"image","data":"$base64Image","mime_type":"image/png"}]},
                            {"type":"thought","content":[{"type":"image","data":"AQID","mime_type":"image/png"}]}
                          ]
                        }
                        """.trimIndent(),
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                }

            TextToImageSample.run(
                client = ai,
                outputPath = outputPath,
            )

            assertContentEquals(expectedBytes, Files.readAllBytes(Paths.get(outputPath)))
        }

    @Test
    fun runReportsWhenNoImageIsReturned() =
        runTest {
            val outputPath = Files.createTempFile("gemini-image-missing", ".png").toString()
            val ai =
                createGeminiAI {
                    respond(
                        """{"id":"v1_img","status":"completed","outputs":[{"type":"text","text":"No image"}]}""",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                }

            TextToImageSample.run(
                client = ai,
                outputPath = outputPath,
            )

            assertTrue(Files.notExists(Paths.get(outputPath)) || Files.size(Paths.get(outputPath)) == 0L)
        }
}
