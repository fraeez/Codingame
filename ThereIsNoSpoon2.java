import java.util.*;
import java.awt.geom.Area;
import java.io.*;
import java.math.*;

/**
 * The machines are gaining ground. Time to show them what we're really made of...
 **/
class Player {

	public static void main(String args[]) {
		Scanner in = new Scanner(System.in);
		int width = in.nextInt(); // the number of cells on the X axis
		int height = in.nextInt(); // the number of cells on the Y axis
		GameMap gameMap = new GameMap(height, width);
		in.nextLine();
		Map<Integer,Node> previousRow = new HashMap<Integer,Node>();
		for (int i = 0; i < height; i++) {
			Node previousCol = null;
			String line = in.nextLine(); // width characters, each either a number or a '.'
			for (int j = 0; j < width; j++) {
				String s = line.substring(j, j+1);
				if(!s.equals(".")) {
					Node node = new Node(new Coordinates(j,i), Integer.parseInt(s));
					gameMap.allNodes.add(node);
					gameMap.nodeToSimulate.add(node);
					if(previousCol != null) {
						node.left = previousCol;
						previousCol.right = node;
					}
					Node nodeUp = previousRow.get(node.position.x);
					if(nodeUp != null) {
						node.up = nodeUp;
						nodeUp.down = node;
					}
					previousRow.put(node.position.x, node);
					previousCol = node;
				}
			}
		}

		Deque<Node> nodeToCheck = new ArrayDeque<Node>(gameMap.allNodes);
		simulate(gameMap, nodeToCheck);
		while(!gameMap.outputs.isEmpty()) {
			System.out.println(gameMap.outputs.poll());
		}

		// Write an action using System.out.println()
		// To debug: System.err.println("Debug messages...");

	}

	private static boolean simulate(GameMap gameMap, Deque<Node> nodeToCheck) {
		if(nodeToCheck.isEmpty()) {
			if(!gameMap.nodeToSimulate.isEmpty()) {
				//Simulation
				Node currentNode = gameMap.nodeToSimulate.peek(); 
				List<Node> sons = gameMap.getAvailableLinkedNode(currentNode);
				List<Node> toCheck = new ArrayList<Node>();
				if(sons.contains(currentNode.right)) toCheck.add(currentNode.right);
				if(sons.contains(currentNode.down)) toCheck.add(currentNode.down);
				for(Node n: toCheck) {
					play(currentNode, n,gameMap);
					addAllSons(n, nodeToCheck);
					if(gameMap.isFullGraph(currentNode) && simulate(gameMap, nodeToCheck)) {
						return true;
					}
					nodeToCheck = new ArrayDeque<Node>();
					cancelPlay(gameMap, currentNode, n);
				}
				return false;
			}
			return gameMap.isFullGraph(gameMap.allNodes.iterator().next());
		}
		Node currentNode = nodeToCheck.poll();
		if(currentNode.nbLinkLeft != 0) {
			List<Node> sons = gameMap.getAvailableLinkedNode(currentNode);
			if(sons.size() == 1) {
				int lastIndex = nodeToCheck.size();
				Node n = sons.get(0);
				play(currentNode, n,gameMap);
				addAllSons(n, nodeToCheck);
				//return simulate(gameMap, nodeToCheck);
				if(simulate(gameMap, nodeToCheck)) {
					return true;
				}
				for(int i = lastIndex; i < nodeToCheck.size(); i++) {
					nodeToCheck.poll();
				}
				cancelPlay(gameMap, currentNode, n);
				return false;
			}
			else if(currentNode.nbLinkAvailable == currentNode.nbLinkLeft) {
				int lastIndex = nodeToCheck.size();
				for(Node n: sons) {
					play(currentNode, n,gameMap);
					addAllSons(n, nodeToCheck);
				}
				//return simulate(gameMap, nodeToCheck);
				if(simulate(gameMap, nodeToCheck)) {
					return true;
				}
				for(int i = lastIndex; i < nodeToCheck.size(); i++) {
					nodeToCheck.poll();
				}
				for(Node n: sons) {
					cancelPlay(gameMap, currentNode,n);
				}
				return false;
			}

			else if(sons.size()*2 - 1 == currentNode.nbLinkLeft) {

				int lastIndex = nodeToCheck.size();
				for(Node n: sons) {
					play(currentNode, n,gameMap);
					addAllSons(n, nodeToCheck);
				}
				nodeToCheck.add(currentNode);
				//return simulate(gameMap, nodeToCheck);
				if(simulate(gameMap, nodeToCheck)) {
					return true;
				}
				for(int i = lastIndex; i < nodeToCheck.size(); i++) {
					nodeToCheck.poll();
				}
				for(Node n: sons) {
					cancelPlay(gameMap, currentNode, n);
				}
				return false;
			}
			else return simulate(gameMap, nodeToCheck);
		}
		return simulate(gameMap, nodeToCheck);

	}

