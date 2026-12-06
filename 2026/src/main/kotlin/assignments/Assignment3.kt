package assignments

import models.assignment.Assignment
import models.matrix.CharMatrix
import models.vector.Vector2D

class Assignment3 : Assignment(3) {
    private lateinit var matrix: CharMatrix

    override fun initialize(input: List<String>) {
        matrix = CharMatrix(input.size, input[0].length)
        for (i in input.indices) {
            for (j in input[i].indices) {
                matrix.values[i][j] = input[i][j]
            }
        }
    }

    private fun isSquare(from: Vector2D, to: Vector2D): Boolean {
        val corners = corners(from, to)
        return corners.isNotEmpty() &&
                corners.all { matrix.isWithinBounds(it) } &&
                corners.all { matrix.values[it.x][it.y] == '#' }
    }

    private fun corners(from: Vector2D, to: Vector2D): List<Vector2D> {
        if (from == to) return emptyList()

        val dx = to.x - from.x
        val dy = to.y - from.y

        return listOf(
            from,
            to,
            to + Vector2D(dy, -dx),
            from + Vector2D(dy, -dx)
        )
    }

    private fun CharMatrix.itemsBottomRightFrom(i: Int, j: Int, char: Char): List<Vector2D> {
        val items = mutableListOf<Vector2D>()
        for(x in i + 1 until rows) {
            for (y in j until columns) {
                if (values[x][y] == char) items.add(Vector2D(x, y))
            }
        }
        return items
    }

    override fun calculateSolutionA(): String {
        return matrix
            .occurrencesOf('#')
            .sumOf { item ->
                (item.x + 1 until matrix.rows).count {
                    isSquare(item, Vector2D(it, item.y))
                }
            }.toString()
    }

    override fun calculateSolutionB(): String {
        return matrix
            .occurrencesOf('#')
            .sumOf { item ->
                matrix
                    .itemsBottomRightFrom(item.x, item.y, '#')
                    .count { isSquare(item, it) }
            }.toString()
    }
}
