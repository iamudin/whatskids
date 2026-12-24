package com.whatskids.tv.data.repository

import com.whatskids.tv.domain.model.AppSection
import com.whatskids.tv.domain.model.SectionId
import com.whatskids.tv.domain.repository.SectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Menu utama bersifat tetap, sehingga sumbernya lokal dan selalu tersedia tanpa internet. */
class LocalSectionRepository : SectionRepository {

    private val sections = listOf(
        AppSection(SectionId.LEARNING, plannedPhase = 3),
        AppSection(SectionId.GAMES, plannedPhase = 4),
        AppSection(SectionId.CINEMA, plannedPhase = 6),
        AppSection(SectionId.STORIES, plannedPhase = 5),
        AppSection(SectionId.CREATIVE, plannedPhase = 5),
        AppSection(SectionId.ACTIVITIES, plannedPhase = 6),
    )

    override fun observeSections(): Flow<List<AppSection>> = flowOf(sections)

    override fun observeSection(id: SectionId): Flow<AppSection?> =
        observeSections().map { list -> list.find { it.id == id } }
}
