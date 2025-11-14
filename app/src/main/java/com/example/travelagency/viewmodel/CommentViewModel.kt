package com.example.travelagency.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelagency.data.entity.Comment
import com.example.travelagency.data.repository.CommentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

class CommentViewModel(private val commentRepository: CommentRepository) : ViewModel() {

    val allComments: Flow<List<Comment>> = commentRepository.allComments

    fun loadCommentsFromNetwork() {
        println("🔄 CommentViewModel: Starting network request...")
        // Запуск корутины
        viewModelScope.launch {
            try {
                println("🚀 CommentViewModel: Launching coroutine...")
                // Явно указываем IO диспетчер для сетевых операций
                // Пользователь нажал кнопку -> Выполнение в фоне с IO DISPATCHER
                // Далее через Flow RecyclerView обновится автоматически
                val comments = withContext(Dispatchers.IO) {
                    downloadAndParseComments()  // Сеть + парсинг в фоновом потоке
                }

                // Возврат в главный поток
                println("💾 CommentViewModel: Saving ${comments.size} comments to database...")
                commentRepository.insertComments(comments)  // Сохранение в рум бд
                println("✅ CommentViewModel: Comments loaded and saved: ${comments.size} items")
            } catch (e: Exception) {
                println("❌ CommentViewModel: Error loading comments: ${e.message}")
                e.printStackTrace()
            }
        }
    }


    fun clearAllComments() {
        println("🗑️ CommentViewModel: Clearing all comments...")
        viewModelScope.launch {
            try {
                commentRepository.clearComments()
                println("✅ CommentViewModel: All comments cleared")
            } catch (e: Exception) {
                println("❌ CommentViewModel: Error clearing comments: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    // todo Скачивание JSON. HttpURLConnection - встроенный Java класс для HTTP запросов
    private suspend fun downloadAndParseComments(): List<Comment> {
        return kotlinx.coroutines.withContext(Dispatchers.IO) {
            // Вся сетевая работа выполняется в IO Dispatchers
            println("🌐 NETWORK: Starting download...")

            val url = URL("https://jsonplaceholder.typicode.com/comments?_limit=3")
            println("🔗 NETWORK: URL created - $url")

            // 1. СОЗДАНИЕ HTTP СОЕДИНЕНИЯ
            val connection = url.openConnection() as HttpURLConnection
            connection.apply {
                requestMethod = "GET"     // GET запрос
                connectTimeout = 15000   // Таймаут подключения 15 сек
                readTimeout = 15000     // Таймаут чтения 15 сек
                doInput = true         // Разрешаем чтение ответа
            }

            println("🔌 NETWORK: Connection configured")

            return@withContext try {
                println("📡 NETWORK: Connecting...")
                // 2. УСТАНОВКА СОЕДИНЕНИЯ
                connection.connect()

                // 3. ПРОВЕРКА СТАТУСА ОТВЕТА
                val responseCode = connection.responseCode
                println("📊 NETWORK: Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    // 4. ЧТЕНИЕ ОТВЕТА
                    println("⬇️ NETWORK: Reading response...")
                    val inputStream = connection.inputStream
                    val jsonString = inputStream.bufferedReader().use { it.readText() }
                    inputStream.close()

                    println("📥 NETWORK: JSON received (${jsonString.length} chars)")
                    println("📄 NETWORK: First 200 chars: ${jsonString.take(200)}...")

                    // 5. ПАРСИНГ JSON
                    val comments = parseCommentsJson(jsonString)
                    println("✅ NETWORK: Successfully parsed ${comments.size} comments")
                    comments
                } else {
                    val errorStream = connection.errorStream
                    val errorMessage =
                        errorStream?.bufferedReader()?.use { it.readText() } ?: "No error message"
                    errorStream?.close()
                    println("❌ NETWORK: HTTP error $responseCode: $errorMessage")
                    // ОБРАБОТКА ОШИБКИ HTTP
                    throw Exception("HTTP error: $responseCode - $errorMessage")
                }
            } catch (e: Exception) {
                println("❌ NETWORK: Exception during download: ${e.message}")
                e.printStackTrace()
                throw e
            } finally {
                connection.disconnect()
                println("🔌 NETWORK: Connection disconnected")
            }
        }
    }

    // todo Парсинг JSON. org.json.JSONArray/JSONObject - встроенная библиотека для парсинга JSON
    private fun parseCommentsJson(jsonString: String): List<Comment> {
        println("🔍 PARSER: Starting JSON parsing...")
        val comments = mutableListOf<Comment>()

        try {
            // 1. ПРЕОБРАЗОВАНИЕ СТРОКИ В JSONArray
            val jsonArray = JSONArray(jsonString)
            println("🔍 PARSER: JSON array length: ${jsonArray.length()}")

            // 2. ИТЕРАЦИЯ ПО ЭЛЕМЕНТАМ МАССИВА
            for (i in 0 until jsonArray.length()) {
                // 3. ПОЛУЧЕНИЕ ОБЪЕКТА ИЗ МАССИВА
                val jsonObject = jsonArray.getJSONObject(i)  // Доступ к объекту по индексу
                // 4. ИЗВЛЕЧЕНИЕ ДАННЫХ ИЗ JSON ОБЪЕКТА
                val comment = Comment(
                    id = jsonObject.getLong("id"),
                    postId = jsonObject.getLong("postId"),
                    name = jsonObject.getString("name"),
                    email = jsonObject.getString("email"),
                    body = jsonObject.getString("body")
                )
                comments.add(comment)

                if (i < 3) { // Логируем только первые 3 для отладки
                    println("📝 PARSER: Comment $i - ${comment.name}")
                }
            }

            println("✅ PARSER: Successfully parsed ${comments.size} comments")
        } catch (e: Exception) {
            println("❌ PARSER: JSON parsing error: ${e.message}")
            e.printStackTrace()
            throw e
        }

        return comments
    }
}

//ГЛАВНЫЙ ПОТОК (UI Thread)
//  ↓ viewModelScope.launch
//КОРОУТИНА НАЧИНАЕТСЯ В MAIN
//  ↓ withContext(Dispatchers.IO)
//IO DISPATCHER (Фоновый поток)
//  ├─ downloadAndParseComments()
//  │  ├─ HttpURLConnection.connect()    ← СЕТЕВОЙ ЗАПРОС
//  │  └─ JSONArray/JSONObject parsing   ← ПАРСИНГ JSON
//  ↓
//ВОЗВРАТ В ГЛАВНЫЙ ПОТОК (AUTO)
//  └─ commentRepository.insertComments() ← СОХРАНЕНИЕ В БД