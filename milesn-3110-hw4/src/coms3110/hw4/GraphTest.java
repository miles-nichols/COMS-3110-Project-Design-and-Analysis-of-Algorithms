package coms3110.hw4;

import java.util.*;

// Recommended class name: GraphTest (better than 'test')
public class GraphTest {

    // Helper to throw an exception if an assertion fails
    private static void assertResult(String message, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            String errorMsg = String.format("❌ FAIL: %s | Expected: %s, Actual: %s", message, expected, actual);
            System.err.println(errorMsg);
            throw new AssertionError(errorMsg);
        }
        System.out.println("✅ PASS: " + message);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=========================================");
        System.out.println("         Starting Graph and Analyzer Tests");
        System.out.println("=========================================");
        
        // --- Core Functionality Tests ---
        testGraphCreationAndBasicOps();
        
        // --- Traversal and Path Tests ---
        testGraphTraversal();
        
        // --- Cycle and Diameter Tests ---
        testCyclesAndDiameter();

        // --- Edge Case Tests ---
        testDisconnectedGraph();

        // --- Analyzer Integration Tests (REQUIRES INPUT FILES) ---
        testAnalyzerIntegration();
        
        System.out.println("\n=========================================");
        System.out.println("  All Tests Completed (No Fatal Errors)");
        System.out.println("=========================================");
    }

    // --- Helper Methods to Organize Tests ---

    public static void testGraphCreationAndBasicOps() {
        System.out.println("\n--- Test 1: Creation and Basic Operations (Acyclic) ---");
        List<String> v1 = Arrays.asList("A", "B", "C", "D");
        Graph<String> g1 = new Graph<>(v1);

        // Test addEdge functionality and prevention of duplicates
        assertResult("Adding A->B", true, g1.addEdge("A", "B"));
        assertResult("Adding B->C", true, g1.addEdge("B", "C"));
        assertResult("Adding A->C", true, g1.addEdge("A", "C"));
        assertResult("Adding duplicate A->B (should be false)", false, g1.addEdge("A", "B"));
        
        // Test counts
        assertResult("Vertex Count", 4, g1.vertexCount());
        assertResult("Edge Count", 3, g1.edgeCount());
    }

    public static void testGraphTraversal() {
        System.out.println("\n--- Test 2: BFS, Reachability, and DFS Finish Times ---");
        List<String> v1 = Arrays.asList("A", "B", "C", "D");
        Graph<String> g1 = new Graph<>(v1);
        g1.addEdge("A", "B");
        g1.addEdge("B", "C");
        g1.addEdge("A", "C");
        g1.addEdge("C", "D");
        
        // BFS shortest path (distance)
        Map<String, Integer> bfsExpected = new HashMap<>();
        bfsExpected.put("A", 0);
        bfsExpected.put("B", 1);
        bfsExpected.put("C", 1); // A -> C is shorter than A -> B -> C
        bfsExpected.put("D", 2); // A -> C -> D
        assertResult("BFS distances from A", bfsExpected, g1.bfs("A"));

        // Reachability
        assertResult("reachable(A, D)", true, g1.reachable("A", "D"));
        assertResult("reachable(D, A) (should be false)", false, g1.reachable("D", "A"));

        // DFS Finish Times (order depends on implementation, but times should be unique)
        Map<String, Integer> finishTimes = g1.dfs();
        assertResult("DFS Finish Times Map Size", 4, finishTimes.size());
        // Custom check: The latest finish time should be the total number of nodes * 2 (8)
        assertResult("Max Finish Time", 8, Collections.max(finishTimes.values()));
        // The vertex with the highest finish time is the one whose component finished last.
    }

    public static void testCyclesAndDiameter() {
        System.out.println("\n--- Test 3: Cycles and Diameter ---");
        List<String> v2 = Arrays.asList("X", "Y", "Z");
        Graph<String> g2 = new Graph<>(v2);

        // Acyclic test
        g2.addEdge("X", "Y");
        g2.addEdge("Y", "Z");
        assertResult("hasCycle (acyclic)", false, g2.hasCycle());
        
        // Cycle test: X -> Y -> Z -> X
        g2.addEdge("Z", "X");
        assertResult("hasCycle (cyclic)", true, g2.hasCycle());

        // Diameter in a simple 3-cycle: Longest shortest path is 2 (e.g., X -> Z)
        assertResult("Diameter (3-cycle)", 2, g2.diameter());
        
        // Test self-loop cycle
        List<String> vLoop = Arrays.asList("S");
        Graph<String> gLoop = new Graph<>(vLoop);
        gLoop.addEdge("S", "S");
        assertResult("hasCycle (self-loop)", true, gLoop.hasCycle());
    }

    public static void testDisconnectedGraph() {
        System.out.println("\n--- Test 4: Disconnected Components and Edge Cases ---");
        List<String> v4 = Arrays.asList("P", "Q", "R", "S");
        Graph<String> g4 = new Graph<>(v4);
        
        // Component 1: P -> Q
        g4.addEdge("P", "Q");
        // Component 2: R -> S
        g4.addEdge("R", "S");
        
        // BFS in a disconnected graph
        Map<String, Integer> bfsFromP = g4.bfs("P");
        Map<String, Integer> bfsExpectedP = new HashMap<>();
        bfsExpectedP.put("P", 0);
        bfsExpectedP.put("Q", 1);
        bfsExpectedP.put("R", -1); // Unreachable
        bfsExpectedP.put("S", -1); // Unreachable
        assertResult("BFS (disconnected component)", bfsExpectedP, bfsFromP);
        
        // Reachability between components
        assertResult("reachable(P, R)", false, g4.reachable("P", "R"));

        // Diameter of a Disconnected Graph (Should be -1)
        assertResult("Diameter (disconnected)", -1, g4.diameter());
    }

    public static void testAnalyzerIntegration() throws Exception {
        System.out.println("\n--- Test 5: Analyzer Consistency Logic ---");
        
        // NOTE: This assumes you have these files prepared in the root directory.
        
        // File 1: Should pass (e.g., A before B, B before C, Coexist: A, C - NO, A, D)
        // Conflict Type 1: No cycle in precedence.
        assertResult("Analyzer: info1-1.txt (Expect TRUE/Consistent)", true, Analyzer.analyze("info1-1.txt")); 
        
        // File 2: Precedence Cycle (A before B, B before C, C before A)
        // Should result in a cycle (A->B->C->A) and return FALSE.
        // Requires a prepared file (e.g., info-cycle.txt)
        // assertResult("Analyzer: info-cycle.txt (Expect FALSE/Inconsistent)", false, Analyzer.analyze("info-cycle.txt"));
        
        // File 3: Coexistence Conflict (A before C, but Coexist: A, C)
        // A -> ... -> C, and (A, C) coexisted. Should be FALSE.
        // Requires a prepared file (e.g., info-coexist-conflict.txt)
        // assertResult("Analyzer: info-coexist-conflict.txt (Expect FALSE/Inconsistent)", false, Analyzer.analyze("info-coexist-conflict.txt"));
    }
}