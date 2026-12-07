package aoc

import kotlin.math.sqrt

object Day06 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day06.txt")
        val graph = Graph()
        input.forEach { line ->
            val (from, to) = line.split("-")
            val fromValue = from.toInt()
            val toValues = to.split(",").map { it.toInt() }
            toValues.forEach { toValue ->
                graph.addEdge(fromValue, toValue)
            }
        }
        printAndReport { part1(graph) }
        printAndReport { part2(graph) }
    }

    fun part1(graph: Graph): Int {
        // get nodes with 2 neighbors, only those can be at the edges of the grid
        val edgeNodes = graph.getNodes().filter { node -> graph.getNeighbors(node).size == 2 }

        // for each candidate, record its distance to each node
        // for the center node, the distance to each node should be the same
        val distances = mutableMapOf<Int, MutableMap<Int, Int>>()
        edgeNodes.forEach { candidate ->
            val visited = mutableSetOf<Int>()
            val queue = ArrayDeque<Traversal>()
            queue.add(
                Traversal(
                    currentNode = candidate,
                    distance = 0
                )
            )
            while (queue.isNotEmpty()) {
                val currentTraversal = queue.removeFirst()
                val currentNode = currentTraversal.currentNode
                if (visited.contains(currentNode)) {
                    continue
                }
                visited.add(currentNode)
                val nodeDistances = distances.getOrPut(candidate) { mutableMapOf() }
                nodeDistances[currentNode] = currentTraversal.distance
                graph.getNeighbors(currentNode).forEach { neighbor ->
                    if (!visited.contains(neighbor)) {
                        queue.add(
                            Traversal(
                                currentNode = neighbor,
                                distance = currentTraversal.distance + 1
                            )
                        )
                    }
                }
            }
        }
        graph.getNodes().forEach { node ->
            val expectedDistance = distances.values.firstOrNull()?.get(node) ?: 0
            val matches = distances.count { entry -> entry.value[node] == expectedDistance }
            if (matches == 4) {
                return node
            }
        }
        return 0
    }

    /**
     * There are 8 different configurations:
     * 1. As-is
     * 2. rotated 90 degrees clockwise
     * 3. rotated 180 degrees clockwise
     * 4. rotated 270 degrees clockwise
     * 5. flipped horizontally
     * 6. flipped vertically
     * 7. flipped horizontally and rotated 90 degrees clockwise
     * 8. flipped vertically and rotated 90 degrees clockwise
     *
     * Since an edge only has 4 possibilities, we can ignore the flipped ones.
     */
    fun part2(graph: Graph): String {
        val nodes = graph.getNodes()
        val targetId = 2026
        val static = mapOf(
            1 to Coordinate(47, 30),
            2 to Coordinate(29, 59),
            3 to Coordinate(56, 35)
        )
        val width = sqrt(nodes.size.toDouble()).toInt()
        val distanceBetweenCorners = width - 1
        val corners = nodes.filter { graph.getNeighbors(it).size == 2 }
        val startCorner = corners.first()
        val startCornerDistances = findDistances(graph, startCorner)
        val endCorner = corners.first { startCornerDistances[it] == distanceBetweenCorners }
        val endCornerDistances = findDistances(graph, endCorner)

        // Distance to start = x + y, Distance to end = side - x + y
        val layout = nodes.associateWith { node ->
            val start = startCornerDistances[node]!!
            val end = endCornerDistances[node]!!
            Coordinate(
                x = (start - end + distanceBetweenCorners) / 2,
                y = (start + end - distanceBetweenCorners) / 2
            )
        }

        val (staticNode, staticCoordinate) = static.entries.first()
        getTransformations().forEach { transform ->
            val transformedCoordinate = transform(layout[staticNode]!!)
            val dx = staticCoordinate.x - transformedCoordinate.x
            val dy = staticCoordinate.y - transformedCoordinate.y
            val matches = static.all { (node, target) ->
                val expectedCoordinate = transform(layout[node]!!)
                expectedCoordinate.x + dx == target.x && expectedCoordinate.y + dy == target.y
            }
            if (matches) {
                val targetCoordinate = transform(layout[targetId]!!)
                return Coordinate(x = targetCoordinate.x + dx, y = targetCoordinate.y + dy).toString()
            }
        }
        throw IllegalStateException("Wrong state")
    }

    private fun getTransformations(): List<(Coordinate) -> Coordinate> {
        return listOf(
            { c -> Coordinate(c.x, c.y) },
            { c -> Coordinate(-c.y, c.x) },
            { c -> Coordinate(-c.x, -c.y) },
            { c -> Coordinate(c.y, -c.x) },
            { c -> Coordinate(-c.x, c.y) },
            { c -> Coordinate(c.x, -c.y) },
            { c -> Coordinate(c.y, c.x) },
            { c -> Coordinate(-c.y, -c.x) },
        )
    }

    fun findDistances(graph: Graph, start: Int): Map<Int, Int> {
        val distances = mutableMapOf(start to 0)
        val queue = ArrayDeque<Int>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            val distance = distances[node]!!
            graph.getNeighbors(node).forEach { neighbor ->
                if (neighbor !in distances) {
                    distances[neighbor] = distance + 1
                    queue.addLast(neighbor)
                }
            }
        }
        return distances
    }

    data class Traversal(
        val currentNode: Int,
        val distance: Int
    )

    data class Coordinate(
        val x: Int,
        val y: Int
    ) {

        override fun toString(): String {
            return "$x,$y"
        }
    }

    class Graph {

        private val nodes = mutableMapOf<Int, MutableList<Int>>()

        val size
            get() = nodes.size

        fun addEdge(from: Int, to: Int) {
            nodes.computeIfAbsent(from) { mutableListOf() }.add(to)
            nodes.computeIfAbsent(to) { mutableListOf() }.add(from)
        }

        fun getNodes(): Set<Int> {
            return nodes.keys
        }

        fun getNeighbors(node: Int): List<Int> {
            return nodes[node] ?: emptyList()
        }
    }

}
