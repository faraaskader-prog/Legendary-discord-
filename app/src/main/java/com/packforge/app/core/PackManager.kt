package com.packforge.app.core

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

data class ManifestHeader(
    val name: String,
    val description: String,
    val uuid: String,
    val version: List<Int> = listOf(1, 0, 0),
    val min_engine_version: List<Int> = listOf(1, 21, 0)
)

data class ManifestModule(
    val type: String,
    val uuid: String,
    val version: List<Int> = listOf(1, 0, 0)
)

data class Manifest(
    val format_version: Int = 2,
    val header: ManifestHeader,
    val modules: List<ManifestModule>
)

class PackManager(private val context: Context) {

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val workDir = File(context.filesDir, "packs").apply { mkdirs() }

    fun createNewPack(
        name: String,
        description: String,
        isResourcePack: Boolean = true
    ): File {
        val packDir = File(workDir, name.replace(" ", "_") + "_" + System.currentTimeMillis())
        packDir.mkdirs()

        val headerUuid = UUID.randomUUID().toString()
        val moduleUuid = UUID.randomUUID().toString()

        val manifest = Manifest(
            header = ManifestHeader(
                name = name,
                description = description,
                uuid = headerUuid
            ),
            modules = listOf(
                ManifestModule(
                    type = if (isResourcePack) "resources" else "data",
                    uuid = moduleUuid
                )
            )
        )

        File(packDir, "manifest.json").writeText(gson.toJson(manifest))

        File(packDir, "texts").mkdirs()
        if (isResourcePack) {
            File(packDir, "textures/items").mkdirs()
            File(packDir, "textures/blocks").mkdirs()
            File(packDir, "textures/entity").mkdirs()
        } else {
            File(packDir, "entities").mkdirs()
            File(packDir, "items").mkdirs()
        }

        File(packDir, "texts/en_US.lang").writeText("pack.name=$name\npack.description=$description\n")

        return packDir
    }

    fun exportAsMcpack(packDir: File, outputName: String = packDir.name): File {
        val outFile = File(context.getExternalFilesDir(null), "$outputName.mcpack")
        ZipOutputStream(FileOutputStream(outFile)).use { zos ->
            packDir.walkTopDown().forEach { file ->
                if (file.isFile) {
                    val entryName = file.relativeTo(packDir).path.replace("\\", "/")
                    zos.putNextEntry(ZipEntry(entryName))
                    file.inputStream().use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        }
        return outFile
    }

    fun listPacks(): List<File> = workDir.listFiles()?.filter { it.isDirectory } ?: emptyList()
}
