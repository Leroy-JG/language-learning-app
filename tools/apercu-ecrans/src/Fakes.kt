package lab

import io.github.leroyjg.arabe.data.ActivityResultEntity
import io.github.leroyjg.arabe.data.BestRow
import io.github.leroyjg.arabe.data.CompletionRow
import io.github.leroyjg.arabe.data.ProgressDao
import io.github.leroyjg.arabe.data.ProgressDatabase
import io.github.leroyjg.arabe.data.ReviewCardEntity
import io.github.leroyjg.arabe.data.ReviewDao
import io.github.leroyjg.arabe.data.ReviewDatabase
import io.github.leroyjg.arabe.data.ReviewLogEntity
import io.github.leroyjg.arabe.data.SavedItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeProgressDao : ProgressDao() {
    val rows = MutableStateFlow<List<ActivityResultEntity>>(emptyList())
    private fun rev(r: ActivityResultEntity) = r.activityId.startsWith("revision:")
    override suspend fun insert(result: ActivityResultEntity) { rows.update { it + result.copy(id = it.size + 1L) } }
    override fun completedActivityIds(): Flow<List<String>> = rows.map { l -> l.filter { it.passed }.map { it.activityId }.distinct() }
    override suspend fun best(id: String) = rows.value.filter { it.activityId == id }.maxOfOrNull { it.firstTryCorrect }
    override fun bests() = rows.map { l -> l.filter { it.activityId.startsWith("lire.") }.groupBy { it.activityId }.map { (k, v) -> BestRow(k, v.maxOf { it.firstTryCorrect }) } }
    override suspend fun completions() = rows.value.filter { it.passed }.groupBy { it.activityId }.map { (k, v) -> CompletionRow(k, v.minOf { it.localDate }, v.maxOf { it.score }) }
    override fun lessonDays(): Flow<List<String>> = rows.map { l -> l.filterNot(::rev).map { it.localDate } }
    override fun reviewDays(): Flow<List<String>> = rows.map { l -> l.filter(::rev).map { it.localDate } }
    override suspend fun lessonDaysNow() = rows.value.filterNot(::rev).map { it.localDate }
    override suspend fun reviewDaysNow() = rows.value.filter(::rev).map { it.localDate }
    override suspend fun activitiesOn(date: String) = rows.value.filter { it.localDate == date }.map { it.activityId }
    override suspend fun all() = rows.value
    override suspend fun deleteAll() { rows.value = emptyList() }
    override suspend fun insertAll(results: List<ActivityResultEntity>) { rows.update { it + results } }
}

class FakeReviewDao : ReviewDao() {
    val cards = MutableStateFlow<Map<String, ReviewCardEntity>>(emptyMap())
    val logs = MutableStateFlow<List<ReviewLogEntity>>(emptyList())
    val savedItems = MutableStateFlow<Map<String, SavedItemEntity>>(emptyMap())
    override fun cards(): Flow<List<ReviewCardEntity>> = cards.map { it.values.toList() }
    override suspend fun allCards() = cards.value.values.toList()
    override suspend fun allLogs() = logs.value
    override fun savedIds(): Flow<List<String>> = savedItems.map { it.keys.toList() }
    override suspend fun allSaved() = savedItems.value.values.toList()
    override suspend fun upsertCards(cards: List<ReviewCardEntity>) { this.cards.update { m -> m + cards.associateBy { it.key } } }
    override suspend fun insertLogs(logs: List<ReviewLogEntity>) { this.logs.update { it + logs } }
    override suspend fun insertSaved(items: List<SavedItemEntity>) { savedItems.update { m -> m + items.associateBy { it.itemId } } }
    override suspend fun deleteSaved(itemId: String) { savedItems.update { it - itemId } }
    override suspend fun deleteCards() { cards.value = emptyMap() }
    override suspend fun deleteLogs() { logs.value = emptyList() }
    override suspend fun deleteAllSaved() { savedItems.value = emptyMap() }
}

object Fakes {
    val progress = FakeProgressDao()
    val review = FakeReviewDao()
    fun database(k: Class<*>): Any = when (k) {
        ProgressDatabase::class.java -> object : ProgressDatabase() { override fun progressDao(): ProgressDao = progress }
        ReviewDatabase::class.java -> object : ReviewDatabase() { override fun reviewDao(): ReviewDao = review }
        else -> error(k)
    }
}
