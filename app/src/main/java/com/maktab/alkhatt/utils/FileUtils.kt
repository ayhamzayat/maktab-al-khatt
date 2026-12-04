package com.maktab.alkhatt.utils

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.channels.FileChannel

object FileUtils {

    fun copyFile(source: File, dest: File) {
        if (!source.exists()) {
            throw IllegalArgumentException("ملف المصدر غير موجود: ${source.absolutePath}")
        }

        val parent = dest.parentFile
        if (parent != null && !parent.exists()) {
            parent.mkdirs()
        }

        FileInputStream(source).use { input ->
            FileOutputStream(dest).use { output ->
                val inputChannel: FileChannel = input.channel
                val outputChannel: FileChannel = output.channel
                inputChannel.transferTo(0, inputChannel.size(), outputChannel)
            }
        }
    }

    fun deleteFile(file: File): Boolean {
        return file.exists() && file.delete()
    }

    fun getFileSize(file: File): Long {
        return if (file.exists()) file.length() else 0
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes بايت"
            bytes < 1024 * 1024 -> String.format("%.1f كيلوبايت", bytes / 1024.0)
            bytes < 1024 * 1024 * 1024 -> String.format("%.1f ميجابايت", bytes / (1024.0 * 1024))
            else -> String.format("%.1f جيجابايت", bytes / (1024.0 * 1024 * 1024))
        }
    }
}