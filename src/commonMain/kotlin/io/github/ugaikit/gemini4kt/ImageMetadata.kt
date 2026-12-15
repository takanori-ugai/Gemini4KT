package io.github.ugaikit.gemini4kt

import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/**
 * Image metadata for mask-based editing in generateContent.
 *
 * @property referenceType The role of this image ("BASE_IMAGE" or "MASK").
 */
@OptIn(ExperimentalJsExport::class)
@JsExport
@Serializable
data class ImageMetadata(
    val referenceType: String,
)
