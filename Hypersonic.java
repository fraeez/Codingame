import java.util.*;
import java.io.*;
import java.math.*;


class Player {

	public static void main(String args[]) {
		Scanner in = new Scanner(System.in);
		int width = in.nextInt();
		int height = in.nextInt();
		int myId = in.nextInt();
		in.nextLine();


		//INIT
		GamePlayer hero = new Hero(myId);
		GamePlayer[] ennemies = new GamePlayer[4];
		Case[][] field = new Case[width][height];
		for(int i = 0; i<4; i++) {
			ennemies[i] = new Ennemy();
		}
		GameField gameField = new GameField(hero, ennemies, field);
		for(int j = 0; j < height; j++) {
			for(int i = 0; i < width; i++) {
				field[i][j] = new Case(new Coordinates(i, j), TypeCase.FLOOR);
			}
		}

		// game loop
		while (true) {
			for (int i = 0; i < height; i++) {
				String row = in.nextLine();
				for(int j = 0; j < row.length(); j++) {
					String s = row.substring(j, j+1);
					TypeCase typecase;
					field[j][i].incidence = 0;
					field[j][i].isBoxOnBottom = false;
					field[j][i].isGoingToExplode = false;
					field[j][i].isBoxOnLeft = false;
					field[j][i].isBoxOnRight = false;
					field[j][i].isBoxOnTop = false;
					switch(s) {
					case "." :
						field[j][i].typeCase = TypeCase.FLOOR;
						field[j][i].incidence = 1000;
						field[j][i].containsBonus = false;
						break;
					case "X" :  
						field[j][i].typeCase = TypeCase.WALL;
						break;
					default : 
						field[j][i].typeCase = TypeCase.BOX;
						if(s.equals("1") || s.equals("2")) {
							field[j][i].containsBonus = true;
						}
						break;
					}
					if(field[j][i].explodeNextTurn) {
						field[j][i].isDestroyed = true;
						field[j][i].isGoingToExplode = false;
						field[j][i].explodeNextTurn = false;
						field[j][i].typeCase = TypeCase.FLOOR;
					}
				}
			}
			int entities = in.nextInt();
			for (int i = 0; i < entities; i++) {
				int entityType = in.nextInt();
				int owner = in.nextInt();
				int x = in.nextInt();
				int y = in.nextInt();
				Coordinates coord = new Coordinates(x,y);
				int param1 = in.nextInt();
				int param2 = in.nextInt();
				if(entityType == 0) {
					int nbrBombLeft = param1;
					int porteeBomb = param2;
					if(owner == myId) {
						hero.coordinates = coord;
						hero.nbrBombLeft = nbrBombLeft;
						hero.porteeBomb = porteeBomb;
					}
					else {
						ennemies[owner].id = owner;
						ennemies[owner].coordinates = coord;
						ennemies[owner].nbrBombLeft = nbrBombLeft;
						ennemies[owner].porteeBomb = porteeBomb;
					}
				}
				else if(entityType == 1){
					field[x][y].typeCase = TypeCase.BOMB;
					int nbTurnBeforeExplode = param1;
					int portee = param2;
					Bomb bomb = new Bomb(owner == myId ? hero: ennemies[owner], nbTurnBeforeExplode, portee, coord);
					field[x][y].bomb = bomb;
					gameField.updateCasesOnRange(field[x][y].bomb, field[x][y].bomb.portee);
					if(bomb.owner.equals(hero)) {
						//gameField.findIf
					}
				}
				else if(entityType == 2){
					field[x][y].typeCase = TypeCase.FLOOR;
					if(!field[x][y].isGoingToExplode && !hero.coordinates.equals(field[x][y].coordinates)) field[x][y].incidence = 100000;
				}
			}
			in.nextLine();

			for(int j = 0 ; j < height; j++) {
				for(int i = 0 ; i < width; i++) {
					if(hero.nbrBombLeft > 0 && field[i][j].typeCase.equals(TypeCase.BOX)&& !field[i][j].isGoingToExplode ) gameField.updateCasesOnRange(field[i][j], hero.porteeBomb);
				}
			}

			for(int j = 0 ; j < height; j++) {
				for(int i = 0 ; i < width; i++) {
					if(possibleStuck(field[i][j])) {
						gameField.checkIfExitAvailable(field[i][j]);
					}
					System.err.print(field[i][j].incidence + " ");
				}
				System.err.println();
			}
			// Write an action using System.out.println()
			// To debug: System.err.println("Debug messages...");
			
			gameField.spotTrapCase();

			Moove bestMoove = gameField.getBestsSpotsNearby();
			System.out.println(bestMoove.action + " " + bestMoove.coordinates.x + " " + bestMoove.coordinates.y);
		}
	}

