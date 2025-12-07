COMS 3110 Homework 4

How I Used Graphs to Solve the Problem: I modeled the problem as a directed graph. Each city is a vertex, and I add a directed edge from city A to city B whenever "city B was established after city A fell". The data is consistent if the graph has no cycles (a cycle would mean a city's fall comes before its own existence, which is impossible)
and for every coexistence pair, there is no directed path between them in either direction (if A can reach B in the graph, then A fell before B existed, contradicting that they coexisted). To check this, I use DFS to detect cycles and BFS to check reachability for each coexistence pair.

AI Usage: Used Google Gemni to Generate a Test Class for my project
Qurery: "can you make a test class for my project" along with the Graph class and Analyzer class