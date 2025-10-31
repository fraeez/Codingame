import java.util.*;
import java.io.*;
import java.math.*;

/**
 * Auto-generated code below aims at helping you parse the standard input
 * according to the problem statement.
 **/
class Player {

	public static void main(String args[]) {
		Scanner in = new Scanner(System.in);
		int M = in.nextInt(); // the amount of motorbikes to control
		int V = in.nextInt(); // the minimum amount of motorbikes that must
								// survive
		List<String> stringInput = new ArrayList<String>(4);
		stringInput.add(in.next()); // L0 to L3 are lanes of the road. A dot
									// character . represents a safe space, a
									// zero 0 represents a hole in the road.
		stringInput.add(in.next());
		stringInput.add(in.next());
		stringInput.add(in.next());

		Road road = new Road(stringInput, M, V);

		// game loop
		while (true) {

			int S = in.nextInt(); // the motorbikes' speed
			road.setSpeed(S);
			List<String> outputs = new ArrayList<String>();

			for (int i = 0; i < M; i++) {
				int X = in.nextInt(); // x coordinate of the motorbike
				int Y = in.nextInt(); // y coordinate of the motorbike
				int A = in.nextInt(); // indicates whether the motorbike is
										// activated "1" or detroyed "0"
				if (A == 0) {
					road.motos.get(i).state = StateMoto.DESTROYED;
				}
				road.motos.get(i).position = new Coordinates(X, Y);
				road.motos.get(i).outputs = road.getPossibleOutput(road.motos.get(i));
				System.err.println(road.motos.get(i));
				System.err.println(road.motos.get(i).outputs);
				outputs.addAll(road.motos.get(i).outputs);
			}
			
			outputs = priorizeOutput(outputs, road.getNbMotoActive());

			if (outputs.size() == 1) {
				road.currentAction.add(outputs.get(0));
				System.out.println(road.currentAction.pollFirst());
			} else {
				// need to simulate
				System.out.println(simulateNextTurn(new Road(road), outputs));
			}
		}

		// Write an action using System.out.println()
		// To debug: System.err.println("Debug messages...");

		// A single line containing one of 6 keywords: SPEED, SLOW, JUMP, WAIT,
		// UP, DOWN.
	}

	private static List<String> priorizeOutput(List<String> outputs, int nbMotosActives) {
		List<String> priorizedOututs = new ArrayList<String>();
		java.util.Collections.sort(outputs);
		boolean isJump = false;
		if(outputs.contains("JUMP")) {
			priorizedOututs.add("JUMP");
			isJump = true;
		}
		if(Collections.frequency(outputs, "UP") == nbMotosActives) {
			priorizedOututs.add("UP");
		}
		if(Collections.frequency(outputs, "DOWN") == nbMotosActives) {
			priorizedOututs.add("DOWN");
		}
		outputs.removeAll(priorizedOututs);
		
		Map<String, Integer> frequency = new HashMap<String, Integer>();
		
		int freq = Collections.frequency(outputs, "SPEED");
		if(freq != 0) frequency.put("SPEED",freq);
		freq = Collections.frequency(outputs, "SLOW");
		if(freq != 0) frequency.put("SLOW", freq);
		freq = Collections.frequency(outputs, "WAIT");
		if(freq != 0) frequency.put("WAIT", freq);
		List<String> list = new ArrayList<String>(frequency.keySet());
		Collections.sort(list, new Comparator<String>() {
		    @Override
		    public int compare(String x, String y) {
		        return frequency.get(y) - frequency.get(x);
		    }
		});
		priorizedOututs.addAll(isJump? 1: 0, list);
		
		return priorizedOututs;
		
	}

	private static String simulateNextTurn(Road road, List<String> outputs) {
		Node racine = new Node(new Road(road), outputs);
		int max = 0;
		String bestPlay = "";
		for (String output : racine.outputs) {
			System.err.println("outputEnCours: " + output);
			racine.road.currentAction.add(output);
			Node nodeChild = new Node(new Road(racine.road));
			simulateGame(nodeChild.road, output);
			List<String> newOutputs = new ArrayList<String>();
			for (Moto moto : nodeChild.road.motos) {
				if(moto.state.equals(StateMoto.ACTIVE)) {
					moto.outputs = nodeChild.road.getPossibleOutput(moto);
					newOutputs.addAll(moto.outputs);
				}
			}
			newOutputs = priorizeOutput(newOutputs, nodeChild.road.getNbMotoActive());
			nodeChild.outputs = newOutputs;
			int value = max(nodeChild, 1);
			if(value > max) {
				max = value;
				bestPlay = output;
			}
			else {
				racine.road.currentAction.pollLast();
			}
		}
		return bestPlay;
	}
	
