package io.github.ugaikit.gemini4kt

import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/**
 * Configures the image generation parameters.
 *
 * @property aspectRatio The aspect ratio of the generated image (e.g., "16:9", "4:3", "1:1").
 * @property imageSize The size of the generated image (e.g., "2K" or "8K").
 * @property background The background mode ("AUTO", "OPAQUE", or "TRANSPARENT").
 * @property task An image task override such as "UPSCALE" or "SVG_LAYERING".
 */
@OptIn(ExperimentalJsExport::class)
@JsExport
@Serializable
data class ImageConfig(
    val aspectRatio: String? = null,
    val imageSize: String? = null,
    val background: String? = null,
    val task: String? = null,
)

/**
 * Represents the image config builder.
 */
class ImageConfigBuilder {
    /**
     * Holds the aspect ratio.
     */
    var aspectRatio: String? = null

    /**
     * Holds the image size.
     */
    var imageSize: String? = null

    /** Background mode for the generated image. */
    var background: String? = null

    /** Optional image task override. */
    var task: String? = null

    /**
     * Handles aspect ratio.
     *
     * @param init The init.
     */
    fun aspectRatio(init: () -> String) = apply { aspectRatio = init() }

    /**
     * Handles image size.
     *
     * @param init The init.
     */
    fun imageSize(init: () -> String) = apply { imageSize = init() }

    /** Sets the background mode. */
    fun background(init: () -> String) = apply { background = init() }

    /** Sets the image task override. */
    fun task(init: () -> String) = apply { task = init() }

    /**
     * Handles build.
     */
    fun build() =
        ImageConfig(
            aspectRatio = aspectRatio,
            imageSize = imageSize,
            background = background,
            task = task,
        )
}

/**
 * Handles image config.
 *
 * @param init The init.
 */
fun imageConfig(init: ImageConfigBuilder.() -> Unit): ImageConfig = ImageConfigBuilder().apply(init).build()
