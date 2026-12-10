package com.tavernroulette.app.data.repository

import android.content.Context
import com.tavernroulette.app.data.local.CustomDareDao
import com.tavernroulette.app.data.local.CustomDareEntity
import com.tavernroulette.app.domain.model.DrinkIntensity
import com.tavernroulette.app.domain.model.PartyPrompt
import com.tavernroulette.app.domain.model.PromptCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class PartyContentRepository(
    private val context: Context,
    private val customDareDao: CustomDareDao
) {
    private val json = Json { ignoreUnknownKeys = true }
    private var cachedBuiltIn: List<PartyPrompt>? = null

    suspend fun getBuiltInPrompts(): List<PartyPrompt> = withContext(Dispatchers.IO) {
        cachedBuiltIn?.let { return@withContext it }
        val raw = context.assets.open("party_content.json").bufferedReader().use { it.readText() }
        json.decodeFromString<List<PartyPrompt>>(raw).also { cachedBuiltIn = it }
    }

    fun observeCustomDares(): Flow<List<CustomDareEntity>> = customDareDao.observeAll()

    suspend fun addCustomDare(title: String, text: String, shots: Int, intensity: DrinkIntensity) {
        customDareDao.insert(
            CustomDareEntity(
                title = title.trim(),
                text = text.trim(),
                shots = shots.coerceIn(1, 5),
                intensity = intensity.name
            )
        )
    }

    suspend fun deleteCustomDare(entity: CustomDareEntity) {
        customDareDao.delete(entity)
    }

    suspend fun drawPrompt(
        category: PromptCategory,
        maxIntensity: DrinkIntensity,
        includeCustom: Boolean = true
    ): PartyPrompt {
        val builtIn = getBuiltInPrompts()
        val custom = if (includeCustom) {
            customDareDao.getAllOnce().map { it.toPartyPrompt() }
        } else {
            emptyList()
        }
        val combined = (builtIn + custom).filter {
            it.category == category && it.intensity.multiplier <= maxIntensity.multiplier
        }
        val pool = combined.ifEmpty { builtIn.filter { it.category == category } }
        return pool.random()
    }
}
