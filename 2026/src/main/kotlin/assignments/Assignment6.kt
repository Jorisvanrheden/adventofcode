package assignments

import models.assignment.Assignment
import models.matrix.IntMatrix
import models.vector.Vector2D

class Assignment6 : Assignment(6) {
    private lateinit var nodes: List<Node>

    class Node(
        val id: String,
        val connections: MutableList<Node> = mutableListOf(),
    )

    override fun initialize(input: List<String>) {
        val nodes = input
            .flatMap {
                val from = it.split("-").first()
                val connections = it.split("-").last().split(",")
                connections.plus(from)
            }
            .distinct()
            .map { Node(it) }

        // Populate connections
        input
            .forEach {
                val id = it.split("-").first()
                val connections = it.split("-").last().split(",")

                val nodeFromId = nodes.first { it.id == id }
                val nodesFromConnections = connections.map { c -> nodes.first { it.id == c } }

                nodeFromId.connections.addAll(nodesFromConnections)
                nodesFromConnections.forEach {
                    it.connections.add(nodeFromId)
                }
            }

        this.nodes = nodes
    }

    private fun dijkstra(from: Node, to: Node): Pair<MutableList<Node>, Int> {
        val queue = mutableListOf<Node>()
        val distances = mutableMapOf<Node, Int>()
        val previous = mutableMapOf<Node, Node?>()

        nodes.forEach {
            distances[it] = Int.MAX_VALUE
            previous[it] = null
        }
        distances[from] = 0

        queue.add(from)

        while (queue.isNotEmpty()) {
            val current = queue.minBy { distances[it]!!.toFloat() }
            queue.remove(current)

            for (neighbor in current.connections) {
                val distance = distances[current]!! + 1
                if (distance < distances[neighbor]!!) {
                    distances[neighbor] = distance
                    previous[neighbor] = current

                    queue.add(neighbor)
                }
            }
        }

        val path = mutableListOf<Node>()
        var c: Node? = to
        while(c != null) {
            path.add(c)
            c = previous[c]
        }

        return path to distances[to]!!
    }

    private fun matchesOrientation(orientation: List<Pair<Int, Vector2D>>, matrix: IntMatrix): Boolean {
        // Check the distances between the anchors, and see if all distances match
        // the distance in the actual matrix
        for (a in orientation) {

            for (b in orientation) {
                if (a == b) continue
                val relativeDistance = b.second - a.second

                // Find these IDs on the actual matrix
                val actualA = matrix.findPosition { it == a.first }
                val actualB = matrix.findPosition { it == b.first }

                val actualDistance = actualB - actualA

                if (relativeDistance != actualDistance) return false
            }
        }
        return true
    }

    private fun graphToMatrix(nodes: List<Node>): IntMatrix {
        // Move grid in a matrix
        val corners = nodes.filter { it.connections.size == 2 }

        val a = corners.first()
        val b = corners.first { it != a && dijkstra(a, it).first.all { it.connections.size <= 3 } }
        val c = corners.first { it != a && it != b && dijkstra(b, it).first.all { it.connections.size <= 3 } }
        val d = corners.first { it != a && it != b && it != c && dijkstra(c, it).first.all { it.connections.size <= 3 } }

        // Build a matrix
        val rows = dijkstra(a, b).first.size
        val columns = dijkstra(a, d).first.size

        val ab = dijkstra(a, b)
        val dc = dijkstra(d, c)

        return IntMatrix(rows, columns).apply {
            for (i in 0 until rows) {
                val path = dijkstra(ab.first[i], dc.first[i])
                for (j in 0 until columns) {
                    values[i][j] = path.first[j].id.toInt()
                }
            }
        }
    }

    override fun calculateSolutionA(): String {
        val corners = nodes.filter { it.connections.size == 2 }
        return nodes.first { node ->
            corners
                .map { corner -> dijkstra(node, corner).second }
                .distinct()
                .count() == 1
        }.id
    }

    override fun calculateSolutionB(): String {
        val anchors = listOf(
            1 to Vector2D(47, 30),
            2 to Vector2D(29, 59),
            3 to Vector2D(56, 35),
        )

        val matrix = graphToMatrix(nodes)

        var coordinate: Vector2D
        var rotations = 0
        while (true) {
            if (matchesOrientation(anchors, matrix)) {
                // Get the relative distance (any anchor will do here)
                val anchor = anchors[0]
                val relative = anchor.second - matrix.findPosition { it == anchor.first }

                coordinate = matrix.findPosition { it == 2026 } + relative
                break
            } else {
                matrix.rotate90degrees()
                rotations++

                if (rotations == 4) {
                    matrix.flipVertical()
                }
            }
        }
        return "${coordinate.x},${coordinate.y}"
    }
}
