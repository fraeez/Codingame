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
        int R = in.nextInt(); // number of rows.
        int C = in.nextInt(); // number of columns.
        int A = in.nextInt(); // number of rounds between the time the alarm countdown is activated and the time the alarm goes off.
        
        Labyrinth labyrinth = new Labyrinth(R, C, A);
        // game loop
        while (true) {
            int KR = in.nextInt(); // row where Kirk is located.
            int KC = in.nextInt(); // column where Kirk is located.
            labyrinth.kirk.position = new Coordinates(KR, KC);
            System.err.println(labyrinth.kirk.position);
            labyrinth.cases[KR][KC].explored = true;
            for (int i = 0; i < R; i++) {
                String ROW = in.next(); // C of the characters in '#.TC?' (i.e. one line of the ASCII maze).
                System.err.println(ROW);
                for(int j = 0; j < ROW.length(); j++) {
                	String s = ROW.substring(j, j+1);
                	switch(s) {
                	case "?":
                		labyrinth.cases[i][j].type = TypeCase.UNKNOW;
                		break;
                	case "T":
                		labyrinth.cases[i][j].type = TypeCase.START_POINT;
                		break;
                	case ".":
                		labyrinth.cases[i][j].type = TypeCase.FREE_SPACE;
                		break;
                	case "#":
                		labyrinth.cases[i][j].type = TypeCase.WALL;
                		break;
                	case "C":
                		labyrinth.cases[i][j].type = TypeCase.COMMAND_ROOM;
                		labyrinth.isCommandRoomFound  = true;
                		break;
                	}
                }
            }
            
            if(labyrinth.state.equals(State.EXPLORATION)) {
            	Case nextCase = labyrinth.getNextVisibleUnexploredCase();
                if(nextCase  != null) {
                	labyrinth.kirk.casesToStart.add(labyrinth.cases[KR][KC]);
                	System.out.println(labyrinth.kirk.nextDirection);
                }
                
                else {
                	System.err.println("go back");
                	if(labyrinth.kirk.casesToStart.size() != 0) {
                		labyrinth.depile();
                		System.out.println(labyrinth.kirk.nextDirection);
                	}
                	else {
                		labyrinth.state = State.GO_TO_COMMAND_ROOM;
                		labyrinth.getWayToControlRoom();
                		labyrinth.currentIndex = labyrinth.path.size()-2;
                		System.err.println("exploration is over");
                		System.err.println(labyrinth.path);
                	}
                }
            }
            if(labyrinth.state.equals(State.GO_TO_COMMAND_ROOM)) {
            	System.err.println("go to control room");
            	if(labyrinth.cases[KR][KC].type.equals(TypeCase.COMMAND_ROOM)) {
            		labyrinth.state = State.GO_BACK;
            		labyrinth.currentIndex = 1;
            	}
            	else {
            		Case nextCase = labyrinth.path.get(labyrinth.currentIndex);
            		System.err.println(nextCase);
            		if(nextCase.coordinates.x > KR) {
            			System.out.println("DOWN");	
            		}
            		else if(nextCase.coordinates.x < KR) {
            			System.out.println("UP");
            		}
            		else if(nextCase.coordinates.y < KC) {
            			System.out.println("LEFT"); 
            		}
            		else {
            			System.out.println("RIGHT");
            		}
            		labyrinth.currentIndex--;
            	}
            }
            if(labyrinth.state.equals(State.GO_BACK)) {
            	Case nextCase = labyrinth.path.get(labyrinth.currentIndex);
        		System.err.println(nextCase);
        		if(nextCase.coordinates.x > KR) {
        			System.out.println("DOWN");	
        		}
        		else if(nextCase.coordinates.x < KR) {
        			System.out.println("UP");
        		}
        		else if(nextCase.coordinates.y < KC) {
        			System.out.println("LEFT"); 
        		}
        		else {
        			System.out.println("RIGHT");
        		}
        		labyrinth.currentIndex++;
            }
            

            // Write an action using System.out.println()
            // To debug: System.err.println("Debug messages...");

           
        }
    }

}

enum TypeCase {WALL, FREE_SPACE, START_POINT, COMMAND_ROOM, UNKNOW};
enum State {EXPLORATION, FIND_PATH, GO_TO_COMMAND_ROOM, GO_BACK};
class Labyrinth {
	boolean isCommandRoomFound = false;
	Case[][] cases;
	Kirk kirk;
	int alarmCount;
	int R;
	int C;
	State state = State.EXPLORATION;
	List<Case> path;
	int currentIndex;
	
	public Labyrinth(int R, int C, int alarmCount) {
		this.R = R;
		this.C = C;
		cases = new Case[R][C];
		for(int i = 0; i < R; i++) {
			for(int j = 0; j < C; j++) {
				cases[i][j] = new Case(new Coordinates(i,j), TypeCase.UNKNOW);
			}
		}
		kirk = new Kirk();
		this.alarmCount = alarmCount;
	}


