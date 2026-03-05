package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import kotlin.test.Test
import kotlin.test.assertEquals
import org.mockito.Mockito.`when` as whenever

class LeaderboardControllerTests {

    private lateinit var mockedService: GameResultService
    private lateinit var controller: LeaderboardController

    @BeforeEach
    fun setup() {
        mockedService = mock<GameResultService>()
        controller = LeaderboardController(mockedService)
    }

    @Test
    fun test_getLeaderboard_correctScoreSorting() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 15, 10.0)
        val third = GameResult(3, "third", 10, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res: List<GameResult> = controller.getLeaderboard()

        verify(mockedService).getGameResults()
        assertEquals(3, res.size)
        assertEquals(first, res[0])
        assertEquals(second, res[1])
        assertEquals(third, res[2])
    }

    @Test
    fun test_getLeaderboard_sameScore_CorrectPlaytimeSorting() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 20, 10.0)
        val third = GameResult(3, "third", 20, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res: List<GameResult> = controller.getLeaderboard()

        verify(mockedService).getGameResults()
        assertEquals(3, res.size)
        assertEquals(first, res[2])
        assertEquals(second, res[0])
        assertEquals(third, res[1])
    }

    @Test
    fun test_getLeaderboard_withRank_returns3BeforeAndAfter() {
        val results = (1..10).map { i ->
            GameResult(i.toLong(), "p$i", score = 100 - i, timeInSeconds = i.toDouble())
        }

        whenever(mockedService.getGameResults()).thenReturn(results)

        val res: List<GameResult> = controller.getLeaderboard(5)

        verify(mockedService).getGameResults()
        assertEquals(7, res.size)


        assertEquals("p2", res.first().playerName)
        assertEquals("p8", res.last().playerName)
        assertEquals("p5", res[3].playerName)
    }

    @Test
    fun test_getLeaderboard_withRank_nearStart_clampsToBeginning() {
        val results = (1..10).map { i ->
            GameResult(i.toLong(), "p$i", score = 100 - i, timeInSeconds = i.toDouble())
        }
        whenever(mockedService.getGameResults()).thenReturn(results)

        // rank = 1 -> erwartet rank 1..4 (4 Stück)
        val res: List<GameResult> = controller.getLeaderboard(1)

        verify(mockedService).getGameResults()
        assertEquals(4, res.size)
        assertEquals("p1", res.first().playerName)
        assertEquals("p4", res.last().playerName)
    }

    @Test
    fun test_getLeaderboard_withRank_nearEnd_clampsToEnd() {
        val results = (1..10).map { i ->
            GameResult(i.toLong(), "p$i", score = 100 - i, timeInSeconds = i.toDouble())
        }
        whenever(mockedService.getGameResults()).thenReturn(results)

        // rank = 10 -> erwartet rank 7..10 (4 Stück)
        val res: List<GameResult> = controller.getLeaderboard(10)

        verify(mockedService).getGameResults()
        assertEquals(4, res.size)
        assertEquals("p7", res.first().playerName)
        assertEquals("p10", res.last().playerName)
    }

    @Test
    fun test_getLeaderboard_withRank_invalidRank_throws400() {
        val results = (1..3).map { i ->
            GameResult(i.toLong(), "p$i", score = 100 - i, timeInSeconds = i.toDouble())
        }
        whenever(mockedService.getGameResults()).thenReturn(results)

        val exNeg = assertThrows(ResponseStatusException::class.java) {
            controller.getLeaderboard(0) // invalid (rank ist 1-basiert)
        }
        assertEquals(HttpStatus.BAD_REQUEST, exNeg.statusCode)

        val exTooLarge = assertThrows(ResponseStatusException::class.java) {
            controller.getLeaderboard(999)
        }
        assertEquals(HttpStatus.BAD_REQUEST, exTooLarge.statusCode)

        verify(mockedService, times(2)).getGameResults()
    }

}