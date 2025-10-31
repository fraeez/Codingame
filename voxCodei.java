import java.util.*;
import java.io.*;
import java.math.*;

/**
 * Auto-generated code below aims at helping you parse
 * the standard input according to the problem statement.
 **/
class Player {

	public static void main(String args[]) {
		Scanner in = new Scanner(System.in);
		int width = in.nextInt(); // width of the firewall grid
		int height = in.nextInt(); // height of the firewall grid
		Case[][] grille = new Case[width][height];
		in.nextLine();
		int node = 0;
		for (int i = 0; i < height; i++) {
			String mapRow = in.nextLine(); // one line of the firewall grid
			for(int j = 0; j < width; j++) {
				String s = mapRow.substring(j, j+1);
				switch(s) {
				case ".":
					grille[j][i] = new Case(TypeCase.EMPTY, new Coordinates(j,i));
					break;
				case "@":
					grille[j][i] = new Case(TypeCase.NODE, new Coordinates(j,i));
					node++;
					break;
				case "#":
					grille[j][i] = new Case(TypeCase.INDESCTRUCTIBLE_NODE, new Coordinates(j,i));
					break;
				}
			}
		}



		Deque<String> actions = null;
		// game loop
		while (true) {
			int rounds = in.nextInt(); // number of rounds left before the end of the game
			int bombs = in.nextInt(); // number of bombs left 
			if(actions == null) {
				Case currentCase = getOptimalPosition(grille,rounds,bombs);
				Case clone = (Case) currentCase.clone(); 
				Case[][] grilleCloned = new Case[width][height];
				for(int i = 0; i < grille.length; i++) {
					for(int j = 0; j < grille[0].length; j++) {
						grilleCloned[i][j] = grille[i][j].clone();
					}
				}
				actions = simulateNextTurns(grilleCloned,clone,bombs,rounds,node, new ArrayDeque<String>());
				while(actions == null) {
					currentCase.type = TypeCase.CHECKED_CASE;
					currentCase = getOptimalPosition(grille,rounds,bombs);
					System.err.println("currentCase:" +  currentCase);
					grilleCloned = grille.clone();
					clone = (Case) currentCase.clone(); 
					actions = simulateNextTurns(grilleCloned,clone,bombs,rounds,node, new ArrayDeque<String>());
					System.err.println(actions);
				}
			}
			
			System.out.println(actions.isEmpty() ? "WAIT" : actions.poll());
			
		}
	}

	private static Case getOptimalPosition(Case[][] grille, int turns, int bombs) {
		Case caseToReturn = null;
		int nbNodeMax = 0;

		for(int i = 0; i < grille.length; i++) {
			for(int j = 0; j < grille[0].length; j++) {
				int nbBomb = getNbNode(grille, i, j);
				if(nbBomb > nbNodeMax) {
					nbNodeMax = nbBomb;
					caseToReturn = grille[i][j];
				}
			}
		}
		return caseToReturn;
	}

	private static Deque<String> simulateNextTurns(Case[][] grille, Case currentCase, int bomb, int turns, int node, Deque<String> actions) {
		while(bomb != 0 && turns != 0) {
			if(currentCase != null && currentCase.type.equals(TypeCase.EMPTY)) {
				int i = currentCase.position.x;
				int j = currentCase.position.y;
				actions.add(i + " " + j);
				grille[i][j].type = TypeCase.BOMB;
				grille[i][j].count = 3;
				for(int x = i+1; x < Math.min(i+4, grille.length); x++) {
					if(grille[x][j].type.equals(TypeCase.NODE)) {
						grille[x][j].type = TypeCase.WILL_BE_DESTROYED;
						grille[x][j].count = 3;
					}
				}
				for(int x = j+1; x < Math.min(j+4, grille[0].length); x++) {
					if(grille[i][x].type.equals(TypeCase.NODE)) {
						grille[i][x].type = TypeCase.WILL_BE_DESTROYED;
						grille[i][x].count = 3;
					}
				}
				for(int x = i-1; x > Math.max(i-4, -1); x--) {
					if(grille[x][j].type.equals(TypeCase.NODE)) {
						grille[x][j].type = TypeCase.WILL_BE_DESTROYED;
						grille[x][j].count = 3;
					}
				}
				for(int x = j-1; x > Math.max(j-4, -1); x--) {
					if(grille[i][x].type.equals(TypeCase.NODE)) {
						grille[i][x].type = TypeCase.WILL_BE_DESTROYED;
						grille[i][x].count = 3;
					}
				}
			}
			else {
				actions.add("WAIT");
			}

			for(int i = 0; i < grille.length; i++) {
				for(int j = 0; j < grille[0].length; j++) {
					if(grille[i][j].type.equals(TypeCase.WILL_BE_DESTROYED)) {
						grille[i][j].count--;
						if(grille[i][j].count == 0) {
							grille[i][j].type = TypeCase.EMPTY;
							node--;
						}
					}
					if(grille[i][j].type.equals(TypeCase.BOMB)) {
						grille[i][j].count--;
						if(grille[i][j].count == 0) {
							grille[i][j].type = TypeCase.EMPTY;
							bomb--;
						}
					}
				}
			}
			currentCase = getOptimalPosition(grille, turns, bomb);
			turns--;
		}

		return node == 0 ? actions : null;
	}

	private static int getNbNode(Case[][] grille, int i, int j) {
		if(!grille[i][j].type.equals(TypeCase.EMPTY) && !grille[i][j].type.equals(TypeCase.WILL_BE_DESTROYED)) {
			return -1;
		}
		int nb = 0;
		for(int x = i+1; x < Math.min(i+4, grille.length); x++) {
			if(grille[x][j].type.equals(TypeCase.INDESCTRUCTIBLE_NODE)) break;
			if(grille[x][j].type.equals(TypeCase.NODE)) nb++;
		}
		for(int x = j+1; x < Math.min(j+4, grille[0].length); x++) {
			if(grille[i][x].type.equals(TypeCase.INDESCTRUCTIBLE_NODE)) break;
			if(grille[i][x].type.equals(TypeCase.NODE)) nb++;
		}
		for(int x = i-1; x > Math.max(i-4, -1); x--) {
			if(grille[x][j].type.equals(TypeCase.INDESCTRUCTIBLE_NODE)) break;
			if(grille[x][j].type.equals(TypeCase.NODE)) nb++;
		}
		for(int x = j-1; x > Math.max(j-4, -1); x--) {
			if(grille[i][x].type.equals(TypeCase.INDESCTRUCTIBLE_NODE)) break;
			if(grille[i][x].type.equals(TypeCase.NODE)) nb++;
		}
		return nb;
	}
}

enum TypeCase {EMPTY, NODE, INDESCTRUCTIBLE_NODE, WILL_BE_DESTROYED,BOMB, CHECKED_CASE};

class Case implements Cloneable {
	public int nbBomb;
	int count;
	TypeCase type;
	Coordinates position;

	public Case(TypeCase type, Coordinates position) {
		super();
		this.type = type;
		this.position = position;
	}

	public Case clone() {    
		return new Case(type, new Coordinates(position.x, position.y));
	}

	@Override
	public String toString() {
		return "Case [position=" + position + "  type=" + type + "]";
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

	public static int distance(Coordinates pos1, Coordinates pos2) {
		double d = Math.sqrt( Math.pow(pos1.x - pos2.x,2) + Math.pow(pos1.y - pos2.y,2)); 
		return (int) Math.round(d);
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