package assignments

import models.assignment.Assignment
import models.matrix.CharMatrix
import models.vector.Vector2D

class Assignment4 : Assignment(4) {
    private lateinit var matrix: CharMatrix

    override fun initialize(input: List<String>) {
        matrix = CharMatrix(input.size, input[0].length).apply {
            for (i in 0 until rows) {
                for (j in 0 until columns) {
                    values[i][j] = input[i][j]
                }
            }
        }
    }

    override fun calculateSolutionA(): String {
        val totalReachableRolls = mutableSetOf<Vector2D>()
        matrix.forEach { x, y ->
            if (matrix.values[x][y] == '@') {
                val adjacentRolls = matrix
                    .adjacent(Vector2D(x, y))
                    .filter { matrix.values[it.x][it.y] == '@' }

                if (adjacentRolls.size < 4) {
                    totalReachableRolls.add(Vector2D(x, y))
                }
            }
        }
        return totalReachableRolls.size.toString()
    }

    override fun calculateSolutionB(): String {
        val copy = matrix.copy()

        var count = 0
        var removable = copy.firstRemovableNodeOrNull()
        while (removable != null) {
            copy.values[removable.x][removable.y] = '.'
            removable = copy.firstRemovableNodeOrNull()

            count++
        }
        return count.toString()
    }

    private fun CharMatrix.firstRemovableNodeOrNull(): Vector2D? {
        for (x in 0 until rows) {
            for (y in 0 until columns) {
                if (values[x][y] == '@') {
                    val adjacentRolls = adjacent(Vector2D(x, y))
                        .filter { values[it.x][it.y] == '@' }

                    if (adjacentRolls.size < 4) {
                        return Vector2D(x, y)
                    }
                }
            }
        }
        return null
    }

    private fun CharMatrix.adjacent(node: Vector2D): MutableList<Vector2D> {
        val nodes = mutableListOf<Vector2D>()
        for (i in node.x - 1..node.x + 1) {
            for (j in node.y - 1..node.y + 1) {
                val n = Vector2D(i,j)
                if (node == n) continue

                if (isWithinBounds(n)) {
                    nodes.add(n)
                }
            }
        }
        return nodes
    }
}