	private static int max(Node node, int currentDepth) {
		int max = 0;
		System.err.println("road: " + node.road);
		System.err.println("outputPossibles: " + node.outputs);
		if (node.road.isGameOver() || node.outputs.isEmpty()) {
			System.err.println("Mauvais choix, on retourne 0");
			return 0;
		} else if(currentDepth == 3) {
			return evaluation(node);
		} else {
			for (String output : node.outputs) {
				System.err.println("outputEnCours: " + output);
				node.road.currentAction.add(output);
				Node nodeChild = new Node(new Road(node.road));
				simulateGame(nodeChild.road, output);
				List<String> newOutputs = new ArrayList<String>();
				for (Moto moto : nodeChild.road.motos) {
					moto.outputs = nodeChild.road.getPossibleOutput(moto);
					newOutputs.addAll(moto.outputs);
				}
				newOutputs = priorizeOutput(newOutputs, nodeChild.road.getNbMotoActive());
				nodeChild.outputs = newOutputs;
				int value = max(nodeChild, currentDepth + 1);
				System.err.println(output);
				System.err.println(value);
				if(value > max) {
					max = value;
				}
				else {
					node.road.currentAction.pollLast();
				}
			}
			return max;
		}
	}

	private static int evaluation(Node node) {
		int result = 0;
		if(node.road.isGameWon()) {
			result+=10000;
		}
		for(Moto moto: node.road.motos) {
			if(moto.state.equals(StateMoto.ACTIVE)) {
				result += 1000 + (moto.position.x * 20);
			}
		}
		result += (node.outputs.size()*10);
		return result;
	}

	private static void simulateGame(Road road, String output) {
		switch (output) {
		case "SPEED":
			road.addSpeed();
			road.updateState();
			break;
		case "SLOW":
			road.decreaseSpeed();
			road.updateState();
			break;
		case "UP":
			road.updateState();
			road.setUp();
			break;
		case "DOWN":
			road.updateState();
			road.setDown();
			break;
		default: 
			road.updateState();
			break;
		}
		road.setNewPosition();
	}

}

class Node {
	Node parent;
	Road road;
	List<String> outputs;
	int value;

	public Node(Road road, List<String> outputs) {
		this.road = new Road(road);
		this.outputs = outputs;
	}

	public Node(Road road) {
		this.road = new Road(road);
	}

	public Node(Road road, List<String> outputs, Node parent) {
		this(road, outputs);
		this.parent = parent;
	}
}

class Voie {
	List<Hole> holes;
	int numero;

	public Voie(int numero) {
		this.numero = numero;
		holes = new ArrayList<Hole>();
	}

	public Voie(Voie voieClone) {
		this.numero = voieClone.numero;
		this.holes = new ArrayList<Hole>();
		for (Hole hole : voieClone.holes) {
			this.holes.add(new Hole(hole));
		}
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Voie " + numero + ": " + holes;
	}

	public boolean isAHole(int position) {
		for (Hole hole : holes) {
			if (hole.positionDebut <= position && position <= hole.positionFin) {
				return true;
			}
		}
		return false;
	}

	public Hole getNextHole(int x) {
		for (Hole hole : holes) {
			if (hole.positionDebut > x) {
				return hole;
			}
		}
		return null;
	}
}

class Hole {
	int positionDebut;
	int positionFin;
	int longeur;

	public Hole(int positionDebut, int positionFin) {
		this.positionDebut = positionDebut;
		this.positionFin = positionFin;
		longeur = positionFin - positionDebut;
	}

	public Hole(Hole hole) {
		this.positionDebut = hole.positionDebut;
		this.positionFin = hole.positionFin;
		longeur = positionFin - positionDebut;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Hole [positionDebut=" + positionDebut + ", positionFin="
				+ positionFin + ", longeur=" + longeur + "]";
	}

}

class Road {
	Voie[] voies;
	List<Moto> motos;
	Deque<String> currentAction;
	int V;
	int LONGUEUR_PONT;

	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Road [motos=" + motos + "]";
	}

	public boolean isOnHole(Moto moto, Voie voie) {
		for(Hole hole: voie.holes) {
			if(hole.positionDebut <= moto.position.x + moto.vitesse && hole.positionFin > moto.position.x) {
				return true;
			}
		}
		return false;
	}

	public int getNbMotoActive() {
		int count = 0;
		for(Moto moto:motos) {
			if(moto.state.equals(StateMoto.ACTIVE)) count++;
		}
		return count;
	}

	public Road(Road road) {
		this.voies = new Voie[4];
		this.LONGUEUR_PONT = road.LONGUEUR_PONT;
		this.V = road.V;
		this.motos = new ArrayList<Moto>();
		for (Voie voieClone : road.voies) {
			voies[voieClone.numero] = new Voie(voieClone);
		}
		for (Moto motoClone : road.motos) {
			motos.add(new Moto(motoClone));
		}
		this.currentAction = new ArrayDeque<String>();
		for (String s: road.currentAction) {
			this.currentAction.add(s);
		}

	}

