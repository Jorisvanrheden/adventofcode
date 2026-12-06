package assignments

import models.assignment.Assignment

class Assignment2 : Assignment(2) {
    private lateinit var sequence: String

    private val pattern = "roygbv"

    override fun initialize(input: List<String>) {
        sequence = input.first()
    }

    private fun distance(
        from: Char,
        to: Char,
    ): Int {
        val distance = (pattern.indexOf(to) - pattern.indexOf(from)).mod(pattern.length)
        return if (distance == 0) pattern.length else distance
    }

    private fun calculateDistance(sequence: String): Int =
        (pattern.first() + sequence)
            .zipWithNext { a, b -> distance(a, b) }
            .sum()

    override fun calculateSolutionA(): String = calculateDistance(sequence).toString()

    override fun calculateSolutionB(): String {
        val itemsInOrder = mutableListOf<Char>()
        var current = pattern.first()
        val remaining = sequence.toSet().toMutableSet()
        while (remaining.isNotEmpty()) {
            val next = remaining.maxBy { distance(current, it) }
            itemsInOrder.add(next)
            remaining.remove(next)
            current = next
        }

        val flattenedSequence =
            itemsInOrder
                .flatMap { item ->
                    val count = sequence.count { item == it }
                    List(count) { item }
                }.joinToString("")

        return calculateDistance(flattenedSequence).toString()
    }
}
