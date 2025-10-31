import java.util.*;
import java.io.*;
import java.math.*;
import java.time.temporal.IsoFields;


/**
 * Shoot enemies before they collect all the incriminating data!
 * The closer you are to an enemy, the more damage you do but don't get too close or you'll get killed.
 **/
class Player {

	public static void main(String args[]) {
		Scanner in = new Scanner(System.in);
		Game game = new Game();

		// game loop
		while (true) {
			int x = in.nextInt();
			int y = in.nextInt();
			game.hero.coordinates = new Coordinates(x,y);
			game.nodesId = new ArrayList<Integer>();
			int dataCount = in.nextInt();
			if(game.totalNbNode == -1) {
				game.totalNbNode = dataCount;
			}
			game.nbNodeLeft = dataCount;
			for (int i = 0; i < dataCount; i++) {
				int dataId = in.nextInt();
				int dataX = in.nextInt();
				int dataY = in.nextInt();
				game.nodesId.add(dataId);
				if(game.nodes.get(dataId) == null)  game.nodes.put(dataId, new Node(dataId));
				Node node = game.nodes.get(dataId);
				node.coordinates = new Coordinates(dataX, dataY);
			}
			int enemyCount = in.nextInt();

			if(game.nbEnemies  == -1) game.nbEnemies = enemyCount;

			game.nbOfEnemiesKilled = game.nbEnemies - enemyCount;

			game.enemiesId = new ArrayList<Integer>();

			for (int i = 0; i < enemyCount; i++) {
				int enemyId = in.nextInt();
				int enemyX = in.nextInt();
				int enemyY = in.nextInt();
				int enemyLife = in.nextInt();
				game.enemiesId.add(enemyId);
				if(game.enemies.get(enemyId) == null)  game.enemies.put(enemyId, new Enemy(enemyId));
				Enemy enemy = game.enemies.get(enemyId);
				enemy.coordinates = new Coordinates(enemyX, enemyY);
				enemy.pvLeft = enemyLife;
				if(enemy.pvTotal == Integer.MIN_VALUE) {
					enemy.pvTotal = enemyLife;
					game.totalPVEnnemies  += enemyLife;
				}
			}

			Move move = game.play();



			// Write an action using System.out.println()
			// To debug: System.err.println("Debug messages...");

			System.out.println(move.action.equals(Action.MOOVE) ? "MOVE " + move.coordinates.x + " " + move.coordinates.y : "SHOOT " + move.targetId); // MOVE x y or SHOOT id
		}
	}
}

class Move {
	Action action;
	int targetId;
	Coordinates coordinates;
	int damage=0;

	public Move() {
	}

	public Move(Action action, Coordinates coordinates) {
		super();
		this.action = action;
		this.coordinates = coordinates;
	}

	public Move(Action action, int target) {
		super();
		this.action = action;
		this.targetId = target;
	}

	public Move(Action action, int target, Coordinates coordinates) {
		super();
		this.action = action;
		this.targetId = target;
		this.coordinates = coordinates; 
	}

	public Move(Action action, int target, Coordinates coordinates, int damage) {
		super();
		this.action = action;
		this.targetId = target;
		this.coordinates = coordinates;
		this.damage = damage; 
	}
	
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Move [action=" + action + ", target=" + targetId
				+ ", coordinates=" + coordinates + "]";
	}



}

enum Action {MOOVE, SHOOT, TOOK_DATA}

class Data {
	int profondeur;
	int id;

	public Data(int profondeur, int id) {
		this.profondeur = profondeur;
		this.id = id;
	}
}

class Game {
	public int totalPVEnnemies = 0;
	public int nbEnemies = -1;
	int nbOfEnemiesKilled = 0;
	public int totalDamage = 0;
	public int nbNodeLeft = -1;
	public int totalNbNode = -1;
	List<Integer> enemiesId;
	Map<Integer, Enemy> enemies;
	Hero hero;
	List<Integer> nodesId;
	Map<Integer, Node> nodes;
	Deque<Data> nodesRemoved = new ArrayDeque<Data>();
	Deque<Data> enemiesRemoved = new ArrayDeque<Data>();
	Deque<Data> ennemiesOnNodes = new ArrayDeque<Data>();
	boolean isGameOver = false;
	