	public boolean isGameWon() {
		int nbMotoFinished = 0;
		for (Moto moto : motos) {
			if (moto.position.x > this.LONGUEUR_PONT) {
				if (++nbMotoFinished >= V)
					return true;
			}
		}
		return false;
	}

	public boolean isGameOver() {
		int nbMotoDead = 0;
		for (Moto moto : motos) {
			if (moto.state.equals(StateMoto.DESTROYED)) {
				if (++nbMotoDead > this.motos.size() - V)
					return true;
			}
		}
		return false;
	}

	public void setNewPosition() {
		for (Moto moto : motos) {
			moto.position.x += moto.vitesse;
		}
	}

	public void setDown() {
		for (Moto moto : motos) {
			moto.position.y++;
		}
	}

	public void setUp() {
		for (Moto moto : motos) {
			moto.position.y--;
		}
	}
	
	public void updateState() {
		for (Moto moto : motos) {
			if(moto.state.equals(StateMoto.ACTIVE)) {
				Hole nextHole = voies[moto.position.y].getNextHole(moto.position.x);
				if(nextHole !=null) {
					switch(currentAction.peekLast()) {
					case "JUMP":
						if(isJumpKo(moto, voies[moto.position.y])) {
							moto.state = StateMoto.DESTROYED;
						}
						break;
					case "UP":
						Hole nextHoleTop = voies[moto.position.y-1].getNextHole(moto.position.x);
						if(nextHole.positionDebut < moto.position.x + moto.vitesse || (nextHoleTop != null && nextHoleTop.positionDebut <= moto.position.x + moto.vitesse)) {
							moto.state = StateMoto.DESTROYED;
						}
						break;
					case "DOWN":
						Hole nextHoleDown = voies[moto.position.y+1].getNextHole(moto.position.x);
						if(nextHole.positionDebut < moto.position.x + moto.vitesse || (nextHoleDown != null && nextHoleDown.positionDebut <= moto.position.x + moto.vitesse)) {
							moto.state = StateMoto.DESTROYED;
						}
						break;
					default :
						if(nextHole.positionDebut <= moto.position.x + moto.vitesse) {
							moto.state = StateMoto.DESTROYED;
						}
						break;
					}
				}
			}
		}
	}

	private boolean isJumpKo(Moto moto, Voie voie) {
		for(Hole hole: voie.holes) {
			if(hole.positionDebut <= moto.position.x + moto.vitesse && hole.positionFin > moto.position.x + moto.vitesse) {
				return true;
			}
		}
		return false;
	}

	public void decreaseSpeed() {
		for (Moto moto : motos) {
			moto.vitesse--;
		}
	}

	public void addSpeed() {
		for (Moto moto : motos) {
			moto.vitesse++;
		}
	}

	public Road(List<String> stringInput, int nbMoto, int V) {
		this.V = V;
		this.LONGUEUR_PONT = stringInput.get(0).length();
		this.currentAction = new ArrayDeque<String>();
		voies = new Voie[4];
		for (int i = 0; i < stringInput.size(); i++) {
			voies[i] = new Voie(i);
			for (int j = 0; j < stringInput.get(i).length(); j++) {
				if (stringInput.get(i).substring(j, j + 1).equals("0")) {
					int positionDepart = j;
					boolean endOfHoleFound = false;
					while (!endOfHoleFound) {
						j++;
						if (stringInput.get(i).substring(j, j + 1).equals(".")) {
							voies[i].holes.add(new Hole(positionDepart, j));
							endOfHoleFound = true;
						}
					}
				}
			}
			System.err.println(voies[i]);
		}
		motos = new ArrayList<Moto>(nbMoto);
		for (int i = 0; i < nbMoto; i++) {
			motos.add(new Moto(new Coordinates(0, 0)));
		}
	}

	public void setSpeed(int speed) {
		for (Moto moto : motos) {
			moto.vitesse = speed;
		}
	}

	public List<String> getPossibleOutput(Moto moto) {
		List<String> output = new ArrayList<String>();
		if (moto.state.equals(StateMoto.DESTROYED)) {
			return output;
		}
		Hole nextHole = voies[moto.position.y].getNextHole(moto.position.x);
		if (speedingIsMandatory(moto, nextHole)) {
			output.add("SPEED");
			return output;
		}
		if (speedingIsPossible(moto, nextHole)) {
			output.add("SPEED");
		}
		if (waitIsPossible(moto, nextHole)) {
			output.add("WAIT");
		}
		if (slowingIsPossible(moto, nextHole)) {
			output.add("SLOW");
		}
		if (upIsPossible(moto, nextHole)) {
			output.add("UP");
		}
		if (downIsPossible(moto, nextHole)) {
			output.add("DOWN");
		}
		if(jumpIsPossible(moto, nextHole)) {
			output.add("JUMP");
		}
		return output;
	}

