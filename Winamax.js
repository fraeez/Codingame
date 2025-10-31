/**
 * Auto-generated code below aims at helping you parse
 * the standard input according to the problem statement.
 **/

var inputs = readline().split(' ');
var width = parseInt(inputs[0]);
var height = parseInt(inputs[1]);


let balls = [];
let holes = [];
let field = [];
let answer = [];
let plays = ['^', 'v', '<', '>']

for (var i = 0; i < height; i++) {
    let row = readline().split('');
    field[i] = row;
    answer[i] = row.map(() => '.');
    row.map((c, index) => {
        if (c === 'H') {
            holes.push({
                x: i,
                y: index,
                ballsIn: 0
            });
        }
        let number = parseInt(c);
        if (number) {
            balls.push({
                x: i,
                y: index,
                number: number,
                inHole: false
            })
        }
    })
}

//printErr(field);
//printErr(JSON.stringify(balls));
//printErr(JSON.stringify(holes));

const currentState = {
    balls: orderByLowestNumber(balls),
    holes: holes,
    answer: answer
}


let finished = false;
let treeField = {
    state: currentState
}
nextPlay(currentState, field);

function nextPlay(state, field) {
    while (!finished) {

    }
}


function nextPlay(state, field) {
    if (finished) return;
    for (let ballIndex = 0; ballIndex < state.balls.length; ballIndex++) {
        let ball = state.balls[ballIndex];
        let possible = false;
        for (let play of plays) {
            if (finished) return; 
            if (isPlayPossible(ball, state, play, field)) {
                possible = true;
                const newState = getNewState(state, play, ballIndex);
                if (solved(newState)) {
                    finished = true;
                    for (let raw of newState.answer) {
                        console.log(raw.join(''));
                    }
                }
                nextPlay(newState, field, ballIndex);
            }
        }
        if (!possible) return;
    }
}


function solved(state) {
    for (let ball of state.balls) {
        if (!ball.inHole) return false;
    }
    return true;
}

// Fonction permettant d'obtenir le nouveau terrain pour la balle et le coup passé en parametre
function getNewState(state, play, ballIndex) {
    let newState = structuredClone(state);
    let ball = newState.balls[ballIndex];
    let nextCoord = { x: ball.x, y: ball.y };

    for (let i = 0; i < ball.number; i++) {
        newState.answer[nextCoord.x][nextCoord.y] = play;
        
        nextCoord = getNextPosition(nextCoord, play);
    }
    
    ball.x = nextCoord.x;
    ball.y = nextCoord.y;
    ball.number--;

    let hole = newState.holes.find(h => h.x == ball.x && h.y == ball.y);
    if (hole) {
        ball.inHole = true;
        hole.ballsIn++;
    }
    return newState;
}

function isPlayPossible(ball, state, play, field) {
    let finalCoordinate = getFinalCoordinate(ball, play);
    return ball.number > 0
        && !ball.inHole
        && isInsideField(finalCoordinate)
        && !isOnFilledHole(finalCoordinate, state.holes)
        && isNotInWater(finalCoordinate, field)
        && !isCrossingBallsOrHoles(ball, play, field, state.answer);
}

function isOnFilledHole(coor, holes) {
    let hole = holes.find(h => h.x === coor.x && h.y === coor.y);
    if (hole && hole.ballsIn != 0) return true
    return false
}

function isInHole(ball, state) {
    return state.holes.find(h => h.x === ball.x && h.y === ball.y);
}

function getFinalCoordinate(ball, play) {
    let x = ball.x;
    let y = ball.y;
    switch (play) {
        case '^':
            x -= ball.number;
            break;
        case 'v':
            x += ball.number;
            break;
        case '<':
            y -= ball.number;
            break;
        case '>':
            y += ball.number;
            break;
    }
    return {
        x: x,
        y: y
    }
}

function isInsideField(coord) {
    return (coord.x >= 0 && coord.x < height && coord.y >= 0 && coord.y < width);
}

function isNotInWater(coord, field) {
    return field[coord.x][coord.y] !== "X";
}

function isCrossingBallsOrHoles(ball, play, field, answer) {
    if (answer[ball.x][ball.y] != '.') return true;
    let nextCoord = {
        x: ball.x,
        y: ball.y
    }
    for (let i = 0; i < ball.number; i++) {
        nextCoord = getNextPosition(nextCoord, play);
        if (field[nextCoord.x][nextCoord.y] == 'H' && i != ball.number - 1) {
            return true;
        }
        if (field[nextCoord.x][nextCoord.y] != '.' && field[nextCoord.x][nextCoord.y] != 'H' && field[nextCoord.x][nextCoord.y] != 'X') {
            return true;
        }
        if (answer[nextCoord.x][nextCoord.y] != '.') return true;
    }
    return false;
}

function getNextPosition(ball, play) {
    let x = ball.x;
    let y = ball.y;
    switch (play) {
        case '^':
            x--;
            break;
        case 'v':
            x++;
            break;
        case '<':
            y--;
            break;
        case '>':
            y++;
            break;
    }
    return {
        x: x,
        y: y
    }
}

function orderByLowestNumber(balls) {
    return balls.sort((a, b) => a.number - b.number);
}



