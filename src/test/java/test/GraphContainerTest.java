package test;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleWeightedGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.pathfinder.GraphContainer;
import software.ulpgc.pathfinder.GraphLoader;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GraphContainerTest {
	private GraphContainer graphContainer;

	@BeforeEach
	void setUp() throws IOException {
		graphContainer = mockGraphLoader().load();
	}

	@Test
	void testShortestPathExists() {
		var path = graphContainer.shortestPathBetween("A", "C");
		assertNotNull(path, "The shortest path should not be null");
		assertEquals(3, path.size(), "The path should have 3 nodes");
		assertEquals("A", path.get(0), "The first node should be A");
		assertEquals("B", path.get(1), "The second node should be B");
		assertEquals("C", path.get(2), "The third node should be C");
	}

	@Test
	void testShortestPathWeight() {
		var weight = graphContainer.pathWeightBetween("A", "C");
		assertEquals(3.0, weight, "The path weight should be 3.0");
	}

	@Test
	void testNoPathExists() {
		Exception exception = assertThrows(IllegalArgumentException.class, () ->
				graphContainer.shortestPathBetween("A", "Z")
		);
	}

	@Test
	void testPathToDMatchesMinimumWeight() {
		var path = graphContainer.shortestPathBetween("A", "D");
		assertEquals("A", path.get(0));
		assertEquals("D", path.get(path.size() - 1));
		assertEquals(4.0, graphContainer.pathWeightBetween("A", "D"));
	}

	@Test
	void testUnknownVertexInPathThrows() {
		assertThrows(IllegalArgumentException.class, () -> graphContainer.shortestPathBetween("Z", "A"));
		assertThrows(IllegalArgumentException.class, () -> graphContainer.pathWeightBetween("A", "Z"));
		assertThrows(IllegalArgumentException.class, () -> graphContainer.pathWeightBetween("Z", "A"));
	}

	@Test
	void testDisconnectedVerticesThrow() {
		Graph<String, DefaultEdge> g = new SimpleWeightedGraph<>(DefaultEdge.class);
		g.addVertex("X");
		g.addVertex("Y");
		var c = new GraphContainer(g);
		assertThrows(IllegalArgumentException.class, () -> c.shortestPathBetween("X", "Y"));
		assertThrows(IllegalArgumentException.class, () -> c.pathWeightBetween("X", "Y"));
	}

	private GraphLoader mockGraphLoader() throws IOException {
		GraphLoader graphLoader = mock(GraphLoader.class);
		when(graphLoader.load()).thenReturn(new GraphContainer(mockGraph()));
		return graphLoader;
	}

	private Graph<String, DefaultEdge> mockGraph() {
		Graph<String, DefaultEdge> graph = new SimpleWeightedGraph<>(DefaultEdge.class);

		graph.addVertex("A");
		graph.addVertex("B");
		graph.addVertex("C");
		graph.addVertex("D");

		graph.addEdge("A", "B");
		graph.addEdge("A", "D");
		graph.addEdge("B", "C");
		graph.addEdge("C", "D");

		graph.setEdgeWeight("A", "B", 1.0);
		graph.setEdgeWeight("B", "C", 2.0);
		graph.setEdgeWeight("A", "D", 4.0);
		graph.setEdgeWeight("C", "D", 1.0);

		return graph;
	}
}