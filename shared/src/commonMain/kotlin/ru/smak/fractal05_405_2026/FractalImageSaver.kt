package ru.smak.fractal05_405_2026

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Plane
import java.awt.Component
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.filechooser.FileNameExtensionFilter

enum class ImageFormat(
    val description: String,
    val extensions: List<String>,
){
    PNG("PNG (*.png)", listOf("png")),
    JPG("JPEG (*.jpg, *jpeg)", listOf("jpg", "jpeg"));
    val defaultExtension: String get() = extensions.first()
}
object FractalImageSaver {
    fun ensureExtension(file: File, format: ImageFormat): File =
        if (file.extension.lowercase() in format.extensions) file
        else File("${file.path}.${format.defaultExtension}")
    fun askTarget(parent: Component?): Pair<File, ImageFormat>? {
        runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }

        val chooser = JFileChooser().apply {
            dialogTitle = "Сохранить фрактал"
            isAcceptAllFileFilterUsed = false
            ImageFormat.entries.forEach {
                addChoosableFileFilter(
                    FileNameExtensionFilter(it.description, *it.extensions.toTypedArray())
                )
            }
            fileFilter = choosableFileFilters.first()
        }
        while (true) {
            if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null

            val format = ImageFormat.entries.first { it.description == chooser.fileFilter.description }
            val file = ensureExtension(chooser.selectedFile, format)

            if (!file.exists()) return file to format

            val answer = JOptionPane.showConfirmDialog(
                parent,
                "Файл «${file.name}» уже существует. Перезаписать?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
            )
            if (answer == JOptionPane.YES_OPTION) return file to format
        }
    }
    fun saveFractal(
        parent: Component?,
        plane: Plane,
        renderer: FractalRenderer,
        scope: CoroutineScope,
    ){
        val snapshot = plane.copy()
        if(snapshot.width <= 0 || snapshot.height <= 0) return
        val (file, format) = askTarget(parent) ?: return

        scope.launch(Dispatchers.Default) {
            try{
                val pixels =renderer.render(snapshot)
                val image =composeImage(pixels, snapshot)
                writeImage(image, file, format)
            }catch(e: Exception){
                SwingUtilities.invokeLater {
                    JOptionPane.showMessageDialog(
                        parent,
                        "Не удалось сохранить файл: \n${e.message}",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE,
                    )
                }
            }
        }
    }

    private fun writeImage(image: BufferedImage, file: File, format: ImageFormat) {
        when (format) {
            ImageFormat.PNG -> check(ImageIO.write(image, "png", file)){
                "Не найден PNG-кодировщик"
            }
            ImageFormat.JPG -> {
                val writer = ImageIO.getImageWritersByFormatName("jng").next()
                val param = writer.defaultWriteParam.apply{
                    compressionMode = ImageWriteParam.MODE_EXPLICIT
                    compressionQuality = 0.95f
                }
                try{
                    ImageIO.createImageOutputStream(file).use { out ->
                        writer.output = out
                        writer.write(null, IIOImage(image, null, null), param)
                    }
                }finally{
                    writer.dispose()
                }
            }
        }
    }

}