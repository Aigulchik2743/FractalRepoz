package ru.smak.fractal05_405_2026
import java.awt.Component
import java.io.File
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.UIManager
import javax.swing.filechooser.FileNameExtensionFilter

enum class ImageFormat(
    val description: String,
    val extensions: List<String>,
) {
    PNG("PNG (*.png)", listOf("png")),
    JPG("JPEG (*.jpg, *.jpeg)", listOf("jpg", "jpeg"));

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


    }