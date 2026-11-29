import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.PriorityQueue;

/**
 * Undirected, weighted graph stored as adjacency lists.
 *
 * Every call to addEdge stores the edge in both directions, so each
 * undirected edge appears twice across the adjacency lists (once for a
 * self-loop).
 */
public class Graph {
    public ArrayList<Vertex> vlist;

    public Graph() {
        this.vlist = new ArrayList<Vertex>();
    }

    public void addVertex(String name) {
        if (getVertex(name) == null) {
            vlist.add(new Vertex(name));
        }
    }

    public Vertex getVertex(String name) {
        for (Vertex v : vlist) {
            if (v.name.equals(name)) {
                return v;
            }
        }
        return null;
    }

    public void addEdge(String from, String to, int weight) {
        Vertex v1 = getVertex(from);
        Vertex v2 = getVertex(to);
        if (v1 == null || v2 == null) {
            throw new IllegalArgumentException("Both vertices must exist: " + from + ", " + to);
        }
        v1.adjlist.add(new Edge(v1, v2, weight));
        if (v1 != v2) { // a self-loop is stored once
            v2.adjlist.add(new Edge(v2, v1, weight));
        }
    }

    public Edge getEdge(String from, String to) {
        Vertex v1 = getVertex(from);
        Vertex v2 = getVertex(to);
        if (v1 == null || v2 == null) {
            return null;
        }
        for (Edge e : v1.adjlist) {
            if (e.to == v2) {
                return e;
            }
        }
        return null;
    }

    /**
     * Minimum spanning tree using Prim's algorithm, starting from the first
     * vertex added. If the graph is disconnected, the tree spans the start
     * vertex's component only.
     */
    public Graph MST() {
        Graph mst = new Graph();
        if (vlist.isEmpty()) {
            return mst;
        }
        HashSet<Vertex> visited = new HashSet<Vertex>();
        PriorityQueue<Edge> pq = new PriorityQueue<Edge>((e1, e2) -> Integer.compare(e1.weight, e2.weight));

        Vertex start = vlist.get(0);
        visited.add(start);
        mst.addVertex(start.name);
        pq.addAll(start.adjlist);

        while (!pq.isEmpty() && visited.size() < vlist.size()) {
            Edge e = pq.poll();
            Vertex to = e.to;
            if (!visited.contains(to)) {
                visited.add(to);
                mst.addVertex(to.name);
                mst.addEdge(e.from.name, to.name, e.weight);
                pq.addAll(to.adjlist);
            }
        }
        return mst;
    }

    /** Total weight of the minimum spanning tree. */
    public int MSTCost() {
        return totalWeight(MST());
    }

    /**
     * Shortest path between two vertices using Dijkstra's algorithm
     * (weights must be non-negative). Returns a graph holding only the
     * vertices and edges on the path, or an empty graph when there is no path.
     */
    public Graph SP(String from, String to) {
        Graph sp = new Graph();
        Vertex start = getVertex(from);
        Vertex end = getVertex(to);
        if (start == null || end == null) {
            return sp;
        }

        HashMap<Vertex, Integer> dist = new HashMap<Vertex, Integer>();
        HashMap<Vertex, Edge> via = new HashMap<Vertex, Edge>();
        HashSet<Vertex> done = new HashSet<Vertex>();
        // Entries are {vertex index, distance}; stale entries are skipped.
        PriorityQueue<int[]> pq = new PriorityQueue<int[]>((a, b) -> Integer.compare(a[1], b[1]));

        dist.put(start, 0);
        pq.add(new int[] {vlist.indexOf(start), 0});

        while (!pq.isEmpty()) {
            Vertex curr = vlist.get(pq.poll()[0]);
            if (!done.add(curr)) {
                continue;
            }
            if (curr == end) {
                break;
            }
            for (Edge e : curr.adjlist) {
                int alt = dist.get(curr) + e.weight;
                if (!dist.containsKey(e.to) || alt < dist.get(e.to)) {
                    dist.put(e.to, alt);
                    via.put(e.to, e);
                    pq.add(new int[] {vlist.indexOf(e.to), alt});
                }
            }
        }

        if (!done.contains(end)) {
            return sp; // unreachable
        }
        sp.addVertex(start.name);
        Vertex v = end;
        while (v != start) {
            Edge e = via.get(v);
            sp.addVertex(e.from.name);
            sp.addVertex(e.to.name);
            sp.addEdge(e.from.name, e.to.name, e.weight);
            v = e.from;
        }
        return sp;
    }

    /** Sum of edge weights in a graph built with addEdge. */
    public static int totalWeight(Graph g) {
        int total = 0;
        for (Vertex v : g.vlist) {
            for (Edge e : v.adjlist) {
                total += (e.from == e.to) ? 2 * e.weight : e.weight;
            }
        }
        return total / 2; // each undirected edge is stored twice
    }
}