	private static void cancelPlay(GameMap gameMap, Node currentNode, Node n) {
		if(!gameMap.nodeToSimulate.contains(currentNode)) gameMap.nodeToSimulate.addFirst(currentNode);
		if(!gameMap.nodeToSimulate.contains(n)) gameMap.nodeToSimulate.addFirst(n);
		currentNode.nbLinkLeft++;
		n.nbLinkLeft++;
		currentNode.nbLinkAvailable++;
		n.nbLinkAvailable++;
		gameMap.links.remove(new Link(currentNode.position, n.position));
		currentNode.linkedNodes.remove(new Link(currentNode.position,n.position));
		n.linkedNodes.remove(new Link(currentNode.position,n.position));
		
		currentNode.sons.remove(n);
		n.sons.remove(currentNode);
		
		gameMap.outputs.pollLast();
	}

	private static void addAllSons(Node currentNode, Deque<Node> nodeToCheck) {
		if(currentNode.nbLinkLeft != 0 && !nodeToCheck.contains(currentNode)) nodeToCheck.add(currentNode);
		if(currentNode.up != null && currentNode.up.nbLinkLeft != 0 && !nodeToCheck.contains(currentNode.up)) nodeToCheck.add(currentNode.up);
		if(currentNode.down != null && currentNode.down.nbLinkLeft != 0 && !nodeToCheck.contains(currentNode.down)) nodeToCheck.add(currentNode.down);
		if(currentNode.left != null && currentNode.left.nbLinkLeft != 0 && !nodeToCheck.contains(currentNode.left)) nodeToCheck.add(currentNode.left);
		if(currentNode.right != null && currentNode.right.nbLinkLeft != 0 && !nodeToCheck.contains(currentNode.right)) nodeToCheck.add(currentNode.right);
	}

	private static void play(Node currentNode, Node node, GameMap gameMap) {
		if(--currentNode.nbLinkLeft == 0) gameMap.nodeToSimulate.remove(currentNode);
		if(--node.nbLinkLeft == 0) gameMap.nodeToSimulate.remove(node);
		gameMap.links.add(new Link(currentNode.position, node.position));
		currentNode.linkedNodes.add(new Link(currentNode.position,node.position));
		node.linkedNodes.add(new Link(currentNode.position,node.position));
		currentNode.sons.add(node);
		node.sons.add(currentNode);
		String s = currentNode.position.x + " " + currentNode.position.y + " " + node.position.x + " " + node.position.y + " 1";
		gameMap.outputs.add(s);
	}
}

class GameMap {
	List<Link> links;
	Deque <String> outputs;
	int width, height;
	Set<Node> allNodes;
	Deque<Node> nodeToSimulate;

	public GameMap(int height, int width) {
		this.links = new ArrayList<Link>();
		this.height = height;
		this.width = width; 
		this.outputs = new ArrayDeque<String>();
		this.allNodes = new HashSet<Node>();
		this.nodeToSimulate = new ArrayDeque<Node>();
	}

	public List<Node> getAvailableLinkedNode(Node currentNode) {
		List<Node> voisins = new ArrayList<Node>();
		currentNode.nbLinkAvailable = 0;
		if(isAvailable(currentNode, currentNode.up)) voisins.add(currentNode.up);
		if(isAvailable(currentNode, currentNode.down)) voisins.add(currentNode.down);
		if(isAvailable(currentNode, currentNode.left)) voisins.add(currentNode.left);
		if(isAvailable(currentNode, currentNode.right)) voisins.add(currentNode.right);
		return voisins;
	}

	private boolean isAvailable(Node currentNode, Node oNode) {
		if(oNode == null) return false;
		if(oNode.nbLinkLeft == 0) return false;
		if(isLinkBetween(currentNode, oNode)) return false;
		int nbLink = Collections.frequency(currentNode.linkedNodes, new Link(currentNode.position, oNode.position));
		if(nbLink == 2) return false;
		currentNode.nbLinkAvailable += (currentNode.nbLinkLeft == 1 || oNode.nbLinkLeft == 1) ? 1 : 2-nbLink;
		return true;
	}


