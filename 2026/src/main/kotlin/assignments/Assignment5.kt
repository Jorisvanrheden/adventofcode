package assignments

import models.assignment.Assignment
import kotlin.math.floor

class Assignment5 : Assignment(5) {
    private lateinit var instructions: List<String>

    override fun initialize(input: List<String>) {
        instructions = input
            .first()
            .split(" ")
            .map { it.substring(1, it.lastIndex) }
    }

    private fun modify(from: Int, instruction: String): Int {
        return when {
            instruction.contains('/') -> {
                // [/A]: When pressed, divides the displayed value by A, rounded down
                val divisor = instruction.substring(1, instruction.lastIndex + 1).toInt()
                floor(from.toDouble()/divisor).toInt()
            }
            instruction.contains('*') -> {
                // [*A]: When pressed, multiplies the displayed value by A
                val multiplier = instruction.substring(1, instruction.lastIndex + 1).toInt()
                from * multiplier
            }
            instruction.contains("->") -> {
                // [A->B]: When pressed, replaces all instances of A in the displayed value with B
                val charToReplace = instruction.split("->").first()
                val charReplacement = instruction.split("->").last()

                from.toString().replace(charToReplace, charReplacement).toInt()
            }
            instruction.contains("oct") -> {
                // [oct]: When pressed, replaces the displayed value with the digits of its octal representation
                from.toString(8).toInt()
            }
            instruction.contains("bksp") -> {
                // [bksp]: When pressed, removes the rightmost digit of the displayed value
                with(from.toString()) {
                    val fromWithoutLastChar = substring(0, lastIndex)
                    if (fromWithoutLastChar.isEmpty()) {
                        0
                    } else {
                        fromWithoutLastChar.toInt()
                    }
                }
            }
            else -> {
                // [A]: When pressed, appends A to the displayed value
                (from.toString() + instruction).toInt()
            }
        }
    }

    data class Key(
        val result: Int,
        val instructionCount: Int,
    )

    private fun traverseOptions(
        previousResult: Int,
        instructionCount: Int,
        maxInstructionCount: Int,
        maxDigitCount: Int? = null,
        dp: MutableSet<Key> = mutableSetOf(),
    ): MutableSet<Key> {
        if (instructionCount >= maxInstructionCount) {
            return dp
        }

        if (dp.contains(Key(previousResult, instructionCount - 1))) {
            return dp
        }

        instructions.forEach {
            val nextResult = modify(previousResult, it)

            if (maxDigitCount == null || nextResult.toString().length <= maxDigitCount) {
                traverseOptions(nextResult, instructionCount + 1, maxInstructionCount, maxDigitCount, dp)
                dp.add(Key(nextResult, instructionCount))
            }
        }

        return dp
    }

    override fun calculateSolutionA(): String {
        return traverseOptions(0, 0, 3)
            .map { it.result }
            .distinct()
            .sum()
            .toString()
    }

    override fun calculateSolutionB(): String {
        return traverseOptions(0, 0, 1000, 4)
            .map { it.result }
            .distinct()
            .sum()
            .toString()
    }
}
