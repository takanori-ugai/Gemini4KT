package io.github.ugaikit.gemini4kt.interaction

import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/**
 * Image generation options for the Interactions API.
 *
 * @property task An image task override such as "upscale" or "svg_layering".
 */
@OptIn(ExperimentalJsExport::class)
@JsExport
@Serializable
data class InteractionImageConfig(
    val task: String? = null,
)