	private boolean isLinkBetween(Node currentNode,Node oNode) {
		for(Link l : links) {
			if(currentNode.position.x == oNode.position.x) {
				int minY = Math.min(currentNode.position.y, oNode.position.y);
				int maxY = Math.max(currentNode.position.y, oNode.position.y);
				int minX = Math.min(l.start.x, l.end.x);
				int maxX = Math.max(l.start.x, l.end.x);
				if(l.start.y == l.end.y && minY < l.start.y && maxY > l.start.y && minX < currentNode.position.x && maxX > currentNode.position.x) {
					return true;
				}
			}
			else {
				int minX = Math.min(currentNode.position.x, oNode.position.x);
				int maxX = Math.max(currentNode.position.x, oNode.position.x);
				int minY = Math.min(l.start.y, l.end.y);
				int maxY = Math.max(l.start.y, l.end.y);
				if(l.start.x == l.end.x && minX < l.start.x && maxX > l.start.x && minY < currentNode.position.y && maxY > currentNode.position.y) {
					return true;
				}
			}
		}
		return false;
	}

	public boolean isFullGraph(Node racine) {
		Deque<Node> toVisit = new ArrayDeque<Node>();
		List<Node> visited = new ArrayList<Node>();

		if(racine.nbLinkLeft!=0) {
			return getAvailableLinkedNode(racine).size() != 0;
		}
		visited.add(racine);
		toVisit.addAll(racine.sons);

		while(!toVisit.isEmpty()) {
			Node n = toVisit.poll();
			if(n.nbLinkLeft!=0) {
				return getAvailableLinkedNode(n).size() != 0;
			}
			if(!visited.contains(n)) visited.add(n);
			for(Node s: n.sons) {
				if(!visited.contains(s)) toVisit.add(s);
			}
		}
		return visited.size() == allNodes.size();
	}
}


class Link {
	Coordinates start;
	Coordinates end;



	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Link [start=" + start + ", end=" + end + "]";
	}

	public Link(Coordinates start, Coordinates end) {
		super();
		this.start = start;
		this.end = end;
	}

	public Link(Link k) {
		this.start = new Coordinates(k.start);
		this.end = new Coordinates(k.end);
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((end == null) ? 0 : end.hashCode());
		result = prime * result + ((start == null) ? 0 : start.hashCode());
		return result;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Link other = (Link) obj;
		if (end == null) {
			return start == null;
		}
		if (start == null) return false;
		if(start.equals(other.start) && end.equals(other.end)) return true;
		if(start.equals(other.end) && end.equals(other.start)) return true;
		return false;
	}
}

class Node {
	Coordinates position;
	List<Link> linkedNodes;
	List<Node> sons;
	int nbLinkLeft;
	int nbLinkAvailable;
	Node up = null;
	Node down = null;
	Node left = null;
	Node right = null;

	public Node(Coordinates position, int nbLink) {
		super();
		this.position = position;
		this.nbLinkLeft = nbLink;
		this.linkedNodes = new ArrayList<Link>();
		this.sons = new ArrayList<Node>();
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Node [position=" + position + ", nbLinkLeft=" + nbLinkLeft + ", nbLinkAvailable=" + nbLinkAvailable 
				+ ", up=" + (up != null ? up.position.toString() : "null") + ", down=" + (down != null ? down.position.toString() : "null") + ", left=" 
				+ (left != null ? left.position.toString():"null") + ", right=" + (right != null ? right.position.toString():"null") + "]";
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((position == null) ? 0 : position.hashCode());
		return result;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Node other = (Node) obj;
		if (position == null) {
			if (other.position != null)
				return false;
		} else if (!position.equals(other.position))
			return false;
		return true;
	}





}

class Coordinates {
	public int x;
	public int y;

	public Coordinates (int x, int y) {
		this.x = x;
		this.y = y;
	}

	public Coordinates (Coordinates coordinates) {
		this.x = coordinates.x;
		this.y = coordinates.y;
	}


	/* (non-Javadoc)
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + x;
		result = prime * result + y;
		return result;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Coordinates other = (Coordinates) obj;
		if (x != other.x)
			return false;
		if (y != other.y)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "(" + x + "," + y + ")";
	}
}