	public void getWayToControlRoom() {
		Deque<Case> casesToControlRoom = new ArrayDeque<Case>();
		for(int i = 0; i < R; i++) {
			for(int j = 0; j < C; j++) {
				cases[i][j].explored = false;
			}
		}
		int x = kirk.position.x;
		int y = kirk.position.y;
		casesToControlRoom.add(cases[x][y]);
		cases[x][y].explored = true;
		boolean founded = false;
		while(!founded) {
			Case currentCase = casesToControlRoom.poll();
			x = currentCase.coordinates.x;
			y = currentCase.coordinates.y;
			if(currentCase.type.equals(TypeCase.COMMAND_ROOM)) {
				path = new ArrayList<Case>();
				path.add(currentCase);
				founded = true;
				while(currentCase.parent != null) {
					currentCase = currentCase.parent;
					path.add(currentCase);
				}
				break;
			}
			if(x + 1 < R && !cases[x+1][y].explored && (cases[x+1][y].type.equals(TypeCase.FREE_SPACE) || cases[x+1][y].type.equals(TypeCase.COMMAND_ROOM)) ) {
				casesToControlRoom.add(cases[x+1][y]);
				cases[x+1][y].explored = true;
				cases[x+1][y].parent = currentCase;
			}
			if(x > 0 && !cases[x-1][y].explored && (cases[x-1][y].type.equals(TypeCase.FREE_SPACE) || cases[x-1][y].type.equals(TypeCase.COMMAND_ROOM))) {
				casesToControlRoom.add(cases[x-1][y]);
				cases[x-1][y].explored = true;
				cases[x-1][y].parent = currentCase;
			}
			if(y + 1 < C && !cases[x][y+1].explored && (cases[x][y+1].type.equals(TypeCase.FREE_SPACE) || cases[x][y+1].type.equals(TypeCase.COMMAND_ROOM))) {
				casesToControlRoom.add(cases[x][y+1]);
				cases[x][y+1].explored = true;
				cases[x][y+1].parent = currentCase;
			}
			if(y > 0 && !cases[x][y-1].explored && (cases[x][y-1].type.equals(TypeCase.FREE_SPACE) || cases[x][y-1].type.equals(TypeCase.COMMAND_ROOM))) {
				casesToControlRoom.add(cases[x][y-1]);
				cases[x][y-1].explored = true;
				cases[x][y-1].parent = currentCase;
			}
		}	
	}


	public void depile() {
		Case nextCase = kirk.casesToStart.pop();
		System.err.println(nextCase);
		System.err.println(kirk.position);
		
		if(nextCase.coordinates.x > kirk.position.x) {
			kirk.nextDirection = "DOWN";
		}
		else if(nextCase.coordinates.x < kirk.position.x) {
			kirk.nextDirection = "UP";
		}
		else if(nextCase.coordinates.y < kirk.position.y) {
			kirk.nextDirection = "LEFT";
		}
		else {
			kirk.nextDirection = "RIGHT";
		}
		
	}

	public Case getNextVisibleUnexploredCase() {
		int x = kirk.position.x;
		int y = kirk.position.y;
		System.err.println("dessus: " + cases[x-1][y].type + " " + cases[x-1][y].explored);
		System.err.println("dessous: " + cases[x+1][y].type+ " " + cases[x+1][y].explored);
		System.err.println("right: " + cases[x][y+1].type+ " " + cases[x][y+1].explored);
		System.err.println("left: " + cases[x][y-1].type+ " " + cases[x][y-1].explored);
		if(x + 1 < R && !cases[x+1][y].explored && cases[x+1][y].type.equals(TypeCase.FREE_SPACE)) {
			kirk.nextDirection = "DOWN";
			return cases[x+1][y];
		}
		if(x > 0 && !cases[x-1][y].explored && cases[x-1][y].type.equals(TypeCase.FREE_SPACE)) {
			kirk.nextDirection = "UP";
			return cases[x-1][y];
		}
		if(y + 1 < C && !cases[x][y+1].explored && cases[x][y+1].type.equals(TypeCase.FREE_SPACE)) {
			System.err.println(cases[x][y+1].type);
			kirk.nextDirection = "RIGHT";
			return cases[x][y+1];
		}
		if(y > 0 && !cases[x][y-1].explored && cases[x][y-1].type.equals(TypeCase.FREE_SPACE)) {
			kirk.nextDirection = "LEFT";
			return cases[x][y-1];
		}
		return null;
	}

}

class Kirk {
	Coordinates position;
	Stack<Case> casesToStart;
	String nextDirection;
	
	public Kirk() {
		position = new Coordinates(-1,-1);
		casesToStart = new Stack<Case>();
	}
}

class Case {
	Coordinates coordinates;
	TypeCase type;
	Case parent;
	boolean explored = false;
	
	public Case(Coordinates coordinates, TypeCase type) {
		super();
		this.coordinates = coordinates;
		this.type = type;
	}
	
	public String toString() {
		return "coordinates: " + coordinates + " explored: " + explored;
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
		return Math.abs((pos1.x - pos2.x) + (pos1.y - pos2.y)); 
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