	private boolean jumpIsPossible(Moto moto, Hole nextHole) {
		if(nextHole != null && nextHole.positionDebut > moto.position.x && nextHole.positionFin <= moto.position.x + moto.vitesse) {
			return true;
		}
		return false;
	}

	private boolean waitIsPossible(Moto moto, Hole nextHole) {
		if (nextHole == null)
			return true;
		return moto.vitesse > 0 && moto.position.x + moto.vitesse < nextHole.positionDebut;
	}

	private boolean slowingIsPossible(Moto moto, Hole nextHole) {
		if (isElementInLastMoove(currentAction, "SPEED"))
			return false;
		if (nextHole == null)
			return true;
		return moto.vitesse > 0
				&& moto.position.x + moto.vitesse - 1 < nextHole.positionDebut;
	}

	private boolean isElementInLastMoove(Deque<String> currentAction,
			String e) {
		Iterator<String> it = currentAction.descendingIterator();
		while(it.hasNext()) {
			String s = it.next();
			if(s.equals(e)) return true;
			if(s.equals("JUMP") || s.equals("UP") || s.equals("DOWN")) return false;
		}
		return false;
	}

	private boolean speedingIsPossible(Moto moto, Hole nextHole) {
		if (isElementInLastMoove(currentAction, "SLOW"))
			return false;
		if (nextHole == null)
			return true;
		return moto.vitesse < 50
				&& moto.position.x + moto.vitesse + 1 < nextHole.positionDebut;
	}

	private boolean speedingIsMandatory(Moto moto, Hole nextHole) {
		int vitesse = moto.vitesse;
		if (nextHole == null)
			return false;
		if (moto.vitesse >= nextHole.longeur)
			return false;
		else {
			// Quelle sera notre position une fois la vitesse minimal atteinte?
			int distance = 0;
			while (vitesse <= nextHole.longeur) {
				distance += ++vitesse;
			}
			distance += moto.position.x;
			if (distance < nextHole.positionDebut
					&& distance + nextHole.longeur >= nextHole.positionDebut)
				return true;
			return false;
		}
	}

	// private boolean isJumpPossible(Moto moto) {
	// if(voies[moto.position.y].isAHole(moto.position.x + moto.vitesse)) {
	// return false;
	// }
	// return true;
	// }

	private boolean downIsPossible(Moto moto, Hole nextHole) {
		if(currentAction.peekLast() == "UP" && moto.vitesse != 0) return false;
		if (moto.position.y == 3)
			return false;
		if (nextHole == null || nextHole.positionDebut > moto.position.x + moto.vitesse - 1) {
			return !isOnHole(moto, voies[moto.position.y+1]);
		}
		return false;
	}

	private boolean upIsPossible(Moto moto, Hole nextHole) {
		if(currentAction.peekLast() == "DOWN" && moto.vitesse != 0) return false;
		if (moto.position.y == 0)
			return false;
		if (nextHole == null || nextHole.positionDebut > moto.position.x + moto.vitesse - 1) {
			return !isOnHole(moto, voies[moto.position.y-1]);
		}
		return false;
	}
}

enum StateMoto {
	DESTROYED, ACTIVE
};

enum Choix {
	SPEED, SLOW, JUMP, WAIT, UP, DOWN
};

class Moto {
	Coordinates position;
	int vitesse;
	List<String> outputs;
	StateMoto state = StateMoto.ACTIVE;

	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Moto [position=" + position + ", vitesse=" + vitesse
				+ ", state=" + state + "]";
	}

	public Moto(Coordinates coordinates) {
		this.position = coordinates;
		this.vitesse = 0;
		this.outputs = new ArrayList<String>();
	}

	public Moto(Moto motoClone) {
		this.position = new Coordinates(motoClone.position);
		this.vitesse = motoClone.vitesse;
		this.state = motoClone.state;
		this.outputs = new ArrayList<String>();
		for (String output : motoClone.outputs) {
			outputs.add(new String(output));
		}
	}
}

class Coordinates {
	public int x;
	public int y;

	public Coordinates(int x, int y) {
		this.x = x;
		this.y = y;
	}

	public Coordinates(Coordinates coordinates) {
		this.x = coordinates.x;
		this.y = coordinates.y;
	}

	@Override
	public boolean equals(Object obj) {
		Coordinates data = (Coordinates) obj;
		return (data.x == this.x && data.y == this.y);
	}

	@Override
	public String toString() {
		return "(" + x + "," + y + ")";
	}
}