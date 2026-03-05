package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import kotlin.math.max
import kotlin.math.min

@RestController
@RequestMapping("/leaderboard")
class LeaderboardController(
    private val gameResultService: GameResultService
) {

    @GetMapping("/leaderboard")
    fun getLeaderboard(@RequestParam(required = false) rank: Int? = null): List<GameResult> {
        val sorted = gameResultService
            .getGameResults()
            .sortedWith(compareBy<GameResult>({ -it.score }, { it.timeInSeconds }))

        // Kein rank -> komplettes Leaderboard
        if (rank == null) return sorted

        // rank ist 1-basiert: 1..sorted.size
        if (rank < 1 || rank > sorted.size) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid rank. Must be between 1 and ${sorted.size}."
            )
        }

        val idx = rank - 1 // 0-basiert
        val from = max(0, idx - 3)
        val toExclusive = min(sorted.size, idx + 4)

        return sorted.subList(from, toExclusive)
    }
}