	private static boolean possibleStuck(Case case1) {
		// TODO Auto-generated method stub
		return (case1.isBoxOnBottom || case1.isBoxOnTop) && (case1.isBoxOnLeft || case1.isBoxOnRight);
	}
}

enum TypeCase {
	FLOOR,
	BOX, 
	BOMB, 
	WALL
}

enum Mooves {
	UP,
	DOWN, 
	LEFT,
	RIGHT
}

class Bomb {
	GamePlayer owner;
	int nbOfBoxesTargeted;
	int nbTurnLeftBeforeExplode;
	int portee;
	Coordinates coordinates;

	public Bomb() {

	}

	public Bomb(GamePlayer owner, int nbTurnLeftBeforeExplode, int portee,
			Coordinates coord) {
		super();
		this.owner = owner;
		this.nbTurnLeftBeforeExplode = nbTurnLeftBeforeExplode;
		this.portee = portee;
		this.coordinates = coord;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Bomb [owner=" + owner + ", nbOfBoxesTargeted="
				+ nbOfBoxesTargeted + ", nbTurnLeftBeforeExplode="
				+ nbTurnLeftBeforeExplode + ", portee=" + portee
				+ ", coordinates=" + coordinates + "]";
	}




}

class Case {
	boolean containsBonus = false;
	Coordinates coordinates;
	TypeCase typeCase;	
	boolean isGoingToExplode;
	boolean isDestroyed;
	int incidence = 0;
	Bomb bomb;
	public int nbTurnLeftBeforeExplode = 1000;
	public boolean explodeNextTurn = false;
	public boolean isBoxOnTop;
	public boolean isBoxOnBottom;
	public boolean isBoxOnLeft;
	public boolean isBoxOnRight;

	public Case(Coordinates coordinates, TypeCase typeCase) {
		super();
		this.coordinates = coordinates;
		this.typeCase = typeCase;
		this.isGoingToExplode = false;
	}

	public Case() {
		// TODO Auto-generated constructor stub
	}

	public static boolean isUnatackedBox(Case currentCase) {
		return (currentCase.typeCase == TypeCase.BOX && !currentCase.isGoingToExplode);
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Case [coordinates=" + coordinates + ", typeCase=" + typeCase
				+ "]";
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((coordinates == null) ? 0 : coordinates.hashCode());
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
		Case other = (Case) obj;
		if (coordinates == null) {
			if (other.coordinates != null)
				return false;
		} else if (!coordinates.equals(other.coordinates))
			return false;
		return true;
	}




}

class Coordinates {
	int x;
	int y;



	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + x;
		result = prime * result + y;
		return result;
	}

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

	public Coordinates(Coordinates coo) {
		this.x = coo.getX();
		this.y = coo.getY();
	}

	public Coordinates(int x, int y) {
		super();
		this.x = x;
		this.y = y;
	}
	public int getX() {
		return x;
	}
	public void setX(int x) {
		this.x = x;
	}
	public int getY() {
		return y;
	}
	public void setY(int y) {
		this.y = y;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Coordinates [x=" + x + ", y=" + y + "]";
	}	


}


class Ennemy extends GamePlayer {

	public Ennemy() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Ennemy(Coordinates coordinates, int id) {
		super(coordinates, id);
		// TODO Auto-generated constructor stub
	}

}

class GameField {
	GamePlayer hero;
	GamePlayer[] ennemies;
	Case[][] field;


	public GameField(GamePlayer hero, GamePlayer[] ennemies, Case[][] field) {
		super();
		this.hero = hero;
		this.ennemies = ennemies;
		this.field = field;
	}

