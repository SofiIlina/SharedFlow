package com.example.sharedflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sharedflow.ui.theme.SharedFlowTheme
import kotlinx.coroutines.flow.SharedFlow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SharedFlowTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ScreenSetup(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenSetup(
    modifier: Modifier = Modifier,
    viewModel: DemoViewModel = viewModel() // Получаем ViewModel через композейбл viewModel()
) {
    MainScreen(modifier, viewModel.sharedFlow) // Передаем SharedFlow в основной экран
}
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    sharedFlow: SharedFlow<Int> // Принимаем SharedFlow как параметр
) {

    val messages = remember { mutableStateListOf<Int>()} // Сохраняем список сообщений между рекомпозициями
    val lifecycleOwner = LocalLifecycleOwner.current // Получаем текущего владельца жизненного цикла

    // LaunchedEffect запускает корутину при первой композиции
    LaunchedEffect(key1 = Unit) { // key1 = Unit означает "запустить только один раз"
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // функцию для отмены и перезапуска асинхронных задач
            sharedFlow.collect { // Подписываемся на SharedFlow и собираем значения
                println("Collecting $it")
                messages.add(it) // Добавляем каждое полученное значение в список
            }
        }
    }

    // основное действие больше не собирает значения и не добавляет их в список RecyclerView
    // предотвращение ненужных обновлений интерфейса, управляемых потоком,
    // когда приложение работает в фоновом режиме.

    // LazyColumn загружает элементы только когда они видны на экране
    LazyColumn(modifier = modifier) {
        items(messages) {  // ← Автоматически перерисовывается при изменении messages
            Text(
                "Collected Value = $it",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(5.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SharedFlowTheme {
        val viewModel: DemoViewModel = viewModel()
        MainScreen(sharedFlow = viewModel.sharedFlow)
    }
}
