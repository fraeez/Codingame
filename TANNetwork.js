/**
 * Auto-generated code below aims at helping you parse
 * the standard input according to the problem statement.
 **/

var startPoint = readline().split(':')[1];
var endPoint = readline().split(':')[1];
let stops = {};
let connections = [];
var N = parseInt(readline());
for (var i = 0; i < N; i++) {
    var stopName = readline();
    dataArray = stopName.split(',');
    const stop = {
        id: dataArray[0].split(':')[1],
        nom: dataArray[1].split('\"').join(""),
        latitude: dataArray[3] * Math.PI / 180,
        longitude: dataArray[4] * Math.PI / 180
    }
    stops[stop.id] = stop;
}
var M = parseInt(readline());
for (var i = 0; i < M; i++) {
    var route = readline();
    route = route.split(' ').map(r => r.split(':')[1]);
    connections.push({
        from: route[0],
        to: route[1]
    });
}

let data = aStar(startPoint, endPoint, stops, connections);


function aStar(start, goal, stops, connections) {
    let closedSet = {};
    let startNode = stops[start];
    let endNode = stops[goal];
    let openSet = [startNode];
    
    for(let key in stops) {
        stops[key].gScore = Number.MAX_VALUE;
        stops[key].fScore = Number.MAX_VALUE;
    }
    
    stops[start].gScore = 0;
    stops[start].fScore = calculateDistance(startNode, endNode);
    
    while(openSet.length > 0) {
        let currentNode = openSet.reduce((bestNode, curr) => {
            if(curr.fScore < bestNode.fScore) {
                bestNode = curr;
            }
            return bestNode;
        }, {fScore : Number.MAX_VALUE})
        
        if(currentNode.id === goal) {
            return currentNode;
        }
        openSet.splice(openSet.findIndex(s => s.id === currentNode.id),1);
        closedSet[currentNode.id] = currentNode;
        
        let neighbors = getNeighbor(currentNode.id, stops, connections);
        for(neighbor of neighbors) {
            if(closedSet[neighbor.id] !== undefined) continue;
            else {
                openSet.push(neighbor);
            }
                let gScoreNeighbor = stops[neighbor.id].gScore;
                let tentative_gScore = stops[currentNode.id].gScore + calculateDistance(currentNode, neighbor);
                if(tentative_gScore < gScoreNeighbor) {
                    neighbor.cameFrom = currentNode.id;
                    stops[neighbor.id].gScore = tentative_gScore;
                    stops[neighbor.id].fScore = stops[neighbor.id].gScore + calculateDistance(neighbor, endNode);
                }
        }
    }
    return "IMPOSSIBLE";
}

function getNeighbor(nodeId, stops, connections) {
    return connections.filter(c => c.from === nodeId).map(c => stops[c.to]);
}

function calculateDistance(s1, s2) {
    let x = (s2.longitude - s1.longitude) * Math.cos((s2.latitude + s1.latitude) / 2 );
    let y = s2.latitude - s1.latitude;
    return Math.sqrt(x * x + y * y) * 6371;
}


// Write an action using print()
// To debug: printErr('Debug messages...');
if(data === 'IMPOSSIBLE') {
    console.log('IMPOSSIBLE');
}
else {
    let currentNode = data;
    let ids = [currentNode.id];
    while(currentNode.cameFrom) {
        ids.push(currentNode.cameFrom);
        currentNode = stops[currentNode.cameFrom];   
    }
    ids.reverse().map(id => console.log(stops[id].nom));
}
