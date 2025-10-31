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
		Game game = new Game();
		game.nbFloors = in.nextInt(); // number of floors
		game.width = in.nextInt(); // width of the area
		game.nbRounds = in.nextInt(); // maximum number of rounds
		game.exitFloor = in.nextInt(); // floor on which the exit is found
		game.exitPos = in.nextInt(); // position of the exit on its floor
		game.nbTotalClones = in.nextInt(); // number of generated clones
		game.nbAdditionalElevators = in.nextInt(); // number of additional elevators that you can build
		game.nbElevators = in.nextInt(); // number of elevators

		for(int i = 0; i<game.nbFloors; i++) {
			game.elevators.put(i,new ArrayList<Integer>());
		}

		for (int i = 0; i < game.nbElevators; i++) {
			int elevatorFloor = in.nextInt(); // floor on which this elevator is found
			int elevatorPos = in.nextInt(); // position of the elevator on its floor
			game.elevators.get(elevatorFloor).add(elevatorPos);
		}
		game.elevators.get(game.exitFloor).add(game.exitPos);

		int nbEleToBuild = 0; 
		for(int i = 0; i<game.nbFloors; i++) {
			game.block.put(i, false);
			if(game.elevators.get(i).isEmpty() && i < game.exitFloor) nbEleToBuild++;
		}
		
		game.optionalElevator = game.nbAdditionalElevators - nbEleToBuild;

		// game loop
		while (true) {
			game.cloneFloor = in.nextInt(); // floor of the leading clone
			game.clonePos = in.nextInt(); // position of the leading clone on its floor
			game.direction = in.next(); // direction of the leading clone: LEFT or RIGHT

			if(game.outputs.isEmpty()) {
				simulate(game);
			}
			System.out.println(game.outputs.poll());
		}
	}

	private static boolean simulate(Game game) {
		if(game.nbRounds <= 0 || game.nbTotalClones == 0 || game.cloneFloor > game.exitFloor) {
			game.outputs.pollLast();
			return false;
		}

		if(game.exitFloor == game.cloneFloor && game.clonePos == game.exitPos) {
			System.err.println("exit founded");
			return true;
		}
		
		List<String> possibleOutputs = game.getPossibleOutput();
		for(String s: possibleOutputs) {
			Game gameCopy = new Game(game);
			gameCopy.outputs.add(s);
			simulateTurn(gameCopy);
			if(simulate(gameCopy)) {
				game.outputs = gameCopy.outputs;
				return true;
			}
		}
		game.outputs.pollLast();
		return false;
	}

	private static void simulateTurn(Game gameCopy) {
		switch(gameCopy.outputs.peekLast()) {
		case "ELEVATOR":
			if(!gameCopy.elevators.get(gameCopy.cloneFloor).isEmpty()) {
				gameCopy.optionalElevator--;
			}
			gameCopy.elevators.get(gameCopy.cloneFloor).add(gameCopy.clonePos);
			gameCopy.isWaitingNextClone = true;
			gameCopy.wait = 2;
			gameCopy.nbTotalClones--;
			
			break;
		case "BLOCK":
			gameCopy.isWaitingNextClone = true;
			gameCopy.wait = 2;
			gameCopy.direction = gameCopy.direction.equals("RIGHT") ? "LEFT" : "RIGHT"; 
			gameCopy.block.put(gameCopy.cloneFloor, true);
			gameCopy.nbTotalClones--;
			break;
		case "WAIT": default:
			if(gameCopy.isWaitingNextClone) {
				if(--gameCopy.wait == 0) {
					gameCopy.isWaitingNextClone = false;
					gameCopy.isBlockPossible = true;
					gameCopy.waitBlock = 2;
				}
			}
			else {
				if(gameCopy.isBlockPossible) {
					if(--gameCopy.waitBlock  == 0) {
						gameCopy.isBlockPossible = false;
					}
				}
				if(gameCopy.isOnElevator()) {
					gameCopy.cloneFloor++;
					if(!gameCopy.isOnElevator()) {
						gameCopy.isBlockPossible = true;
						gameCopy.waitBlock = 1;
						gameCopy.isElevatorPossible = true;
						gameCopy.waitElevator = 2;
					}
				}
				else {
					gameCopy.clonePos = gameCopy.direction.equals("RIGHT") ? gameCopy.clonePos + 1 : gameCopy.clonePos - 1; 
					if(gameCopy.clonePos == gameCopy.exitPos && gameCopy.exitFloor - gameCopy.cloneFloor < 2) {
						gameCopy.isElevatorPossible = true;
						gameCopy.waitElevator = 2;
					}
				}
			}
			break;
		}
		if(gameCopy.isElevatorPossible) {
			if(--gameCopy.waitElevator == 0) {
				gameCopy.isElevatorPossible = false;
			}
		}
		gameCopy.nbRounds--;
	}
}

