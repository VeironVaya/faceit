package com.example.faceit.helper

import android.graphics.Bitmap
import android.graphics.Color

object ImageProcessor {

    fun gaussianBlur(bitmap: Bitmap): Bitmap {

        val width = bitmap.width
        val height = bitmap.height

        val blurredBitmap =
            Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
            )

        for (x in 1 until width - 1) {

            for (y in 1 until height - 1) {

                var red = 0
                var green = 0
                var blue = 0

                for (dx in -1..1) {

                    for (dy in -1..1) {

                        val pixel =
                            bitmap.getPixel(
                                x + dx,
                                y + dy
                            )

                        red += Color.red(pixel)
                        green += Color.green(pixel)
                        blue += Color.blue(pixel)
                    }
                }

                red /= 9
                green /= 9
                blue /= 9

                blurredBitmap.setPixel(
                    x,
                    y,
                    Color.rgb(red, green, blue)
                )
            }
        }

        return blurredBitmap
    }

    fun morphologyOpening(bitmap: Bitmap): Bitmap {

        val dilatedBitmap =
            dilation(bitmap)

        return erosion(dilatedBitmap)
    }

    private fun erosion(bitmap: Bitmap): Bitmap {

        val width = bitmap.width
        val height = bitmap.height

        val resultBitmap =
            Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
            )

        for (x in 1 until width - 1) {

            for (y in 1 until height - 1) {

                var shouldKeepWhite = true

                for (dx in -1..1) {

                    for (dy in -1..1) {

                        val pixel =
                            bitmap.getPixel(
                                x + dx,
                                y + dy
                            )

                        val value =
                            Color.red(pixel)

                        if (value == 0) {
                            shouldKeepWhite = false
                        }
                    }
                }

                val color =
                    if (shouldKeepWhite) {
                        255
                    } else {
                        0
                    }

                resultBitmap.setPixel(
                    x,
                    y,
                    Color.rgb(color, color, color)
                )
            }
        }

        return resultBitmap
    }

    private fun dilation(bitmap: Bitmap): Bitmap {

        val width = bitmap.width
        val height = bitmap.height

        val resultBitmap =
            Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
            )

        for (x in 1 until width - 1) {

            for (y in 1 until height - 1) {

                var shouldBecomeWhite = false

                for (dx in -1..1) {

                    for (dy in -1..1) {

                        val pixel =
                            bitmap.getPixel(
                                x + dx,
                                y + dy
                            )

                        val value =
                            Color.red(pixel)

                        if (value == 255) {
                            shouldBecomeWhite = true
                        }
                    }
                }

                val color =
                    if (shouldBecomeWhite) {
                        255
                    } else {
                        0
                    }

                resultBitmap.setPixel(
                    x,
                    y,
                    Color.rgb(color, color, color)
                )
            }
        }

        return resultBitmap
    }

    fun toGrayscale(bitmap: Bitmap): Bitmap {

        val width = bitmap.width
        val height = bitmap.height

        val grayscaleBitmap =
            Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
            )

        for (x in 0 until width) {

            for (y in 0 until height) {

                val pixel = bitmap.getPixel(x, y)

                val red = Color.red(pixel)
                val green = Color.green(pixel)
                val blue = Color.blue(pixel)

                val gray =
                    (0.299 * red +
                            0.587 * green +
                            0.114 * blue).toInt()

                val grayPixel =
                    Color.rgb(gray, gray, gray)

                grayscaleBitmap.setPixel(
                    x,
                    y,
                    grayPixel
                )
            }
        }

        return grayscaleBitmap
    }

    fun threshold(
        bitmap: Bitmap,
        thresholdValue: Int = 110
    ): Bitmap {

        val width = bitmap.width
        val height = bitmap.height

        val thresholdBitmap =
            Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
            )

        for (x in 0 until width) {
            for (y in 0 until height) {

                val pixel = bitmap.getPixel(x, y)
                val red = Color.red(pixel)

                val value =
                    if (red < thresholdValue) {
                        255
                    } else {
                        0
                    }

                val newPixel = Color.rgb(value, value, value)

                thresholdBitmap.setPixel(x, y, newPixel)
            }
        }

        return thresholdBitmap
    }

    fun detectAnomalyDifference(
        original: Bitmap,
        blurred: Bitmap
    ): Bitmap {

        val width = original.width
        val height = original.height

        val resultBitmap =
            Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
            )

        for (x in 0 until width) {

            for (y in 0 until height) {

                val originalPixel =
                    Color.red(original.getPixel(x, y))

                val blurredPixel =
                    Color.red(blurred.getPixel(x, y))

                val difference =
                    kotlin.math.abs(
                        originalPixel - blurredPixel
                    )

                val value =
                    if (difference > 20) {
                        255
                    } else {
                        0
                    }

                resultBitmap.setPixel(
                    x,
                    y,
                    Color.rgb(value, value, value)
                )
            }
        }

        return resultBitmap
    }

    fun createOverlay(
        original: Bitmap,
        threshold: Bitmap
    ): Bitmap {

        val width = original.width
        val height = original.height

        val overlayBitmap =
            original.copy(
                Bitmap.Config.ARGB_8888,
                true
            )

        for (x in 0 until width) {

            for (y in 0 until height) {

                val maskPixel =
                    threshold.getPixel(x, y)

                val value =
                    Color.red(maskPixel)

                if (value == 255) {

                    val originalPixel =
                        original.getPixel(x, y)

                    val redOverlay =
                        Color.argb(
                            120,
                            255,
                            0,
                            0
                        )

                    val blended =
                        blendColors(
                            originalPixel,
                            redOverlay
                        )

                    overlayBitmap.setPixel(
                        x,
                        y,
                        blended
                    )
                }
            }
        }

        return overlayBitmap
    }

    fun calculateAnomalyScore(
        thresholdBitmap: Bitmap
    ): Float {

        val width = thresholdBitmap.width
        val height = thresholdBitmap.height

        var whitePixelCount = 0

        val totalPixels = width * height

        for (x in 0 until width) {

            for (y in 0 until height) {

                val pixel =
                    thresholdBitmap.getPixel(x, y)

                val value =
                    Color.red(pixel)

                if (value == 255) {

                    whitePixelCount++
                }
            }
        }

        return (whitePixelCount.toFloat() /
                totalPixels.toFloat()) * 100f
    }


    private fun blendColors(
        baseColor: Int,
        overlayColor: Int
    ): Int {

        val alpha =
            Color.alpha(overlayColor) / 255f

        val red =
            ((1 - alpha) * Color.red(baseColor) +
                    alpha * Color.red(overlayColor)).toInt()

        val green =
            ((1 - alpha) * Color.green(baseColor) +
                    alpha * Color.green(overlayColor)).toInt()

        val blue =
            ((1 - alpha) * Color.blue(baseColor) +
                    alpha * Color.blue(overlayColor)).toInt()

        return Color.rgb(
            red,
            green,
            blue
        )
    }
}