	public Game() {
		hero = new Hero();
		enemiesId = new ArrayList<Integer>();
		enemies = new HashMap<Integer,Enemy>();
		nodesId = new ArrayList<Integer>();
		nodes = new HashMap<Integer,Node>();
	}


	public List<Move> getPosibleMoves() {
		List<Move> moves = new ArrayList<Move>();
		boolean[] enemiesAdded = new boolean[100];


		moves.add(new Move(Action.SHOOT, hero.nearestEnemy.id));
		enemiesAdded[hero.nearestEnemy.id] = true;
		
		int distanceNearestEnemy = Coordinates.distance(hero.coordinates, hero.nearestEnemy.coordinates);
		Coordinates nextCoordinates = getNearestPositionToEnemy(getNextPositionEnemy(hero.nearestEnemy));
		// MOVE dirige vers ennemi 
		if(distanceNearestEnemy > 2499) {
			moves.add(new Move(Action.MOOVE, nextCoordinates));
		}

		int x = 0;
		int y = 0;
		int sum = 0;
		// Les plus proches d'un node
		for(int id : nodesId) {
			Node n = nodes.get(id);
			
			if(n.nearestEnemyId != -1 &&  !enemies.get(n.nearestEnemyId).isDead && !enemiesAdded[n.nearestEnemyId]) {
				enemiesAdded[n.nearestEnemyId] = true;
				moves.add(new Move(Action.SHOOT, n.nearestEnemyId));
			}
			sum += n.nbEnnemiesOnNode;
			x += n.nbEnnemiesOnNode * n.coordinates.x;
			y += n.nbEnnemiesOnNode * n.coordinates.y;
		}

		x = (int) Math.round(x * 1.0 / sum);
		y = (int) Math.round(y * 1.0 / sum);
		//MOOVE to barycentre NODE
		if(nodesId.size() > 1) {
		moves.add(0, new Move(Action.MOOVE, getNearestPositionToNode(new Coordinates(x, y))));
		}

		// MOVE fuite ennemi 
		if(Coordinates.distance(hero.coordinates, hero.nearestEnemy.coordinates) < 3000) {
			nextCoordinates = getRunawayToEnemy();
			moves.add(new Move(Action.MOOVE, nextCoordinates));
		}

		return moves;
	}

	private Coordinates getNearestPositionToNode(Coordinates coordinates) {
		int d = Coordinates.distance(hero.coordinates, coordinates);
		int dis = Math.min(d, 1000);
		int dx = coordinates.x - hero.coordinates.x;
		int dy = coordinates.y - hero.coordinates.y;
		int x = (int) Math.ceil(dis * (float) dx / d * 1.0);
		int y = (int) Math.ceil(dis * (float) dy / d * 1.0);
		return new Coordinates(hero.coordinates.x + x, hero.coordinates.y + y);
	}


	private Coordinates getRunawayToEnemy() {
		Enemy target = enemies.get(hero.nearestEnemy.id);
		int d = Coordinates.distance(hero.coordinates, target.coordinates);
		int dis;
		dis = -1000;

		int dx = target.coordinates.x - hero.coordinates.x;
		int dy = target.coordinates.y - hero.coordinates.y;
		int x = (int) Math.ceil(dis * (float) dx / d * 1.0);
		int y = (int) Math.ceil(dis * (float) dy / d * 1.0);
		Coordinates coo = new Coordinates(hero.coordinates.x + x, hero.coordinates.y + y);
		coo = checkCoordinate(coo);
		return coo;
	}


	private Coordinates checkCoordinate(Coordinates coo) {
		int x = coo.x;
		int y = coo.y;
		if(x < 0) x = 0;
		if(y < 0) y = 0;
		if(x >= 16000) x = 15999;
		if(y >= 9000) y = 8999;
		coo.x = x;
		coo.y = y;
		return coo;
	}


