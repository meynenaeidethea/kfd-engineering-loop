package kfd.analyzer

import java.io.File
import java.nio.file.Files

private val ignoredDirectories = setOf(".git", ".gradle", "build")
private val allowedExtensions = setOf("kt", "kts", "md")
private const val LONGEST_FILES_LIMIT = 3

data class FileStats(
    val relativePath: String,
    val extension: String,
    val lineCount: Int,
)

data class ExtensionStats(
    val extension: String,
    val fileCount: Int,
    val lineCount: Int,
)

data class RepoReport(
    val byExtension: List<ExtensionStats>,
    val longestFiles: List<FileStats>,
)

fun analyze(root: File): RepoReport {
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
                lineCount = file.useLines { lines -> lines.count() }
            )
        }
        .toList()

    val filesByExtension = files.groupBy { it.extension }.toSortedMap()

    val byExtension = filesByExtension.map { (extension, group) ->
        ExtensionStats(extension, group.size, group.fold(0) { total, file -> total + file.lineCount })
    }

    val longestFiles = files
        .sortedWith(
            compareByDescending<FileStats> { it.lineCount }.thenBy { it.relativePath }
        )
        .take(LONGEST_FILES_LIMIT)

    return RepoReport(byExtension, longestFiles)
}

