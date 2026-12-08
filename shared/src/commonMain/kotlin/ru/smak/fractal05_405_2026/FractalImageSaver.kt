package ru.smak.fractal05_405_2026

import java.io.File

enum class ImageFormat(
    val description: String,
    val extensions: List<String>,
){
    PNG("PNG (*.png)", listOf("png")),
    JPG("JPEG (*.jpg, *jpeg)", listOf("jpg", "jpeg"));
    val defaultExtension: String get() = extensions.first()
}
fun ensureExtension(file: File, format: ImageFormat): File =
    if (file.extension.lowercase() in format.extensions) file
    else File("${file.path}.${format.defaultExtension}")
