package assignments

import models.assignment.Assignment
import models.vector.Vector3D
import kotlin.math.sqrt

class Assignment8 : Assignment(8) {
    data class Box(
        val position: Vector3D,
        val connections: MutableSet<Vector3D> = mutableSetOf(),
    )
    private lateinit var positions: List<Vector3D>

    override fun initialize(input: List<String>) {
        positions = input.map {
            val chunks = it.split(",")
            Vector3D(chunks[0].toInt(), chunks[1].toInt(), chunks[2].toInt())
        }
    }

    override fun calculateSolutionA(): String {
        val boxes = positions.map { Box(it) }

        // Build graph
        val closestPairs = calculateClosestPairs(boxes)
        for (i in 0 until 1000) {
            val pair = closestPairs[i]
            pair.from.connections.add(pair.to.position)
            pair.to.connections.add(pair.from.position)
        }

        val seen = mutableSetOf<Vector3D>()

        // Given a node, DFS all connecting nodes
        val graphs = mutableListOf<MutableSet<Vector3D>>()
        for (box in boxes) {
            if (seen.contains(box.position)) continue

            val nodesInGraph = mutableSetOf<Vector3D>()

            val queue = mutableListOf<Vector3D>()
            queue.add(box.position)
            while (queue.isNotEmpty()) {
                val currentBox = queue.removeFirst()
                if (!seen.contains(currentBox)) {
                    val c = boxes.first { it.position == currentBox }
                    val connections = c.connections
                    queue.addAll(connections)

                    seen.add(currentBox)
                    nodesInGraph.add(currentBox)
                } else {
                    // skip
                }
            }
            graphs.add(nodesInGraph)
        }

        val sortedGraphs = graphs.sortedByDescending { it.size }
        return (sortedGraphs[0].size * sortedGraphs[1].size * sortedGraphs[2].size).toString()
    }

    override fun calculateSolutionB(): String {
        val boxes = positions.map { Box(it) }
        // Build graph
        val closestPairs = calculateClosestPairs(boxes)
        for (pair in closestPairs) {
            pair.from.connections.add(pair.to.position)
            pair.to.connections.add(pair.from.position)

            val graphs = getGraphs(boxes)

            if (graphs.size == 1) {
                return (pair.from.position.x.toLong() * pair.to.position.x.toLong()).toString()
            }
        }

        return ""
    }

    private fun getGraphs(boxes: List<Box>): MutableList<MutableSet<Vector3D>> {
        val seen = mutableSetOf<Vector3D>()

        // Given a node, DFS all connecting nodes
        val graphs = mutableListOf<MutableSet<Vector3D>>()
        for (box in boxes) {
            if (seen.contains(box.position)) continue

            val nodesInGraph = mutableSetOf<Vector3D>()

            val queue = mutableListOf<Vector3D>()
            queue.add(box.position)
            while (queue.isNotEmpty()) {
                val currentBox = queue.removeFirst()
                if (!seen.contains(currentBox)) {
                    val c = boxes.first { it.position == currentBox }
                    val connections = c.connections
                    queue.addAll(connections)

                    seen.add(currentBox)
                    nodesInGraph.add(currentBox)
                } else {
                    // skip
                }
            }
            graphs.add(nodesInGraph)
        }
        return graphs
    }

    data class P(
        val from: Box,
        val to: Box,
        val distance: Double,
    )

    private fun calculateClosestPairs(positions: List<Box>): List<P> {
        val ps = mutableListOf<P>()

        val seen = mutableMapOf<Pair<Vector3D, Vector3D>, Int>()

        for (p1 in positions) {
            for (p2 in positions) {
                if (p1 == p2) continue
                if (!seen.containsKey(p1.position to p2.position)) {
                    seen[p1.position to p2.position] = 0
                    seen[p2.position to p1.position] = 0
                    ps.add(
                        P(
                            p1,
                            p2,
                            p1.position.distance(p2.position),
                        )
                    )
                }
            }
        }
        return ps.sortedBy { it.distance }
    }

    private fun Vector3D.distance(other: Vector3D): Double {
        val dx = (other.x - x).toDouble()
        val dy = (other.y - y).toDouble()
        val dz = (other.z - z).toDouble()
        return sqrt(dx * dx + dy * dy + dz * dz)
    }
}
