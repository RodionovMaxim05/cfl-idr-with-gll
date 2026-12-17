import org.cfl_idr_with_gll.Main
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class TestUnderPathsFlag {
	@TempDir
	lateinit var tempDir: File

	private fun analyze(grammar: String, vararg flags: String, balanced: Boolean = true): String {
		val input = File(tempDir, "graph.dot")
		val output = File(tempDir, "graph.out")
		val close = if (balanced) """2 -> 3 [label="cp--1"];""" else ""
		input.writeText("""digraph { 1 -> 2 [label="op--1"]; $close 1 -> 4 [label="ob--1"]; }""")
		Main.main(arrayOf(input.path, grammar, *flags, "-o", output.path))
		return output.readText()
	}

	@Test
	fun `append only the confirmed pair after the existing results`() {
		for (grammar in listOf("parity", "parityD", "on-demand")) {
			val original = analyze(grammar)
			assertTrue(original.startsWith("Under approximation paths: 1\n"))
			assertFalse(original.contains("Under approximation path list:"))
			assertEquals(original + "\nUnder approximation path list:\n\t1 3\n", analyze(grammar, "-under-paths"))
		}
	}

	@Test
	fun `quiet mode suppresses the list regardless of flag order`() {
		for (grammar in listOf("parity", "parityD")) {
			val quiet = analyze(grammar, "-q")
			assertEquals(quiet, analyze(grammar, "-q", "-under-paths"))
			assertEquals(quiet, analyze(grammar, "-under-paths", "-q"))
		}
	}

	@Test
	fun `empty under approximation has a header and no rows`() {
		val text = analyze("parity", "-under-paths", balanced = false)
		assertTrue(text.startsWith("Under approximation paths: 0\n"))
		assertTrue(text.endsWith("\nUnder approximation path list:\n"))
	}
}
