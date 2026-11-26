package kfd

import java.io.File
import kotlin.system.exitProcess
import kfd.analyzer.analyze

fun main(args: Array<String>) {
    val path = args.singleOrNull()
    if (path == null) {
        System.err.println("Use only one argument: path to catalog")
        exitProcess(1)
    }

    val root = File(path)
    if (!root.isDirectory) {
        System.err.println("Path must be a directory")
        exitProcess(1)
    }

    val report = analyze(root)
    for ((extension, fileCount, lineCount) in report.byExtension) {
        println("$extension: $fileCount files, $lineCount lines")
    }
    for ((relativePath, _, lineCount) in report.longestFiles) {
        println("$relativePath: $lineCount lines")
    }
}