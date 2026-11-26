package kfd

import java.io.File
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import kfd.analyzer.RepoReport
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class RepoAnalyzerCliTest {
    @TempDir
    lateinit var tempDirectory: Path

    @Test
    fun printsBothReportsForTheFourFileExample() {
        val root = tempDirectory.resolve("repo").toFile()
        root.resolve("src").mkdirs()
        root.resolve("src/A.kt").writeText("package sample\nclass A")
        root.resolve("src/B.kt").writeText("package sample\nclass B\n")
        root.resolve("README.md").writeText("")
        root.resolve("notes.txt").writeText("ignored")

        val result = runAnalyzer(root)

        assertEquals(0, result.exitCode, result.stderr)
        assertEquals("", result.stderr)
        assertEquals(
            listOf(
                "kt: 2 files, 4 lines",
                "md: 1 files, 0 lines",
                "${Path.of("src", "A.kt")}: 2 lines",
                "${Path.of("src", "B.kt")}: 2 lines",
                "README.md: 0 lines",
            ),
            result.stdout,
        )
    }

    @Test
    fun printsNoReportRowsForAnEmptyDirectory() {
        val root = tempDirectory.resolve("empty").toFile()
        root.mkdir()

        val result = runAnalyzer(root)

        assertEquals(0, result.exitCode, result.stderr)
        assertEquals(emptyList<String>(), result.stdout)
        assertEquals("", result.stderr)
    }

    @Test
    fun rejectsANonexistentPath() {
        val result = runAnalyzer(tempDirectory.resolve("missing").toFile())

        assertNotEquals(0, result.exitCode)
        assertTrue(result.stderr.contains("Path must be a directory"), result.stderr)
    }

    @Test
    fun rejectsAFileUsedAsTheRoot() {
        val file = tempDirectory.resolve("README.md").toFile()
        file.writeText("example")

        val result = runAnalyzer(file)

        assertNotEquals(0, result.exitCode)
        assertTrue(result.stderr.contains("Path must be a directory"), result.stderr)
    }

    private fun runAnalyzer(root: File): CliResult {
        val mainClassName = "kfd.RepoAnalyzerCliKt"
        val classpath = listOf(
            Class.forName(mainClassName),
            Unit::class.java,
            RepoReport::class.java,
        ).joinToString(File.pathSeparator) { type ->
            Path.of(type.protectionDomain.codeSource.location.toURI()).toString()
        }
        val java = Path.of(System.getProperty("java.home"), "bin", "java").toString()
        val stdout = tempDirectory.resolve("stdout.txt").toFile()
        val stderr = tempDirectory.resolve("stderr.txt").toFile()
        val process = ProcessBuilder(java, "-cp", classpath, mainClassName, root.absolutePath)
            .redirectOutput(stdout)
            .redirectError(stderr)
            .start()

        try {
            assertTrue(process.waitFor(10, TimeUnit.SECONDS), "Analyzer did not exit in 10 seconds")
            return CliResult(process.exitValue(), stdout.readLines(), stderr.readText())
        } finally {
            if (process.isAlive) process.destroyForcibly()
        }
    }

    private data class CliResult(val exitCode: Int, val stdout: List<String>, val stderr: String)
}
