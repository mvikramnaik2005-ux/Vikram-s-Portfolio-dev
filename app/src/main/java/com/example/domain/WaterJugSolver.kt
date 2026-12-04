package com.example.domain

data class JugStep(
    val stepIndex: Int,
    val jugA: Int,
    val jugB: Int,
    val action: String
)

data class WaterJugSolution(
    val capacityA: Int,
    val capacityB: Int,
    val target: Int,
    val steps: List<JugStep>,
    val visitedCount: Int
)

object WaterJugSolver {

    fun solveBfs(capacityA: Int, capacityB: Int, target: Int): WaterJugSolution {
        val start = 0 to 0
        val queue = ArrayDeque<List<Pair<Pair<Int, Int>, String>>>()
        val visited = HashSet<Pair<Int, Int>>()

        queue.add(listOf(start to "Initial state (0L, 0L)"))
        visited.add(start)

        while (queue.isNotEmpty()) {
            val path = queue.removeFirst()
            val (a, b) = path.last().first

            if (a == target || b == target) {
                val steps = path.mapIndexed { idx, (state, desc) ->
                    JugStep(
                        stepIndex = idx,
                        jugA = state.first,
                        jugB = state.second,
                        action = desc
                    )
                }
                return WaterJugSolution(
                    capacityA = capacityA,
                    capacityB = capacityB,
                    target = target,
                    steps = steps,
                    visitedCount = visited.size
                )
            }

            val nextStates = buildList {
                if (a < capacityA) add((capacityA to b) to "Fill Jug A (${capacityA}L)")
                if (b < capacityB) add((a to capacityB) to "Fill Jug B (${capacityB}L)")
                if (a > 0) add((0 to b) to "Empty Jug A")
                if (b > 0) add((a to 0) to "Empty Jug B")
                if (a > 0 && b < capacityB) {
                    val pour = minOf(a, capacityB - b)
                    add((a - pour to b + pour) to "Pour ${pour}L: Jug A -> Jug B")
                }
                if (b > 0 && a < capacityA) {
                    val pour = minOf(b, capacityA - a)
                    add((a + pour to b - pour) to "Pour ${pour}L: Jug B -> Jug A")
                }
            }

            for ((nextState, desc) in nextStates) {
                if (visited.add(nextState)) {
                    queue.add(path + (nextState to desc))
                }
            }
        }

        return WaterJugSolution(
            capacityA = capacityA,
            capacityB = capacityB,
            target = target,
            steps = listOf(JugStep(0, 0, 0, "Target unreachable")),
            visitedCount = visited.size
        )
    }
}
