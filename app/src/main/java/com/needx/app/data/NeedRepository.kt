package com.needx.app.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

interface NeedRepository {
    val needs: Flow<List<Need>>
    suspend fun postNeed(draft: NeedDraft): Result<Unit>
}

/** Temporary in-memory backend so the app runs with zero setup. Replaced by Firestore later. */
class InMemoryNeedRepository : NeedRepository {

    private val state = MutableStateFlow(seed())
    override val needs: Flow<List<Need>> = state.asStateFlow()

    override suspend fun postNeed(draft: NeedDraft): Result<Unit> {
        delay(400) // simulate network
        val need = Need(
            id = UUID.randomUUID().toString(),
            title = draft.title.trim(),
            description = draft.description.trim(),
            category = draft.category,
            area = draft.area,
            budget = draft.budget,
            reward = draft.reward,
            ownerName = "You",
            createdAt = System.currentTimeMillis()
        )
        state.update { listOf(need) + it }
        return Result.success(Unit)
    }

    private fun seed(): List<Need> {
        val now = System.currentTimeMillis()
        val hour = 60 * 60 * 1000L
        return listOf(
            Need(
                id = "1",
                title = "Used office chair under Rs. 2,000",
                description = "Need a working office chair with adjustable height. Backrest should not be broken.",
                category = NeedCategory.FURNITURE,
                area = "Gulshan-e-Iqbal",
                budget = 2000, reward = 200,
                ownerName = "Ahmed", createdAt = now - 1 * hour
            ),
            Need(
                id = "2",
                title = "Used iPhone under Rs. 20,000",
                description = "Looking for a verified seller and someone who can inspect the device before I pay.",
                category = NeedCategory.ELECTRONICS,
                area = "Saddar",
                budget = 20000, reward = 450,
                ownerName = "Sara", createdAt = now - 3 * hour
            ),
            Need(
                id = "3",
                title = "Reliable maths tutor for O-Levels",
                description = "Home tuition, 3 days a week, evening timing. Female tutor preferred.",
                category = NeedCategory.EDUCATION,
                area = "North Nazimabad",
                budget = 8000, reward = 300,
                ownerName = "Hina", createdAt = now - 6 * hour
            ),
            Need(
                id = "4",
                title = "Affordable wedding photographer",
                description = "Two-day event in March. Need portfolio and package prices.",
                category = NeedCategory.EVENTS,
                area = "DHA",
                budget = 60000, reward = 1000,
                ownerName = "Bilal", createdAt = now - 20 * hour
            )
        )
    }
}
