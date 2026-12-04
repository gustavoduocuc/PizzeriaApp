package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule

/**
 * Base de las pruebas de ViewModels: ejecuta las tareas de LiveData en el hilo de la prueba y usa un
 * [StandardTestDispatcher] como `Dispatchers.Main` (lo que usan `viewModelScope` y `asLiveData`).
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class ViewModelTestBase {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    protected val dispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUpMain() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDownMain() = Dispatchers.resetMain()
}
