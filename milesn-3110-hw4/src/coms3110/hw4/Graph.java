package coms3110.hw4;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.Stack;

//T is a placeholder for any reference type 
public class Graph<T> {

    private Collection<T> vertices; // collection of vertices in the graph
    private Map<T, List<T>> adjacencyList; // vertex is the key, List of neighboring vertices is the value

    /**
     * Constructor that takes a Collection of vertices
     */
    public Graph(Collection<T> vertices) {
        this.vertices = vertices;
        this.adjacencyList = new HashMap<>();

        // Initialize adjacency list
        for (T vertex : vertices) {
            adjacencyList.put(vertex, new ArrayList<>());
        }
    }

    /**
     * A method addEdge takes two T arguments. If either argument is not a
     * pre-existing vertex in the graph, or if the edge already exists in the
     * graph, the method returns false. Otherwise, it adds a directed edge from
     * the first argument to the second argument and returns true.
     */
    public boolean addEdge(T from, T to) {
        // check if either vertex does not exist in the graph map. If they both exist, add the edge to 
        if (!adjacencyList.containsKey(from) || !adjacencyList.containsKey(to)) {
            return false;
        }
        List<T> neighbors = adjacencyList.get(from); // neighbors of "from" vertex
        if (neighbors.contains(to)) // edge already exists
        {
            return false;
        }
        neighbors.add(to); // add the edge
        return true;
    }

    /**
     * A method vertexCount that takes no arguments and returns an int equal to
     * |V|.
     */
    public int vertexCount() {
        return vertices.size();
    }

    /**
     * A method edgeCount that takes no arguments and returns an int equal to
     * |E|.
     */
    public int edgeCount() {
        int count = 0;
        for (T vertex : vertices) {
            count += adjacencyList.get(vertex).size(); // sum the sizes of all adjacency lists
        }
        return count;
    }

    /**
     * A method reachable that takes two T parameters and returns a boolean. It
     * returns true if 1. Both parameters are vertices in the graph, and 2. The
     * second given vertex is reachable from the first. It returns false in any
     * other case.
     */
    public boolean reachable(T from, T to) {
        Map<T, Integer> layers = bfs(from);
        if (layers == null) {
            return false; // from vertex not in graph
        }
        return layers.get(to) != -1; // return true if to vertex is reachable (layer != -1)
    }

    /**
     * A method bfs that takes a single argument of type T. It returns a Map
     * from the vertex objects (T) to the layer they belong to (Integer)
     * resulting from a breadth-first search starting at the input parameter.
     * All vertices of the graph should be present as keys in the map. The value
     * for unreachable vertices should be −1. If the starting vertex is not
     * present in the graph, it returns null.
     */
    public Map<T, Integer> bfs(T start) {
        if (!vertices.contains(start)) { // Check if start vertex exists in the graph
            return null;
        }

        // init result map with all vertices set to -1 (unreachable)
        Map<T, Integer> layers = new HashMap<>(); // map to store layers
        for (T vertex : vertices) {
            layers.put(vertex, -1);
        }

        Queue<T> queue = new LinkedList<>();
        Set<T> visited = new HashSet<>();

        queue.offer(start); // add start vertex to the queue
        visited.add(start); // mark start vertex as visited
        layers.put(start, 0);  // set layer to 0 for start vertex

        while (!queue.isEmpty()) {
            T current = queue.poll(); // dequeue a vertex

            for (T neighbor : adjacencyList.get(current)) { // for each neighbor of current vertex
                if (!visited.contains(neighbor)) { // if neighbor has not been visited
                    visited.add(neighbor); // mark neighbor as visited
                    layers.put(neighbor, layers.get(current) + 1); // set layer for neighbor
                    queue.offer(neighbor); // enqueue neighbor
                }
            }
        }

        return layers;
    }

