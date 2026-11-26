package kfd.analyzer

import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class RepoAnalyzerTest {
    @Test
    fun calculatesBothReportsForTheFourFileExample(@TempDir tempDirectory: Path) {
        val root = tempDirectory.toFile()
        root.resolve("src").mkdir()
        root.resolve("src/A.kt").writeText("package sample\nclass A")
        root.resolve("src/B.kt").writeText("package sample\nclass B\n")
        root.resolve("README.md").writeText("")
        root.resolve("notes.txt").writeText("ignored")

        val report = analyze(root)

        assertEquals(listOf(ExtensionStats("kt", 2, 4), ExtensionStats("md", 1, 0)), report.byExtension)
        assertEquals(
            listOf(
                FileStats(Path.of("src", "A.kt").toString(), "kt", 2),
                FileStats(Path.of("src", "B.kt").toString(), "kt", 2),
                FileStats("README.md", "md", 0),
            ),
            report.longestFiles,
        )
    }

    @Test
    fun returnsTwoEmptyReportsForAnEmptyDirectory(@TempDir tempDirectory: Path) {
        assertEquals(RepoReport(emptyList(), emptyList()), analyze(tempDirectory.toFile()))
    }
}
