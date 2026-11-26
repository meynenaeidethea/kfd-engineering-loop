package kfd

import java.io.File
import java.nio.file.Files
import kotlin.system.exitProcess

private val ignoredDirectories = setOf(".git", ".gradle", "build")
private val allowedExtensions = setOf("kt", "kts", "md")
private const val LONGEST_FILES_LIMIT = 3

private data class FileStats(
    val relativePath: String,
    val extension: String,
    val lineCount: Int,
)

fun main(args: Array<String>) {
    val path = args.singleOrNull()
    if (path == null) {
        System.err.println("Use only one argument: path to catalog")
        exitProcess(1)
    }

    val root = File(path)
    if (!root.isDirectory){
        System.err.println("Path must be a directory")
        exitProcess(1)
    }

    val files = root.walkTopDown()
        .onEnter { directory ->
            directory.name !in ignoredDirectories && !Files.isSymbolicLink(directory.toPath())
        }
        .filter { file ->
            !Files.isSymbolicLink(file.toPath()) && file.isFile && file.extension in allowedExtensions
        }
        .map { file ->
            FileStats(
                relativePath = file.relativeTo(root).path,
                extension = file.extension,
                lineCount = file.useLines() { lines -> lines.count() }
            )
        }
        .toList()

    val filesByExtension = files.groupBy { it.extension }.toSortedMap()

    for ((extension, files) in filesByExtension) {
        val totalLines = files.sumOf { it.lineCount }
        println("$extension: ${files.size} files, $totalLines lines")
    }

    val longestFiles = files
        .sortedWith(
            compareByDescending<FileStats> { it.lineCount }.thenBy { it.relativePath }
        )
        .take(LONGEST_FILES_LIMIT)

    for (file in longestFiles) {
        println("${file.relativePath}: ${file.lineCount} lines")
    }


}
