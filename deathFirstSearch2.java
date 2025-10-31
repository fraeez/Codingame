import java.util.*;
import java.io.*;
import java.math.*;

import javax.print.attribute.HashAttributeSet;

/**
 * Auto-generated code below aims at helping you parse
 * the standard input according to the problem statement.
 **/
class Player {

	public static void main(String args[]) {
		Scanner in = new Scanner(System.in);
		int N = in.nextInt(); // the total number of nodes in the level, including the gateways
		List<Node> graph = new ArrayList<Node>(N);
		for(int i = 0; i < N; i++) {
			graph.add(new Node(i));
		}
		int L = in.nextInt(); // the number of links
		int E = in.nextInt(); // the number of exit gateways
		List<Node> gateway = new ArrayList<Node>(E);
		for (int i = 0; i < L; i++) {
			int N1 = in.nextInt(); // N1 and N2 defines a link between these nodes
			int N2 = in.nextInt();
			graph.get(N1).linkedNodes.add(graph.get(N2));
			graph.get(N2).linkedNodes.add(graph.get(N1));
		}
		for (int i = 0; i < E; i++) {
			int EI = in.nextInt(); // the index of a gateway node
			graph.get(EI).type = NodeType.GATEWAY;
			gateway.add(graph.get(EI));
		}

		List<Node> nodeWith2Exits = new ArrayList<Node>();
		for(Node n: gateway) {
			for(Node son: n.linkedNodes) {
				for(Node s: son.linkedNodes) {
					if(s.type.equals(NodeType.GATEWAY) && !s.equals(n) && !nodeWith2Exits.contains(son)) {
						nodeWith2Exits.add(son);
					}
				}
			}
		}


		// game loop
		while (true) {
			int SI = in.nextInt(); 
			graph.get(SI).distanceMinToSkynet = 0;
			setDistance(graph.get(SI));
			Node node1 = null;
			Node node2 = null;
			// Si on est à 1 d'un noeud, on coupe.
			for(Node n: gateway) {
				for(Node son: n.linkedNodes) {
					if(son.distanceMinToSkynet == 0) {
						node1 = son;
						node2 = n;
					}
				}
			}
			//Sinon, on recherche le noeud ayant pointant vers 2 sorties le plus proche.
			if(node1 == null) {
				if(!nodeWith2Exits.isEmpty()) {
					int minDistance = 501;
					System.err.println(nodeWith2Exits);
					//Calcule de la longeur du chemin critique le plus court pour aller de notre position à la node.
					for(Node n : nodeWith2Exits) {
						boolean isCritique = cheminCritique(n);
						if(isCritique) {
							node2 = n;
							System.err.println("critique: " + isCritique);
							for(Node node: node2.linkedNodes) {
								if(node.type.equals(NodeType.GATEWAY)) {
									node1 = node;
									break;
								}
							}
						}
					}	
				}
			}
			
			//Sinon, on coupe un lien au pif
			if(node1 == null){
				System.err.println("au pif");
				for(Node n: gateway) {
					System.err.println("gateways: "  + n);
					for(Node son: n.linkedNodes) {
						System.err.println(son);
						node1 = n;
						node2 = son;
						break;
					}
				}
			}


			node1.linkedNodes.remove(node2);
			node2.linkedNodes.remove(node1);
			if(nodeWith2Exits.contains(node2)) {
				nodeWith2Exits.remove(node2);
			}
			System.out.println(node1.number + " " + node2.number);
		}
	}

	private static boolean cheminCritique(Node n) {
		Deque<Node> file = new ArrayDeque<Node>();
		List<Node> nodeVisited = new ArrayList<Node>();
		nodeVisited.add(n);
		file.push(n);
		while(!file.isEmpty()) {
			Node d = file.poll();
			System.err.println(d);
			if(d.distanceMinToSkynet == 1) {
				return true;
			}
			for(Node son: d.linkedNodes) {
				if(!nodeVisited.contains(son)) {
					nodeVisited.add(son);
					if(son.type.equals(NodeType.NORMAL)) {
						for(Node s: son.linkedNodes) {
							if(s.type.equals(NodeType.GATEWAY)) {
								file.push(son);
							}
						}
					}
				}
			}
		}
		return false;
	}

	private static void setDistance(Node parent) {
		Deque<Node> file = new ArrayDeque<Node>();
		List<Node> nodeVisited = new ArrayList<Node>();
		nodeVisited.add(parent);
		file.push(parent);
		while(!file.isEmpty()) {
			Node d = file.poll();
			for(Node son: d.linkedNodes) {
				if(!nodeVisited.contains(son)) {
					son.distanceMinToSkynet = d.distanceMinToSkynet + 1;
					nodeVisited.add(son);
					file.push(son);
				}
			}
		}
	}
}

enum NodeType {GATEWAY,NORMAL,SKYNET};

class Node {
	int distanceMinToSkynet = 501;
	int number;
	NodeType type;
	List<Node> linkedNodes;

	public Node(int number) {
		this.number = number;
		this.type = NodeType.NORMAL;
		this.linkedNodes = new ArrayList<Node>();
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Node [distanceToNearestExit=" + distanceMinToSkynet
				+ ", number=" + number + ", type=" + type + "]";
	}

	@Override
	public boolean equals(Object obj) {
		Node data = (Node) obj;
		return data.number == this.number;
	}
}




