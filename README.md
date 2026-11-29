# Algorithms Lab: weighted graphs

[![tests](https://github.com/Tomi419/Algorithms-Lab/actions/workflows/tests.yml/badge.svg)](https://github.com/Tomi419/Algorithms-Lab/actions/workflows/tests.yml)

A small Java implementation of an undirected, weighted graph with two classic algorithms:

| Method | Algorithm | Returns |
| --- | --- | --- |
| `MST()` | Prim's, using a priority queue of edges | A new `Graph` holding the minimum spanning tree (of the start vertex's component if the graph is disconnected) |
| `MSTCost()` | | Total weight of that tree |
| `SP(from, to)` | Dijkstra's, with lazy deletion of stale queue entries | A new `Graph` holding only the vertices and edges on the cheapest path, or an empty graph if there is none |

The graph is stored as adjacency lists (`Vertex.adjlist`), and `addEdge` stores each edge in both directions.

## Files

- `Graph.java`: the graph and its algorithms
- `Vertex.java`, `Edge.java`: the data types
- `test/GraphTest.java`: JUnit 4 tests

## Running the tests

The tests run on every push and pull request (see the badge above). To run them locally with JDK 11 or newer:

```bash
mkdir -p lib
curl -sSfL -o lib/junit-4.13.2.jar https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar
curl -sSfL -o lib/hamcrest-core-1.3.jar https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar
javac -d out -cp "lib/*" *.java test/*.java
java -cp "out:lib/*" org.junit.runner.JUnitCore GraphTest
```

The tests cover:

- edge storage
- duplicate vertices
- rejected edges
- the MST on a connected, an empty and a disconnected graph
- the shortest path, including the path to itself and unreachable or unknown targets