	private Coordinates getNearestPositionToEnemy(Coordinates coordinates) {
		int d = Coordinates.distance(hero.coordinates, coordinates);
		int dis;
		if(d <= 2000) {
			return new Coordinates(hero.coordinates.x , hero.coordinates.y );
		}
		if(d <= 3000) {
			dis = d - 2020; 
		}
		else {
			dis = 1000;
		}
		int dx = coordinates.x - hero.coordinates.x;
		int dy = coordinates.y - hero.coordinates.y;
		int x = (int) Math.ceil(dis * (float) dx / d * 1.0);
		int y = (int) Math.ceil(dis * (float) dy / d * 1.0);
		Coordinates coo = new Coordinates(hero.coordinates.x + x, hero.coordinates.y + y);
		coo = checkCoordinate(coo);
		return coo;
	}

	public Move play() {
		isGameOver = false;
		enemiesRemoved = new ArrayDeque<Data>();
		nodesRemoved = new ArrayDeque<Data>();
		ennemiesOnNodes = new ArrayDeque<Data>();

		int currentProfondeur = 1;
		int max = Integer.MIN_VALUE;
		int profondeur = getProfondeur();
		
		mooveEnnemyToTarget(currentProfondeur);

		List<Move> moves = getPosibleMoves();

		Move nextMove = new Move();
		for(Move move : moves) {
			System.err.println(nodes.get(0).nbEnnemiesOnNode);
			System.err.println(move);
			simulatePlayerTurn(move,currentProfondeur);
			simulateEnemiesEndTurn(currentProfondeur);
			System.err.println(isGameOver);
			int currentValue = max(profondeur, currentProfondeur + 1);
			System.err.println(currentValue);
			if(currentValue > max) {
				max = currentValue;
				nextMove = move;
			}
			cancelEnemiesEndTurnAndPlayerTurn(currentProfondeur);
		}
		simulatePlayerTurn(nextMove,currentProfondeur);
		simulateEnemiesEndTurn(currentProfondeur);
		return nextMove;
	}


	private int getProfondeur() {
		int base = (nbEnemies - nbOfEnemiesKilled) + 2;
		int i = 1;
		int total = base;
		while (total < 4500) {
			total *= base;
			i++;
		}
		if(totalNbNode > 14 || nbEnemies > 15) i--;
		System.err.println("pronfondeur: " + i);
		return i - 1;
	}


	private int max(int profondeur, int currentProfondeur) {
		int max = Integer.MIN_VALUE; 

		if(profondeur == 0 || endOfGame()) {
			return evaluate();
		}

		mooveEnnemyToTarget(currentProfondeur);

		List<Move> moves = getPosibleMoves();

		for(Move move : moves) {
			simulatePlayerTurn(move, currentProfondeur);
			simulateEnemiesEndTurn(currentProfondeur);
			int currentValue = max(profondeur-1, currentProfondeur + 1);
			if(currentValue > max) {
				max = currentValue;
			}
			cancelEnemiesEndTurnAndPlayerTurn(currentProfondeur);
		}
		cancelEnemiesMoves(currentProfondeur);
		return max;
	}

	private void cancelEnemiesMoves(int currentProfondeur) {
		for(int id : enemiesId) {
			Enemy e = enemies.get(id);
			Move previousMove = e.previousMoves.pop();
			Coordinates previousPos = previousMove.coordinates;
			e.targetId = previousMove.targetId;
			e.coordinates = previousPos;
		}
		
		while(!ennemiesOnNodes.isEmpty() && ennemiesOnNodes.peek().profondeur == currentProfondeur) {
			ennemiesOnNodes.pop();
		}
	}


	private void cancelEnemiesEndTurnAndPlayerTurn(int profondeur) {
		isGameOver = false;
		boolean oneNodeWasAdded = false;
		
		while(!nodesRemoved.isEmpty() && nodesRemoved.peek().profondeur == profondeur) {
			Data d = nodesRemoved.pop();
			nodesId.add(d.id);
			Node n = nodes.get(d.id);
			n.isTaken = false;
			nbNodeLeft++;
			oneNodeWasAdded = true;
		//	System.err.println("NODE ADDED " + n + " " + profondeur);
		}

		if(oneNodeWasAdded) {
			for(int id : enemiesId) {
				Enemy e = enemies.get(id);
				e.targetId = e.previousMoves.peek().targetId;
			}
		}

		while(!enemiesRemoved.isEmpty() && enemiesRemoved.peek().profondeur == profondeur) {
			Data d = enemiesRemoved.pop();
			enemiesId.add(d.id);
			Enemy e = enemies.get(d.id);
			e.isDead = false;
			nbOfEnemiesKilled--;
		}
		
		Move previousMove = hero.previousActions.pop();
		
		if(previousMove.action.equals(Action.SHOOT)) {
			Enemy target = enemies.get(previousMove.targetId);
			hero.nbrShot--;
			int damage = getDamage(hero, target);
			target.pvLeft += damage;
			totalDamage -= Math.min(damage, target.pvLeft);
		}

		hero.coordinates = previousMove.coordinates;
	}