	public void spotTrapCase() {
		int x = hero.coordinates.x;
		int y = hero.coordinates.y;
		if(field[x][y].typeCase.equals(TypeCase.BOMB)) {
			Graph current = new Graph(field[x][y]);
			boolean[][] casesVisited = new boolean[13][11];
			initCaseVisited(casesVisited, x, y);
			getChilds(current, casesVisited);
			for(Graph child : current.enfants) {
				getChildsAvailable(child, casesVisited);
				if(child.enfants.isEmpty()) {
					child.currentCase.incidence = -9999999;
				}
			}
		}
		
	}

	public void checkIfExitAvailable(Case case1) {
		Graph current = new Graph(case1);
		boolean[][] casesVisited = new boolean[13][11];
		int x = case1.coordinates.x;
		int y = case1.coordinates.y;
		initCaseVisited(casesVisited, x, y);
		getChilds(current, casesVisited);
		for(Graph child : current.enfants) {
			initCaseVisited(casesVisited, x, y);
			getChildsAvailable(child, casesVisited);
			if(!child.enfants.isEmpty()) {
				return;
			}
		}
		case1.incidence = 0;
	}

	private void getChildsAvailable(Graph current, boolean[][] casesVisited) {
		int x = current.currentCase.coordinates.x;
		int y = current.currentCase.coordinates.y;
		if(x - 1 >= 0 && isFloor(field[x-1][y]) && !casesVisited[x-1][y]) {
			Graph child = new Graph(field[x-1][y], current, current.distance + 1);
			current.enfants.add(child);
			casesVisited[x-1][y] = true;
		}
		if(x + 1 < 13 && isFloor(field[x+1][y]) && !casesVisited[x+1][y]) {
			Graph child = new Graph(field[x+1][y], current, current.distance + 1);
			current.enfants.add(child);
			casesVisited[x+1][y] = true;
		}
		if(y - 1 >= 0 && isFloor(field[x][y-1]) && !casesVisited[x][y-1]) {
			Graph child = new Graph(field[x][y-1], current, current.distance + 1);
			current.enfants.add(child);
			casesVisited[x][y-1] = true;
		}
		if(y + 1 < 11 && isFloor(field[x][y+1]) && !casesVisited[x][y+1]) {
			Graph child = new Graph(field[x][y+1], current, current.distance + 1);
			current.enfants.add(child);
			casesVisited[x][y+1] = true;
		}
		
	}

	public Moove getBestsSpotsNearby() {
		//init
		boolean[][] casesVisited = new boolean[13][11];
		int x = hero.coordinates.x;
		int y = hero.coordinates.y;
		initCaseVisited(casesVisited, x, y);
		Moove bestMoove = new Moove(); 
		Graph current = new Graph(field[x][y]);
		Case currentCase = current.currentCase;
		bestMoove.coordinates = currentCase.coordinates;
		if(calculateNumberOfBoxAround(currentCase, hero.porteeBomb) == 0) {
			bestMoove.action = "MOVE";
		}
		else {
			bestMoove.action = "BOMB";
		}
		current.poids = currentCase.incidence;
		getChilds(current, casesVisited);
		System.err.println(current.currentCase.coordinates + " " + current.poids);
		int max = current.poids;
		for(Graph child : current.enfants) {
			initCaseVisited(casesVisited, x, y);
			child.poids = calculateIncidence(child, casesVisited);
			System.err.println(child.currentCase.coordinates + " " + child.poids);
			if(child.poids > max) {
				max = child.poids;
				bestMoove.coordinates = child.currentCase.coordinates;
				bestMoove.action = "MOVE";
			}
		}
		
		return bestMoove;
	}

	private void initCaseVisited(boolean[][] casesVisited, int x, int y) {
		for(int i = 0 ; i < 13; i++) {
			for(int j = 0 ; j < 11; j++) {
				casesVisited[i][j] = false;
			}
		}
		casesVisited[x][y] = true;
	}

	private int calculateIncidence(Graph current, boolean[][] casesVisited) {
		Case currentCase = current.currentCase;
		current.poids = currentCase.incidence;
		getChilds(current, casesVisited);
		if(current.enfants.isEmpty()) { 
			return current.poids;
		}
		else {
			int bestChildValue = - 100000000;
			for(Graph child : current.enfants) {
				child.poids = calculateIncidence(child, casesVisited);
				if( child.poids > bestChildValue) {
					bestChildValue = child.poids; 
				}
			}
			current.poids = (int) ((current.poids +  (bestChildValue * 0.9)) / 1.9);
			return current.poids;
		}
	}

