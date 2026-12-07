package com.eletrobase.data

/** Utilitários determinísticos para encaixe e roteamento ortogonal no canvas. */
object BoardRouting {
    fun snap(point: BoardPoint, grid: Float): BoardPoint {
        require(grid > 0f && grid <= 1f)
        return BoardPoint((kotlin.math.round(point.x / grid) * grid).coerceIn(0f, 1f),
            (kotlin.math.round(point.y / grid) * grid).coerceIn(0f, 1f))
    }

    /** Cria uma rota em 90 graus; os waypoints não incluem os bornes de origem/destino. */
    fun orthogonalRoute(from: BoardPoint, to: BoardPoint, horizontalFirst: Boolean = true): List<BoardPoint> {
        if (from.x == to.x || from.y == to.y) return emptyList()
        val corner = if (horizontalFirst) BoardPoint(to.x, from.y) else BoardPoint(from.x, to.y)
        return listOf(corner)
    }

    fun appendStep(path: List<BoardPoint>, direction: RouteDirection, grid: Float): List<BoardPoint> {
        require(grid > 0f && grid <= 1f)
        val current = path.lastOrNull() ?: BoardPoint(0.5f, 0.5f)
        val next = when (direction) {
            RouteDirection.UP -> BoardPoint(current.x, (current.y - grid).coerceAtLeast(0f))
            RouteDirection.DOWN -> BoardPoint(current.x, (current.y + grid).coerceAtMost(1f))
            RouteDirection.LEFT -> BoardPoint((current.x - grid).coerceAtLeast(0f), current.y)
            RouteDirection.RIGHT -> BoardPoint((current.x + grid).coerceAtMost(1f), current.y)
        }
        return path + next
    }

    fun undoStep(path: List<BoardPoint>): List<BoardPoint> = path.dropLast(1)
}

enum class RouteDirection { UP, DOWN, LEFT, RIGHT }
