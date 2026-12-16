package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.repository.PromotionRepository
import cl.duoc.pizzeriaapp.ui.fakes.FakeProductRepository
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DoubleSaveViewModelTest : ViewModelTestBase() {

    private class SlowPromotions : PromotionRepository {
        override val promotions = MutableStateFlow<List<Promotion>>(emptyList())
        var saves = 0

        override suspend fun save(promotion: Promotion): OperationResult<Promotion> {
            delay(100)
            saves++
            return OperationResult.Success(promotion)
        }

        override suspend fun delete(id: Long): OperationResult<Unit> = OperationResult.Success(Unit)
    }

    private val repository = SlowPromotions()
    private val promotion = Promotion(
        title = "2x1", description = "Martes", discountPercent = 50,
        validFrom = LocalDate.of(2026, 12, 1), validUntil = LocalDate.of(2026, 12, 31)
    )

    private fun viewModel() = PromotionsViewModel(repository, FakeProductRepository(), UserMessages())

    @Test
    fun savingTwiceInARowSavesOnce() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onSave(promotion)
        viewModel.onSave(promotion)
        advanceUntilIdle()

        assertEquals(1, repository.saves)
    }

    @Test
    fun theSameDataCanBeSavedAgainAfterTheFirstSaveEnds() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onSave(promotion)
        advanceUntilIdle()
        viewModel.onSave(promotion)
        advanceUntilIdle()

        assertEquals(2, repository.saves)
    }
}
