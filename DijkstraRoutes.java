import java.util.*;

public class DijkstraRoutes {
    record Edge(String to, int weight) {}
    record State(String vertex, long distance) {}

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            int vertexCount = input.nextInt();
            int edgeCount = input.nextInt();
            if (vertexCount < 1 || edgeCount < 0) {
                throw new IllegalArgumentException("Invalid graph size.");
            }

            Map<String, List<Edge>> graph = new HashMap<>();
            for (int i = 0; i < vertexCount; i++) {
                String vertex = input.next();
                if (graph.putIfAbsent(vertex, new ArrayList<>()) != null) {
                    throw new IllegalArgumentException("Duplicate vertex.");
                }
            }
            for (int i = 0; i < edgeCount; i++) {
                String from = input.next();
                String to = input.next();
                int weight = input.nextInt();
                if (weight < 0) {
                    throw new IllegalArgumentException("Negative weight.");
                }
                neighbors(graph, from).add(new Edge(to, weight));
                neighbors(graph, to).add(new Edge(from, weight));
            }

            String start = input.next();
            String target = input.next();
            neighbors(graph, start);
            neighbors(graph, target);
            printShortestRoute(graph, start, target);
        } catch (NoSuchElementException e) {
            System.err.println("Error: missing or invalid input.");
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    static List<Edge> neighbors(Map<String, List<Edge>> graph, String vertex) {
        List<Edge> edges = graph.get(vertex);
        if (edges == null) {
            throw new IllegalArgumentException("Unknown vertex: " + vertex);
        }
        return edges;
    }

    static void printShortestRoute(Map<String, List<Edge>> graph,
                                   String start, String target) {
        Map<String, Long> distance = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<State> queue = new PriorityQueue<>(
                Comparator.comparingLong(State::distance)
                          .thenComparing(State::vertex));

        distance.put(start, 0L);
        queue.add(new State(start, 0L));
        while (!queue.isEmpty()) {
            State current = queue.remove();
            String from = current.vertex();
            if (current.distance() != distance.get(from)) {
                continue;
            }
            if (from.equals(target)) {
                break;
            }

            for (Edge edge : graph.get(from)) {
                long candidate = current.distance() + edge.weight();
                if (candidate < distance.getOrDefault(edge.to(), Long.MAX_VALUE)) {
                    distance.put(edge.to(), candidate);
                    previous.put(edge.to(), from);
                    queue.add(new State(edge.to(), candidate));
                }
            }
        }

        Long total = distance.get(target);
        if (total == null) {
            System.out.println("No route.");
            return;
        }

        Deque<String> path = new ArrayDeque<>();
        for (String vertex = target; vertex != null; vertex = previous.get(vertex)) {
            path.addFirst(vertex);
        }
        System.out.println("Path: " + String.join(" -> ", path));
        System.out.println("Distance: " + total + " km");
    }
}