import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class GraphTest {
    private Graph g;

    /*
     *   A --4-- B --5-- D --3-- E
     *    \     /       /
     *     1   2       8
     *      \ /       /
     *       C-------+
     */
    @Before
    public void buildGraph() {
        g = new Graph();
        for (String name : new String[] {"A", "B", "C", "D", "E"}) {
            g.addVertex(name);
        }
        g.addEdge("A", "B", 4);
        g.addEdge("A", "C", 1);
        g.addEdge("C", "B", 2);
        g.addEdge("B", "D", 5);
        g.addEdge("C", "D", 8);
        g.addEdge("D", "E", 3);
    }

    @Test
    public void edgesAreStoredInBothDirections() {
        assertEquals(4, g.getEdge("A", "B").weight);
        assertEquals(4, g.getEdge("B", "A").weight);
        assertNull(g.getEdge("A", "E"));
    }

    @Test
    public void addingAnExistingVertexIsIgnored() {
        g.addVertex("A");
        assertEquals(5, g.vlist.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void edgeToUnknownVertexIsRejected() {
        g.addEdge("A", "Z", 1);
    }

    @Test
    public void mstSpansEveryVertexWithMinimumCost() {
        Graph mst = g.MST();
        assertEquals(5, mst.vlist.size());
        assertNotNull(mst.getEdge("A", "C"));
        assertNotNull(mst.getEdge("C", "B"));
        assertNotNull(mst.getEdge("B", "D"));
        assertNotNull(mst.getEdge("D", "E"));
        assertNull(mst.getEdge("A", "B"));
        assertNull(mst.getEdge("C", "D"));
        assertEquals(11, g.MSTCost());
    }

    @Test
    public void mstOfEmptyGraphIsEmpty() {
        assertTrue(new Graph().MST().vlist.isEmpty());
        assertEquals(0, new Graph().MSTCost());
    }

    @Test
    public void mstOfDisconnectedGraphCoversStartComponent() {
        g.addVertex("F"); // isolated
        Graph mst = g.MST();
        assertEquals(5, mst.vlist.size());
        assertNull(mst.getVertex("F"));
    }

    @Test
    public void shortestPathTakesTheCheapestRoute() {
        Graph sp = g.SP("A", "D");
        assertEquals(4, sp.vlist.size()); // A, C, B, D
        assertNotNull(sp.getEdge("A", "C"));
        assertNotNull(sp.getEdge("C", "B"));
        assertNotNull(sp.getEdge("B", "D"));
        assertEquals(8, Graph.totalWeight(sp));
    }

    @Test
    public void shortestPathToSelfIsSingleVertex() {
        Graph sp = g.SP("B", "B");
        assertEquals(1, sp.vlist.size());
        assertEquals(0, Graph.totalWeight(sp));
    }

    @Test
    public void unreachableOrUnknownTargetGivesEmptyPath() {
        g.addVertex("F");
        assertTrue(g.SP("A", "F").vlist.isEmpty());
        assertTrue(g.SP("A", "Z").vlist.isEmpty());
    }
}
