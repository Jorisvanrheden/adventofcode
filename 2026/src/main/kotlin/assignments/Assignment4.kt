package assignments

import models.assignment.Assignment

class Assignment4 : Assignment(4) {
    private lateinit var lines: List<String>

    override fun initialize(input: List<String>) {
        lines = input
    }

    private fun validate(line: String, instructions: Int): Boolean {
        for (i in 0 until line.length) {
            val char = line[i]
            if (char == '?') continue

            var incrementIndex = i
            while (incrementIndex < line.length) {
                if (line[incrementIndex] != char && line[incrementIndex] != '?') return false
                incrementIndex += instructions
            }
        }
        return true
    }

    private fun instructions(line: String): Int {
        var instructions = 1
        while (true) {
            if (validate(line, instructions)) {
                break
            } else {
                instructions++
            }
        }
        return instructions
    }

    override fun calculateSolutionA(): String {
        return lines
            .sumOf { instructions(it) }
            .toString()
    }

    override fun calculateSolutionB(): String {
        return instructions(lines.joinToString("")).toString()
    }
}
