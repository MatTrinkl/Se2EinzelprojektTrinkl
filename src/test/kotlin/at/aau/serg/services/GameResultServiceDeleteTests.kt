package at.aau.serg.services
import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class GameResultServiceDeleteTests {

    @Test
    fun deleteGameResult_existingId_removesAndReturnsTrue() {
        val service = GameResultService()

        val a = GameResult(0L, "a", 10, 12.0)
        val b = GameResult(0L, "b", 20, 11.0)

        service.addGameResult(a)
        service.addGameResult(b)

        val deleted = service.deleteGameResult(1L)

        assertTrue(deleted)
        assertNull(service.getGameResult(1L))
        assertNotNull(service.getGameResult(2L))
        assertEquals(1, service.getGameResults().size)
        assertEquals(2L, service.getGameResults()[0].id)
    }

    @Test
    fun deleteGameResult_unknownId_returnsFalseAndDoesNotChangeList() {
        val service = GameResultService()

        service.addGameResult(GameResult(0L, "a", 10, 12.0))
        service.addGameResult(GameResult(0L, "b", 20, 11.0))

        val before = service.getGameResults()

        val deleted = service.deleteGameResult(999L)

        assertFalse(deleted)
        assertEquals(before.size, service.getGameResults().size)
        assertEquals(before.map { it.id }, service.getGameResults().map { it.id })
    }

    @Test
    fun deleteGameResult_calledTwice_secondTimeReturnsFalse() {
        val service = GameResultService()

        service.addGameResult(GameResult(0L, "a", 10, 12.0)) // id=1

        assertTrue(service.deleteGameResult(1L))
        assertFalse(service.deleteGameResult(1L))
        assertTrue(service.getGameResults().isEmpty())
    }

    @Test
    fun deleteGameResult_removesAllWithSameId_ifDuplicatesExist() {
        val service = GameResultService()

        val list = service.getGameResults().toMutableList()


        service.addGameResult(GameResult(0L, "a", 10, 12.0)) // id=1
        service.addGameResult(GameResult(0L, "b", 20, 11.0)) // id=2

        assertTrue(service.deleteGameResult(2L))
        assertNull(service.getGameResult(2L))
        assertEquals(1, service.getGameResults().size)
    }
}