	private int evaluate() {
		int eval = 0;
		if(nbNodeLeft == 0) {
			eval = nbOfEnemiesKilled * 10 - hero.nbrShot;
		}
		else if(isGameOver) {
			eval = 0;
		}
		else {
			int bonusDegat = hero.nearestEnemy.isDead? 0 : Math.min(getDamage(hero, hero.nearestEnemy), hero.nearestEnemy.pvLeft);
			int bonusShoot =  totalDamage - hero.nbrShot + bonusDegat;
			eval = (1000 * nbNodeLeft) +  bonusShoot;
		}
		return eval;
	}

	private boolean endOfGame() {
		return isGameOver || nbOfEnemiesKilled == nbEnemies;
	}



	private void simulatePlayerTurn(Move move, int profondeur) {
		if(move.action.equals(Action.MOOVE)) {
			hero.previousActions.addFirst(new Move(Action.MOOVE, hero.nearestEnemy.id, hero.coordinates));
			hero.coordinates = move.coordinates;
		}

		for(int id: enemiesId) {
			Enemy e = enemies.get(id);
			int distance = Coordinates.distance(hero.coordinates, e.coordinates);
			if(distance <= 2000) {
				isGameOver = true;
			}
		}
		

		if(move.action.equals(Action.SHOOT)) {
			Enemy target =  enemies.get(move.targetId);
			hero.nbrShot++;
			int damage = Game.getDamage(hero, target);
			hero.previousActions.addFirst(new Move(Action.SHOOT, move.targetId, hero.coordinates,damage));
			totalDamage += Math.min(damage, target.pvLeft);
			target.pvLeft -= damage;
			if(target.pvLeft <= 0) {
				target.isDead = true;
				nbOfEnemiesKilled++;
				enemiesId.remove((Object) target.id);
				enemiesRemoved.addFirst(new Data(profondeur, target.id));
			}
		}

	}

	public void simulateEnemiesEndTurn(int profondeur) {
		for(Data d : ennemiesOnNodes) {
			if(d.profondeur != profondeur) break;
			Enemy e = enemies.get(d.id);
			if(!e.isDead) {
				Node n = nodes.get(e.targetId);
				if(!n.isTaken) {
					n.isTaken = true;
					nbNodeLeft--;
					nodesRemoved.addFirst(new Data(profondeur, n.id));
					nodesId.remove((Object) n.id);
				}
				
			//	System.err.println("NODE REMOVED " + n + " " + profondeur);
			}
		}
	}


	private void mooveEnnemyToTarget(int profondeur) {
		int minDistanceToHero = Integer.MAX_VALUE;

		for(int id: nodesId) {
			Node n = nodes.get(id);
			n.nbEnnemiesOnNode = 0;
		}
		for(int id : enemiesId) {
			Enemy e = enemies.get(id);
			// Case init, il faut trouver la node la plus proche
			setTarget(e);

			//On stocke la position actuelle
			e.previousMoves.addFirst(new Move(Action.MOOVE, e.targetId, e.coordinates));

			//On déplace l'ennemi
			e.coordinates = getNextPositionEnemy(e);

			//Mise a jour du nearestEnemy
			int distance = Coordinates.distance(hero.coordinates, e.coordinates);
			if(distance < minDistanceToHero) {
				hero.nearestEnemy = e;
				hero.distancenearestEnemy = distance;
				minDistanceToHero = distance;
			}

			//L'ennemi est-il sur une node?
			Node n = nodes.get(e.targetId);
			int distanceToTarget = Coordinates.distance(n.coordinates, e.coordinates);
			if(distanceToTarget == 0) {
				ennemiesOnNodes.addFirst(new Data(profondeur, id));
			}
		}
	}


