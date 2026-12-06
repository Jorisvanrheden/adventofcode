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
        val value: Int,
        val instructionCount: Int,
    )

    private fun traverseOptions(
        maxInstructionCount: Int? = null,
        maxDigitCount: Int? = null,
    ): MutableSet<Int> {
        val visited = mutableSetOf<Int>()
        val queue = mutableListOf<Key>()

        queue.add(Key(0, 0))

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current.value in visited) continue
            if (maxInstructionCount != null && current.instructionCount > maxInstructionCount) continue

            instructions.forEach {
                val next = modify(current.value, it)
                if (maxDigitCount == null || next.toString().length <= maxDigitCount) {
                    queue.add(Key(next, current.instructionCount + 1))
                }
            }
            visited.add(current.value)
        }

        return visited
    }

    override fun calculateSolutionA(): String {
        return traverseOptions(maxInstructionCount = 3)
            .sum()
            .toString()
    }

    override fun calculateSolutionB(): String {
        return traverseOptions(maxDigitCount = 4)
            .sum()
            .toString()
    }
}
