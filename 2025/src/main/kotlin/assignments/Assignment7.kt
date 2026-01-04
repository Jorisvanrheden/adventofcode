package assignments

import models.assignment.Assignment
import models.matrix.CharMatrix
import models.vector.Vector2D

class Assignment7 : Assignment(7) {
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
        var positions = mutableSetOf<Vector2D>()
        positions.add(matrix.findPosition { it == 'S' })

        var splitCount = 0

        while (positions.isNotEmpty()) {
            positions.forEach {
                it.x += 1
            }
            positions = positions.filter { it.x < matrix.rows }.toMutableSet()

            val positionsToSplit = positions.filter { matrix.values[it.x][it.y] == '^' }
            splitCount += positionsToSplit.size

            positions = positions
                .filter { matrix.values[it.x][it.y] != '^' }
                .toMutableSet()

            // add additional positions
            positionsToSplit.forEach {
                listOf(
                    it.left(),
                    it.right(),
                )
                    .filter { pos -> matrix.values[pos.x][pos.y] != '^' }
                    .let { add -> positions.addAll(add) }
            }
        }
        return splitCount.toString()
    }

    override fun calculateSolutionB(): String {
        return matrix
            .traverse(matrix.findPosition { it == 'S' })
            .toString()
    }

    val dp = mutableMapOf<Vector2D, Long>()

    private fun CharMatrix.traverse(position: Vector2D): Long {
        if (dp.contains(position)) {
            return dp[position]!!
        }

        if (!isWithinBounds(position)) {
            return 1
        }

        return if (values[position.x][position.y] == '^') {
            traverse(position.left()) + traverse(position.right())
        } else {
            traverse(position.down())
        }.also {
            dp[position] = it
        }
    }
}
