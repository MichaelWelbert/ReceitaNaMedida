package br.com.receitanamedida.data.share

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream
import javax.inject.Inject

class RecipeShareCache @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun writePng(encode: (OutputStream) -> Unit): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "shared_recipes").apply { mkdirs() }
        val expiredBefore = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        directory.listFiles()?.filter { it.lastModified() < expiredBefore }?.forEach { it.delete() }
        val outputFile = File.createTempFile("recipe-", ".png", directory)
        try {
            outputFile.outputStream().use { output ->
                encode(output)
            }
            outputFile
        } catch (error: Exception) {
            outputFile.delete()
            throw error
        }
    }
}
