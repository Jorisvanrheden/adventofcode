package assignments

import models.assignment.Assignment
import utilities.Utilities

class Assignment5 : Assignment(5) {
    private lateinit var ranges: List<LongRange>
    private lateinit var ingredients: List<Long>

    override fun initialize(input: List<String>) {
        val chunks = Utilities.packageByEmptyLine(input)

        ranges = chunks.first().map {
            val r = it.split("-")
            LongRange(r[0].toLong(), r[1].toLong())
        }
        ingredients = chunks.last().map {
            it.toLong()
        }
    }

    override fun calculateSolutionA(): String {
        return ingredients
            .count { ingredient -> ranges.any { ingredient in it } }
            .toString()
    }

    override fun calculateSolutionB(): String {
        val combinedRanges = ranges.toMutableSet()
        while (combinedRanges.containsOverlappingRanges()) {
            val coveredRange = combinedRanges.firstCompletelyCoveredByOtherRangeOrNull()
            if (coveredRange != null) {
                combinedRanges.remove(coveredRange)
            } else {
                combinedRanges
                    .firstOverlappingRangeOrNull()
                    ?.let { (left, right), ->
                        combinedRanges.remove(left)
                        combinedRanges.remove(right)
                        combinedRanges.add(
                            LongRange(left.first, right.last),
                        )
                    }
            }
        }
        return combinedRanges.sumOf { it.last - it.first + 1 }.toString()
    }

    private fun Set<LongRange>.firstCompletelyCoveredByOtherRangeOrNull(): LongRange? {
        for (rangeA in this) {
            for (rangeB in this) {
                if (rangeA == rangeB) continue
                if (rangeA.first in rangeB && rangeA.last in rangeB) {
                    return rangeA
                }
            }
        }
        return null
    }

    private fun Set<LongRange>.firstOverlappingRangeOrNull(): Pair<LongRange, LongRange>? {
        for (rangeA in this) {
            for (rangeB in this) {
                if (rangeA == rangeB) continue
                if (rangeA.first < rangeB.first && rangeA.last in rangeB) return rangeA to rangeB
            }
        }
        return null
    }

    private fun Set<LongRange>.containsOverlappingRanges() =
        any { a ->
            any { b ->
                a != b && (a.first in b || a.last in b)
            }
        }
}
