package assignments

import models.assignment.Assignment
import models.matrix.CharMatrix
import models.matrix.Matrix

class Assignment6 : Assignment(6) {
    private lateinit var matrix: CharMatrix

    override fun initialize(input: List<String>) {
        val columns = input.maxOf { it.length }
        matrix = CharMatrix(input.size, columns, ' ').apply {
            for (i in 0 until rows) {
                for (j in 0 until columns) {
                    if (j < input[i].length) {
                        values[i][j] = input[i][j]
                    }

                }
            }
        }
    }

    override fun calculateSolutionA(): String {
        return matrix
            .toMatrices()
            .sumOf {
                it
                    .columnValues()
                    .reduce { a, b -> operate(a, b, it.operator()) }
            }
            .toString()
    }

    override fun calculateSolutionB(): String {
        return matrix
            .toMatrices()
            .sumOf {
                it
                    .cephalopodValues()
                    .reduce { a, b -> operate(a, b, it.operator()) }
            }
            .toString()
    }

    private fun CharMatrix.toMatrices(): List<CharMatrix> {
        val indicesWithEmptyColumns = mutableListOf<Int>().apply {
            add(0)
            addAll(
                (0 until columns).filter { columnIndex ->
                    (0 until rows).all { rowIndex -> values[rowIndex][columnIndex] == ' ' }
                }
            )
            add(columns)
        }
        return (0 until indicesWithEmptyColumns.lastIndex).map {
            val endIndex = indicesWithEmptyColumns[it + 1]
            val startIndex = indicesWithEmptyColumns[it]
            val newMatrix = CharMatrix(rows, endIndex - startIndex, ' ')
            for (i in 0 until newMatrix.rows) {
                for (j in 0 until newMatrix.columns) {
                    newMatrix.values[i][j] = values[i][startIndex + j]
                }
            }
            newMatrix
        }
    }

    private fun Matrix<Char>.columnValues() =
        (0 until rows - 1)
            .map { rowToValues(it) }
            .map { it.toLong() }

    private fun Matrix<Char>.cephalopodValues() =
        (0 until columns)
            .map { columnToString(it) }
            .filter { it.isNotBlank() }
            .map { it.toLong() }

    private fun Matrix<Char>.rowToValues(rowIndex: Int) =
        (0 until columns)
            .map { values[rowIndex][it].toString() }
            .filter { it.isNotBlank() }
            .joinToString("")

    private fun Matrix<Char>.columnToString(columnIndex: Int) =
        (0 until rows - 1)
            .map { values[it][columnIndex].toString() }
            .filter { it.isNotBlank() }
            .joinToString("")

    private fun Matrix<Char>.operator() =
        (0 until columns)
            .first { values[rows - 1][it] != ' ' }
            .let { values[rows - 1][it] }

    private fun operate(a: Long, b: Long, c: Char) =
        when (c) {
            '+' -> a + b
            '*' -> a * b
            else -> 0
        }
}
