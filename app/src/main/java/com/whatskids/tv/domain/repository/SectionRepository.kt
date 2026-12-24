package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.AppSection
import com.whatskids.tv.domain.model.SectionId
import kotlinx.coroutines.flow.Flow

interface SectionRepository {
    fun observeSections(): Flow<List<AppSection>>
    fun observeSection(id: SectionId): Flow<AppSection?>
}