	private void getChilds(Graph current, boolean[][] casesVisited) {
		int x = current.currentCase.coordinates.x;
		int y = current.currentCase.coordinates.y;
		if(x - 1 >= 0 && isFloor(field[x-1][y]) && !casesVisited[x-1][y]) {
			Graph child = new Graph(field[x-1][y], current, current.distance + 1);
			current.enfants.add(child);
			casesVisited[x-1][y] = true;
		}
		if(x + 1 < 13 && isFloor(field[x+1][y]) && !casesVisited[x+1][y]) {
			Graph child = new Graph(field[x+1][y], current, current.distance + 1);
			current.enfants.add(child);
			casesVisited[x+1][y] = true;
		}
		if(y - 1 >= 0 && isFloor(field[x][y-1]) && !casesVisited[x][y-1]) {
			Graph child = new Graph(field[x][y-1], current, current.distance + 1);
			current.enfants.add(child);
			casesVisited[x][y-1] = true;
		}
		if(y + 1 < 11 && isFloor(field[x][y+1]) && !casesVisited[x][y+1]) {
			Graph child = new Graph(field[x][y+1], current, current.distance + 1);
			current.enfants.add(child);
			casesVisited[x][y+1] = true;
		}

	}

	public int calculateNumberOfBoxAround(Case currentCase, int portee) {
		int x = currentCase.coordinates.x;
		int y = currentCase.coordinates.y;

		int nbBoxes = 0;
		for(int i = 1; i < portee; i++) {
			int top = y - i;
			if(top >= 0 && !isFloor(field[x][top])) {
				if(isBox(field[x][top]) && !field[x][top].isGoingToExplode) {
					nbBoxes++;
				}
				break;
			}
		}
		for(int i = 1; i < portee; i++) {
			int bottom = y + i;
			if(bottom < field[0].length && !isFloor(field[x][bottom])) {
				if(isBox(field[x][bottom]) && !field[x][bottom].isGoingToExplode) {
					nbBoxes++;
				}
				break;
			}
		}
		for(int i = 1; i < portee; i++) {
			int left = x - i;
			if(left >= 0 && !isFloor(field[left][y])) {
				if(isBox(field[left][y]) && !field[left][y].isGoingToExplode) {
					nbBoxes++;
				}
				break;
			}
		}
		for(int i = 1; i < portee; i++) {
			int right = x + i;
			if(right < field.length && !isFloor(field[right][y])) {
				if(isBox(field[right][y]) && !field[right][y].isGoingToExplode) {
					nbBoxes++;
				}
				break;
			}
		}
		return nbBoxes;
	}

	public boolean isBox(Case case1) {
		return case1.typeCase.equals(TypeCase.BOX) && !case1.isDestroyed;
	}

	public boolean isFloor(Case case1) {
		return (case1.typeCase.equals(TypeCase.FLOOR) || case1.isDestroyed == true);
	}

	public void updateCasesOnRange(Bomb bomb, int portee) {
		int x = bomb.coordinates.x;
		int y = bomb.coordinates.y;
		field[x][y].isGoingToExplode = true;
		setTimeToExplod(field[x][y],bomb,0);
		for(int i = 1; i < portee; i++) {
			int top = y - i;
			if(top >= 0) {
				field[x][top].isGoingToExplode = true;
				boolean isFloor = isFloor(field[x][top]);
				if(!isFloor) break;
				setTimeToExplod(field[x][top],bomb,i);
			}
		}
		
		for(int i = 1; i < portee; i++) {
			int bottom = y + i;
			if(bottom < field[0].length) {
				field[x][bottom].isGoingToExplode = true;
				boolean isFloor = isFloor(field[x][bottom]);
				if(!isFloor) break;
				setTimeToExplod(field[x][bottom],bomb,i);
			}
		}
	
		for(int i = 1; i < portee; i++) {
			int left = x - i;
			if(left >= 0) {
				field[left][y].isGoingToExplode = true;
				boolean isFloor = isFloor(field[left][y]);
				if(!isFloor) break;
				setTimeToExplod(field[left][y],bomb,i);
			}
		}
		
		for(int i = 1; i < portee; i++) {
			int right = x + i;
			if(right < field.length) {
				field[right][y].isGoingToExplode = true;
				boolean isFloor = isFloor(field[right][y]);
				if(!isFloor) break;
				setTimeToExplod(field[right][y],bomb,i);
			}
		}		
	}