    /**
     * A method diameter returning int. This method returns the diameter of the
     * graph held by this object. If there exist vertices u, v ∈ E such that u
     * cannot reach v, it returns −1. Otherwise, the value returned is the
     * longest shortest path between any pair of vertices in the graph.
     */
    public int diameter() {
        int maxDistance = 0;

        // BFS from every vertex
        for (T vertex : vertices) {
            Map<T, Integer> layers = bfs(vertex);

            // check if all vertices are reachable from this vertex
            for (T target : vertices) {
                int distance = layers.get(target); // distance from vertex to target is layer assigned in BFS

                // if any vertex is unreachable (-1)
                if (distance == -1) {
                    return -1;
                }

                // update the maximum distance found
                if (distance > maxDistance) {
                    maxDistance = distance;
                }
            }
        }
        return maxDistance;
    }

    /**
     * A method dfs that takes no arguments. It returns a Map from the vertex
     * objects (T) to their finish time (Integer) resulting from a depth-first
     * search on the graph. The search should explore the entire graph.
     */
    public Map<T, Integer> dfs() {
        Map<T, Integer> finishTimes = new HashMap<>();
        Set<T> visited = new HashSet<>();
        int[] timer = {0}; // need an array to allow modification within inner class

        Stack<T> stack = new Stack<>(); // stack for DFS traversal

        for (T vertex : vertices) {
            if (!visited.contains(vertex)) {
                stack.push(vertex); // start DFS from this vertex
                visited.add(vertex); // mark as visited
                Map<T, Iterator<T>> neighborIterators = new HashMap<>(); // to track iterators for each node on the stack

                while (!stack.isEmpty()) {
                    T current = stack.peek(); // the top node

                    Iterator<T> iterator = neighborIterators.get(current); // get the iterator for current node
                    if (iterator == null) { // if iterator not yet created, create it
                        iterator = adjacencyList.get(current).iterator();
                        neighborIterators.put(current, iterator);
                        timer[0]++; // increment timer for start time
                    }

                    if (iterator.hasNext()) { // if there are unvisited neighbors
                        T neighbor = iterator.next();
                        if (!visited.contains(neighbor)) {
                            visited.add(neighbor); // mark neighbor as visited
                            stack.push(neighbor); // add neighbor to stack
                        }
                    } else {
                        // all neighbors have been visited
                        stack.pop(); // Pop the node—it is finished.
                        timer[0]++; // Increment the timer for the finish time
                        finishTimes.put(current, timer[0]);
                    }
                }
            }
        }
        return finishTimes;
    }

    /**
     * A method hasCycle. It takes no arguments, and returns true if the graph
     * has one or more cycles. It returns false otherwise
     */
    public boolean hasCycle() {
        Set<T> visited = new HashSet<>();

        for (T startVertex : vertices) {
            if (!visited.contains(startVertex)) {
                Stack<T> stack = new Stack<>();
                Set<T> activePath = new HashSet<>(); // to track the current path in the DFS

                stack.push(startVertex);

                Map<T, Iterator<T>> neighborIterators = new HashMap<>(); // to track iterators for each node on the stack

                while (!stack.isEmpty()) {
                    T vertex = stack.peek();

                    if (!visited.contains(vertex)) {
                        visited.add(vertex);
                        activePath.add(vertex); // Add to the path
                        neighborIterators.put(vertex, adjacencyList.get(vertex).iterator()); // Initialize iterator
                    }

                    Iterator<T> iterator = neighborIterators.get(vertex); // get the iterator for current node
                    T nextUnvisitedNeighbor = null;

                    while (iterator.hasNext()) {
                        T neighbor = iterator.next();
                        if (activePath.contains(neighbor)) { // there is a cycle if neighbor is in the current path
                            return true;
                        }
                        if (!visited.contains(neighbor)) { // found an unvisited neighbor
                            nextUnvisitedNeighbor = neighbor;
                            break;
                        }
                    }

                    if (nextUnvisitedNeighbor != null) {
                        stack.push(nextUnvisitedNeighbor); // dive into neighbor
                    } else { // all neighbors visited
                        stack.pop();
                        activePath.remove(vertex); 
                    }
                }
            }
        }
        return false;
    }
}
