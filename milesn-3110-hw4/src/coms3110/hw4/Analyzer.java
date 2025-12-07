package coms3110.hw4;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * The Analyzer class is required to have a single static public method called analyze. It takes
a single String argument indicating the path to a file containing the city data described
earlier. It returns a boolean indicating whether the statements are free of conflict (true) or
not (false). This class may throw an Exception if the file is not readable or malformed.
 */
public class Analyzer {

    public static boolean analyze(String filePath) throws Exception {
        
        Scanner fileReader = new Scanner(new File(filePath));

        // read the number of cities
        int totalCities = Integer.parseInt(fileReader.nextLine().trim());
        List<String> cityNames = new ArrayList<>();
        // read the names of cities
        for (int i = 0; i < totalCities; i++) {
            cityNames.add(fileReader.nextLine().trim());
        }

        // read the coexistence claims 
        int numCoexistenceClaims = Integer.parseInt(fileReader.nextLine().trim());
        List<String[]> coexistencePairs = new ArrayList<>();
        for (int i = 0; i < numCoexistenceClaims; i++) {
            coexistencePairs.add(fileReader.nextLine().trim().split("\\s+"));
        }

        // read the succession claims 
        int numSuccessionClaims = Integer.parseInt(fileReader.nextLine().trim());
        List<String[]> successionPairs = new ArrayList<>();
        for (int i = 0; i < numSuccessionClaims; i++) {
            successionPairs.add(fileReader.nextLine().trim().split("\\s+"));
        }
        
        fileReader.close();

        // model the succession claims as a directed graph 
        Graph<String> chronologyGraph = new Graph<>(cityNames);

        // add edges based on fell before claims
        for (String[] pair : successionPairs) {
            String cityBefore = pair[0];
            String cityAfter = pair[1];
            chronologyGraph.addEdge(cityBefore, cityAfter);
        }

        // if cycle, succession claims are inconsistent
        if (chronologyGraph.hasCycle()) {
            return false;
        }

        // check coexistence claims for conflicts
        for (String[] pair : coexistencePairs) {
            String cityA = pair[0];
            String cityB = pair[1];

            // if either city can reach the other, there's a conflict
            if (chronologyGraph.reachable(cityA, cityB) || chronologyGraph.reachable(cityB, cityA)) {
                return false;
            }
        }
        
        return true; // no conflicts found
    }
}