class Game {
	public int waitElevator = 1;
	public boolean isElevatorPossible = true;
	public int waitBlock = 1;
	public boolean isBlockPossible = true;
	int wait = 2;
	Map<Integer, Boolean> block = new HashMap<Integer, Boolean>();
	int nbFloors; // number of floors
	int width; // width of the area
	int nbRounds; // maximum number of rounds
	int exitFloor; // floor on which the exit is found
	int exitPos; // position of the exit on its floor
	int nbTotalClones; // number of generated clones
	int nbAdditionalElevators; // number of elevators (additional)
	int nbElevators; // number of elevators
	int clonePos;
	int cloneFloor;
	int optionalElevator;
	boolean isWaitingNextClone = false;
	String direction;
	Map<Integer, List<Integer>> elevators;
	Deque<String> outputs;

	public Game() {
		elevators = new HashMap<Integer, List<Integer>>();
		outputs = new ArrayDeque<String>();
	}

	public int getDistanceToExit() {
		return Math.abs(cloneFloor - exitFloor) + Math.abs(clonePos - exitPos);
	}

	public boolean isOnElevator() {
		for(int i : elevators.get(cloneFloor)) {
			if(i == clonePos) return true;
		}
		return false;
	}

	public List<String> getPossibleOutput() {
		List<String> outputs = new ArrayList<String>();
		if(isWaitingNextClone) {
			outputs.add("WAIT");
			return outputs;
		}
		if(elevators.get(cloneFloor).isEmpty()) {
			outputs.add("ELEVATOR");
			outputs.add("WAIT");
			return outputs;
		}
		if(isElevatorOnMyDirection()) {
			outputs.add("WAIT");
		}
		if(!block.get(cloneFloor) && isElevatorOnOppositeDirection() && isBlockPossible && !isOnElevator()) {
			outputs.add("BLOCK");
		}
		if(isElevatorPossible && optionalElevator > 0) {
			outputs.add("ELEVATOR");
		}
		return outputs;
	}
	
	private boolean isElevatorOnOppositeDirection() {
		for(int i : elevators.get(cloneFloor)) {
			if(direction.equals("RIGHT") && i < clonePos) {
				return true;
			}
			if(direction.equals("LEFT") && i > clonePos) {
				return true;
			} 
		}
		return false;
	}

	private boolean isElevatorOnMyDirection() {
		for(int i : elevators.get(cloneFloor)) {
			if(direction.equals("RIGHT") && i >= clonePos) {
				return true;
			}
			if(direction.equals("LEFT") && i <= clonePos) {
				return true;
			} 
		}
		return false;
	}

	public Game(Game game) {
		this.elevators = new HashMap<Integer, List<Integer>>();
		for(int i = 0; i < game.nbFloors; i++) {
			List<Integer> l = new ArrayList<Integer>();
			block.put(i, new Boolean(game.block.get(i)));
			for(int j: game.elevators.get(i)) {
				l.add(new Integer(j));
			}
			this.elevators.put(i, l);
		}
		this.outputs = new ArrayDeque<String>();
		for (String s: game.outputs) {
			this.outputs.add(new String(s));
		}
		this.nbFloors = game.nbFloors;
		this.width = game.width;
		this.nbRounds = game.nbRounds;
		this.exitFloor = game.exitFloor;
		this.exitPos = game.exitPos;
		this.isBlockPossible = game.isBlockPossible;
		this.waitBlock = game.waitBlock;
		this.nbTotalClones = game.nbTotalClones;
		this.nbAdditionalElevators = game.nbAdditionalElevators;
		this.nbElevators = game.nbElevators;
		this.isElevatorPossible = game.isElevatorPossible;
		this.waitElevator = game.waitElevator;
		this.isWaitingNextClone = game.isWaitingNextClone;
		this.wait = game.wait;
		this.clonePos = game.clonePos;
		this.cloneFloor = game.cloneFloor;
		this.optionalElevator = game.optionalElevator;
		this.direction = new String(game.direction);
	}
}


