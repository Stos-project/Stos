package com.m4ykey.stos.search.data.repository

import androidx.paging.Pager
import androidx.paging.PagingData
import com.m4ykey.stos.core.network.ApiResult
import com.m4ykey.stos.core.network.safeApi
import com.m4ykey.stos.core.paging.pagingConfig
import com.m4ykey.stos.question.domain.model.QuestionItem
import com.m4ykey.stos.search.data.mapper.toTagsItem
import com.m4ykey.stos.search.data.remote.paging.SearchPagingSource
import com.m4ykey.stos.search.data.remote.service.RemoteSearchService
import com.m4ykey.stos.search.domain.model.TagsItem
import com.m4ykey.stos.search.domain.repository.SearchRepository
import kotlinx.coroutines.flow.Flow

class SearchRepositoryImpl(
    private val service : RemoteSearchService
) : SearchRepository {

    override fun searchQuestions(inTitle: String, sort : String): Flow<PagingData<QuestionItem>> {
        return Pager(
            config = pagingConfig,
            pagingSourceFactory = {
                SearchPagingSource(service, inTitle, sort)
            }
        ).flow
    }

    override suspend fun getPopularTags(limit : Int) : List<TagsItem> {
        return when (val result = safeApi { service.getTags(page = 1, pageSize = limit) }) {
            is ApiResult.Success -> result.data.items.map { it.toTagsItem() }
            is ApiResult.Failure -> throw result.exception
        }
    }
}
