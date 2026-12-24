package com.whatskids.tv.testing

import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.AppSection
import com.whatskids.tv.domain.model.SectionId
import com.whatskids.tv.domain.repository.SectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FakeSectionRepository(private val source: Flow<List<AppSection>>) : SectionRepository {

    override fun observeSections(): Flow<List<AppSection>> = source

    override fun observeSection(id: SectionId): Flow<AppSection?> =
        source.map { list -> list.find { it.id == id } }
}

class RecordingLogger : Logger {
    val errors = mutableListOf<Throwable?>()

    override fun debug(message: String) = Unit

    override fun error(message: String, cause: Throwable?) {
        errors += cause
    }
}
