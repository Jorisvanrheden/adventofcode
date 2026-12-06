package assignments

import models.assignment.Assignment

class Assignment1 : Assignment(1) {
    private lateinit var ids: List<Int>

    override fun initialize(input: List<String>) {
        ids = input.map { it.toInt() }
    }

    override fun calculateSolutionA(): String =
        ids
            .distinct()
            .sortedBy { n -> ids.count { it == n } }
            .takeLast(3)
            .reduce { a, b -> a * b }
            .toString()

    override fun calculateSolutionB(): String =
        ids
            .distinct()
            .sortedBy { n -> ids.count { it == n } }
            .take(3)
            .reduce { a, b -> a * b }
            .toString()
}