	private void setTarget(Enemy e) {
	//	if(e.targetId == -1 || nodes.get(e.targetId).isTaken) {
			int minDistance = Integer.MAX_VALUE;
			for(int id : nodesId) {
				Node n = nodes.get(id);
				if(n.nearestEnemyId != -1 && enemies.get(n.nearestEnemyId).isDead) {
					n.distanceNearestEnemy = Integer.MAX_VALUE;
					n.nearestEnemyId = -1;
				}
				int distance = Coordinates.distance(n.coordinates, e.coordinates);
				if(distance < minDistance) {
					minDistance = setTargetAndUpdateNode(e, id, n, distance);
				}
				else if(distance == minDistance && id > e.targetId) {
					minDistance = setTargetAndUpdateNode(e, id, n, distance);
				}
			}
			Node n = nodes.get(e.targetId);
			n.nbEnnemiesOnNode++;
			if(minDistance <= n.distanceNearestEnemy) {
				n.distanceNearestEnemy = minDistance;
				n.nearestEnemyId = e.id;
			}
	//	}
	}


	private int setTargetAndUpdateNode(Enemy e, int id, Node n, int distance) {
		int minDistance;
		minDistance = distance;
		e.targetId = id;
		return minDistance;
	}


	public Coordinates getNextPositionEnemy(Enemy e) {
		Node target = nodes.get(e.targetId);
		int d = Coordinates.distance(e.coordinates, target.coordinates);
		if(d < 500) {
			return new Coordinates(target.coordinates.x, target.coordinates.y);
		}
		else {
			int dx = e.coordinates.x - target.coordinates.x;
			int dy = e.coordinates.y - target.coordinates.y;
			int x = (int) Math.round(500 * dx / d * 1.0);
			int y = (int) Math.round(500 * dy / d * 1.0);
			return new Coordinates(e.coordinates.x - x, e.coordinates.y - y);
		}
	}

	private static int getDamage(Hero hero, Enemy target) {
		int distance = Coordinates.distance(hero.coordinates, target.coordinates);
		return (int) Math.round(125000 / Math.pow(distance, 1.2));
	}

}

class Hero {
	Coordinates coordinates;
	int nbrShot = 0;
	Enemy nearestEnemy = null;
	Node nearestNode = null;
	int distancenearestEnemy = Integer.MAX_VALUE;
	Deque<Move> previousActions = new ArrayDeque<Move>();

	public Hero() {
		nbrShot = 0;
	}

}

class Enemy {
	int id;
	int pvLeft;
	int pvTotal = Integer.MIN_VALUE;
	boolean isDead;
	Coordinates coordinates;
	int targetId = -1;
	int nbTurnToTarget = Integer.MAX_VALUE;
	Deque<Move> previousMoves = new ArrayDeque<Move>();


	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Enemy [id=" + id + ", pvLeft=" + pvLeft + ", pvTotal="
				+ pvTotal + ", isDead=" + isDead + ", coordinates="
				+ coordinates + ", target=" + targetId + "]";
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + id;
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
		Enemy other = (Enemy) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public Enemy(int id) {
		this.id = id;
		isDead = false;
		targetId = -1;
	}

}

class Node {
	public int nbEnnemiesOnNode = 0;
	int id;
	Coordinates coordinates;
	boolean isTaken;
	int nearestEnemyId;
	int distanceNearestEnemy = Integer.MAX_VALUE;

	public Node(int id) {
		this.id = id;
		isTaken = false;
		nearestEnemyId = -1; 
	}


	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Node [id=" + id + ", coordinates=" + coordinates + ", isTaken="
				+ isTaken 
				+ ", nearestEnemyId=" + nearestEnemyId + "]";
	}


}

class Coordinates {
	public int x;
	public int y;

	public Coordinates (int x, int y) {
		this.x = x;
		this.y = y;
	}

	public static int distance(Coordinates pos1, Coordinates pos2) {
		double d = Math.sqrt( Math.pow(pos1.x - pos2.x,2) + Math.pow(pos1.y - pos2.y,2)); 
		return (int) Math.floor(d);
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