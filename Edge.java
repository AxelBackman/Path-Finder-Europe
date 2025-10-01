import java.util.Objects;

public class Edge<T> {
	
	private final String name;
	private final T destination;
	private int weight;
	
	
	public Edge(String name, T destination, int weight) {
		this.name = Objects.requireNonNull(name);
		this.weight = Objects.requireNonNull(weight);
		this.destination = Objects.requireNonNull(destination);
	}
	
	public String getName() {
		return name;
	}
	
	public T getDestination() {
		return destination;
	}
	
	public int getWeight() {
		return weight;
	}
	
	public void setWeight(int newWeight) {
		if(newWeight < 0) {
			throw new IllegalArgumentException();
		} else {
			weight = newWeight;
		}
		
	}
	
	public String toString() {
		StringBuilder sb = new StringBuilder();
		
		sb.append("till " + destination).append(" med " + name).append(" tar " + weight);
		
		return sb.toString();
	}

}
