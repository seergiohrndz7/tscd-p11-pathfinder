package test;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.pathfinder.FileGraphLoader;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FileGraphLoaderTest {
	@TempDir
	Path tmp;

	@Test
	void loadsValidFileAndComputesPath() throws IOException {
		var container = loaderFor("A,B,1\nB,C,2\nA,D,4\nC,D,1\n").load();
		assertEquals(List.of("A", "B", "C"), container.shortestPathBetween("A", "C"));
		assertEquals(3.0, container.pathWeightBetween("A", "C"));
	}

	@Test
	void ignoresInvalidLinesAndReportsThemOnStderr() throws IOException {
		var original = System.err;
		var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		try {
			var container = loaderFor("A,B,1\nsolo-dos,partes\nB,C,abc\nB,C,2\n").load();
			assertEquals(3.0, container.pathWeightBetween("A", "C"));
		}
		finally {
			System.setErr(original);
		}
		var err = captured.toString();
		assertTrue(err.contains("Invalid line at 1"), err);
		assertTrue(err.contains("Invalid line at 2"), err);
	}

	@Test
	void emptyFileProducesEmptyGraph() throws IOException {
		var container = loaderFor("").load();
		assertThrows(IllegalArgumentException.class, () -> container.shortestPathBetween("A", "B"));
	}

	@Test
	void missingFileThrowsIOException() {
		var loader = new FileGraphLoader(tmp.resolve("no-existe.csv").toFile());
		assertThrows(IOException.class, loader::load);
	}

	@Test
	void parseExceptionIsInstantiable() {
		assertNotNull(new FileGraphLoader.ParseException());
	}

	private FileGraphLoader loaderFor(String content) throws IOException {
		File f = tmp.resolve("graph.csv").toFile();
		Files.writeString(f.toPath(), content);
		return new FileGraphLoader(f);
	}
}
