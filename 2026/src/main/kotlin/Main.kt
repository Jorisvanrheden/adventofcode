@file:Suppress("ktlint:standard:no-wildcard-imports")

import assignments.*
import models.assignment.Assignment
import utilities.Utilities

fun main(args: Array<String>) {
    val assignment: Assignment = Assignment2()

    val input: List<String> = Utilities.readFile("2026/src/main/kotlin/input/" + assignment.getInput())

    assignment.initialize(input)
    assignment.run()
}