	public void updateCasesOnRange(Case box, int portee) {
		int x = box.coordinates.x;
		int y = box.coordinates.y;
		int bonus = 0;
		if(field[x][y].containsBonus) bonus += 5000;
		if(!field[x][y].isDestroyed) bonus += 100000;
		for(int i = 1; i < portee; i++) {
			int top = y - i;
			if(top >= 0) {				
				boolean isFloor = isFloor(field[x][top]);
				if(!isFloor) break;
				field[x][top].isBoxOnTop = true;
				if(!field[x][top].isGoingToExplode) field[x][top].incidence += bonus - ((i-1) * 5000);  
			}
		}
		
		
		for(int i = 1; i < portee; i++) {
			int bottom = y + i;
			if(bottom < field[0].length) {
				boolean isFloor = isFloor(field[x][bottom]);
				if(!isFloor) break;
				field[x][bottom].isBoxOnBottom = true;
				if(!field[x][bottom].isGoingToExplode) field[x][bottom].incidence += bonus - ((i-1) * 5000);
			} 
		}
		
		for(int i = 1; i < portee; i++) {
			int left = x - i;
			if(left >= 0) {
				boolean isFloor = isFloor(field[left][y]);
				if(!isFloor) break;
				field[left][y].isBoxOnLeft = true;
				if(!field[left][y].isGoingToExplode) field[left][y].incidence += bonus- ((i-1) * 5000);
			}
		}

		for(int i = 1; i < portee; i++) {
			int right = x + i;
			if(right < field.length) {
				boolean isFloor = isFloor(field[right][y]);
				if(!isFloor) break;
				field[right][y].isBoxOnRight = true;
				if(!field[right][y].isGoingToExplode) field[right][y].incidence += bonus- ((i-1) * 5000);
			}
		}
	}

	private boolean isBombOrBox(Case case1) {
		return case1.typeCase.equals(TypeCase.BOX) || case1.typeCase.equals(TypeCase.BOMB);
	}

	public void setTimeToExplod(Case caseCurrent, Bomb bomb, int aloignement) {
		caseCurrent.nbTurnLeftBeforeExplode = Math.min(caseCurrent.nbTurnLeftBeforeExplode, bomb.nbTurnLeftBeforeExplode);
		caseCurrent.incidence = (-2000000 / (caseCurrent.nbTurnLeftBeforeExplode*4)) + (10000 * aloignement);		
		if(caseCurrent.nbTurnLeftBeforeExplode == 1) {
			caseCurrent.explodeNextTurn  = true;
			caseCurrent.nbTurnLeftBeforeExplode = 1000;
		}
	}
}

class GamePlayer {

	int nbrBombLeft;
	int porteeBomb;
	Coordinates coordinates;
	int id;

	public GamePlayer() {
	}


	public GamePlayer(int id) {
		this.id = id;
	}

	public GamePlayer(Coordinates coordinates, int id) {
		super();
		this.coordinates = coordinates;
		this.id = id;
	}
}

class Hero extends GamePlayer {

	public Hero(int id) {
		super(id);
		// TODO Auto-generated constructor stub
	}


	public Hero(Coordinates coordinates, int id) {
		super(coordinates, id);
		// TODO Auto-generated constructor stub
	}

}

class Graph {
	Case currentCase;
	Graph parent;
	int distance;
	int poids;
	List<Graph> enfants;

	public Graph(Case currentCase) {
		super();
		this.currentCase = currentCase;
		distance = 0;
		this.parent = null;
		this.enfants = new ArrayList<Graph>();
	}

	public Graph(Case currentCase, Graph parent, int distance) {
		super();
		this.currentCase = currentCase;
		this.parent = parent;
		this.distance = distance;
		this.enfants = new ArrayList<Graph>();
	}	


}

class Moove {
	Coordinates coordinates;
	String action;

	public Moove() {
		super();
	}

	public Moove(Coordinates coordinates, String action) {
		super();
		this.coordinates = coordinates;
		this.action = action;
	}


}