package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito.verify
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

class GameResultControllerTests {

    private val mockedService: GameResultService = mock()
    private val controller = GameResultController(mockedService)

    @Test
    fun test_getGameResult_returnsResultFromService() {
        val gr = GameResult(1L, "player", 20, 10.0)
        whenever(mockedService.getGameResult(1L)).thenReturn(gr)

        val res = controller.getGameResult(1L)

        verify(mockedService).getGameResult(1L)
        assertEquals(gr, res)
    }

    @Test
    fun test_getGameResult_returnsNullWhenNotFound() {
        whenever(mockedService.getGameResult(99L)).thenReturn(null)

        val res = controller.getGameResult(99L)

        verify(mockedService).getGameResult(99L)
        assertEquals(null, res)
    }

    @Test
    fun test_getAllGameResults_returnsListFromService() {
        val a = GameResult(1L, "a", 10, 12.0)
        val b = GameResult(2L, "b", 20, 11.0)
        whenever(mockedService.getGameResults()).thenReturn(listOf(a, b))

        val res = controller.getAllGameResults()

        verify(mockedService).getGameResults()
        assertEquals(2, res.size)
        assertEquals(listOf(a, b), res)
    }

    @Test
    fun test_addGameResult_callsServiceWithBody() {
        val gr = GameResult(0L, "player", 20, 10.0)

        controller.addGameResult(gr)

        verify(mockedService).addGameResult(gr)
    }

    @Test
    fun test_deleteGameResult_callsServiceWithPathId() {
        controller.deleteGameResult(5L)

        verify(mockedService).deleteGameResult(5L)
    }
}