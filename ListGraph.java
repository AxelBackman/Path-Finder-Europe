import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

public class ListGraph<T> implements Graph<T> {
	
	private final Map<T, Set<Edge<T>>> locations = new HashMap<T, Set<Edge<T>>>();
	
	@Override
	public void add (T node) {
		locations.computeIfAbsent(node, k -> new HashSet<>());
	}
	
	@Override
	public void remove (T node) {
		if (!getNodes().contains(node)) {
			throw new NoSuchElementException ("Noden " + node + " finns inte med i kartan.");
		}
		
	    for (Set<Edge<T>> edges : locations.values()) {
	    
	        edges.removeIf(edge -> edge.getDestination().equals(node));
	    }
		
		locations.remove(node);
	}
	
	@Override
	public void connect(T node1, T node2, String name, int weight) {
		if (!getNodes().contains(node1) || !getNodes().contains(node2)) {
			throw new NoSuchElementException("Någon av noderna " + node1 + " eller " + node2 + " finns inte med i kartan.");
		} 
		
		if (weight < 0) {
			throw new IllegalArgumentException("Den angivna vikten tillåts inte vara negativ");
		}
		
		if(getEdgeBetween(node1, node2) != null || getEdgeBetween(node2, node1) != null) {
			throw new IllegalStateException ("Det finns redan en förbindelse mellan " + node1 + " och " + node2 + ".");
		}
		
		locations.get(node1).add(new Edge<>(name, node2, weight));
		locations.get(node2).add(new Edge<>(name, node1, weight));
	}
	
	@Override
    public void disconnect(T node1, T node2) {
		if (!getNodes().contains(node1) || !getNodes().contains(node2)) {
			throw new NoSuchElementException("Någon av noderna " + node1 + " eller " + node2 + " finns inte med i kartan.");
		}	
		
    	if (getEdgeBetween(node1, node2) == null || getEdgeBetween(node2, node1) == null) {
    		throw new IllegalStateException("Det finns ingen koppling mellan " + node1 + " och " + node2 + " ");
    	}
	
	    locations.get(node1).remove(getEdgeBetween(node1, node2));
	    locations.get(node2).remove(getEdgeBetween(node2, node1));
    	
    }
	
	@Override
	public void setConnectionWeight(T node1, T node2, int weight) {
		if(weight < 0) {
			throw new IllegalArgumentException("Den angivna vikten tillåts inte vara negativ.");
		}

    	if (getEdgeBetween(node1, node2) == null || getEdgeBetween(node2, node1) == null) {
    		throw new NoSuchElementException("Det finns ingen koppling mellan " + node1 + " och " + node2 + " ");
    	}
    	
		if (!getNodes().contains(node1) || !getNodes().contains(node2)) {
			throw new NoSuchElementException("Någon av noderna " + node1 + " eller " + node2 + " finns inte med i kartan.");
		} 
		
		getEdgeBetween(node1, node2).setWeight(weight);
		getEdgeBetween(node2, node1).setWeight(weight);
    	
    }
	
	@Override
	public Set<T> getNodes(){
    	Set<T> nodes = locations.keySet();
    	return nodes;
    }
    
	public  Collection<Edge<T>> getEdgesFrom(T node){
    	if (!getNodes().contains(node)){
    		throw new NoSuchElementException("noden " + node + "finns inte med i kartan");
    	}
    	
    	return Collections.unmodifiableSet(locations.get(node));
    	
    }
    
    @Override
    public Edge<T> getEdgeBetween(T node1, T node2){
		if (!getNodes().contains(node1) || !getNodes().contains(node2)) {
			throw new NoSuchElementException("Någon av noderna " + node1 + " eller " + node2 + " finns inte med i kartan.");
		} 
		
		for (Edge<T> edge: locations.get(node1)) {
			if (edge.getDestination().equals(node2)) {
				return edge;
			}
		}
		return null;
    
    }
    
    @Override
    public boolean pathExists(T from, T to) {
		if (!getNodes().contains(from) || !getNodes().contains(to)) {
			return false;
		} 
		
    	Set<T> visited = new HashSet<>();
    	recursiveVisitAll(from, to, visited);
    	return visited.contains(to);
    }
    
    private boolean recursiveVisitAll(T from, T to, Set<T> visited) {
    	visited.add(from);
    	if(from.equals(to)) {
    		return true;
    	}
    	for (Edge<T> edge : locations.get(from)) {
    		if (!visited.contains(edge.getDestination())){
    			if(recursiveVisitAll(edge.getDestination(), to, visited)) {
    				return true;
    			}
    			
    		}
    	}
    	return false;
    }

    @Override
    public List<Edge<T>> getPath(T from, T to) {
        if (!pathExists(from, to)) {
            return null;
        }
        
        Map<T, Double> dist = initializeDistances();
        Map<T, T> prev = new HashMap<>();
        Set<T> queue = new HashSet<>(getNodes());
        
        dijkstra(from, to, dist, prev, queue);
        
        return reconstructPath(from, to, prev);
    }

    private Map<T, Double> initializeDistances() {
        Map<T, Double> dist = new HashMap<>();
        for (T v : getNodes()) {
            dist.put(v, Double.POSITIVE_INFINITY);
        }
        return dist;
    }

    private void dijkstra(T from, T to, Map<T, Double> dist, Map<T, T> prev, Set<T> queue) {
        dist.put(from, 0.0);
        
        while (!queue.isEmpty()) {
            T u = getClosestNode(queue, dist);
            queue.remove(u);
            
            if (u.equals(to)) {
                break;
            }
            
            relaxNeighbors(u, dist, prev, queue);
        }
    }

    private T getClosestNode(Set<T> queue, Map<T, Double> dist) {
        T closest = null;
        double minDist = Double.POSITIVE_INFINITY;
        
        for (T node : queue) {
            double d = dist.get(node);
            if (d < minDist) {
                closest = node;
                minDist = d;
            }
        }
        return closest;
    }

    private void relaxNeighbors(T u, Map<T, Double> dist, Map<T, T> prev, Set<T> queue) {
        for (Edge<T> edge : locations.get(u)) {
            T v = edge.getDestination();
            if (queue.contains(v)) {
                double alt = dist.get(u) + edge.getWeight();
                if (alt < dist.get(v)) {
                    dist.put(v, alt);
                    prev.put(v, u);
                }
            }
        }
    }

    private List<Edge<T>> reconstructPath(T from, T to, Map<T, T> prev) {
        LinkedList<Edge<T>> path = new LinkedList<>();
        T current = to;
        while (current != null) {
            T next = prev.get(current);
            if (next != null) {
                Edge<T> edge = getEdgeBetween(next, current);
                path.addFirst(edge);
            }
            current = next;
        }
        return path;
    }
		
 
	public String toString() {
		StringBuilder sb = new StringBuilder();
		
		for(Map.Entry<T, Set<Edge<T>>> kv : locations.entrySet()) {
			sb.append(kv.getKey()).append(": ").append(kv.getValue()).append("\n");
		}
		
		return sb.toString();
	}
}



