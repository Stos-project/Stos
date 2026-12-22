@file:OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)

package com.m4ykey.stos.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.m4ykey.stos.question.domain.model.QuestionItem
import com.m4ykey.stos.search.domain.model.SearchSort
import com.m4ykey.stos.search.domain.repository.SearchRepository
import com.m4ykey.stos.search.presentation.state.SearchQuestionState
import com.m4ykey.stos.search.presentation.state.TagsState
import com.m4ykey.stos.sites.data.helpers.SiteManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class SearchViewModel(
    private val repository : SearchRepository,
    siteManager: SiteManager
) : ViewModel() {

    private val _searchState = MutableStateFlow(SearchQuestionState())
    val searchState = _searchState.asStateFlow()

    private val site = siteManager.selectedSite

    private val tagsReload = MutableStateFlow(0)

    val tagsState : StateFlow<TagsState> = combine(site, tagsReload) { selectedSite, _ -> selectedSite }
        .flatMapLatest {
            flow {
                emit(TagsState.Loading)
                try {
                    emit(TagsState.Success(repository.getPopularTags(TAG_LIMIT)))
                } catch (e : CancellationException) {
                    throw e
                } catch (e : Exception) {
                    emit(TagsState.Error(e.message ?: "Loading error"))
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TagsState.Loading
        )

    private val searchFlow : Flow<PagingData<QuestionItem>> = combine(
        _searchState
            .map { it.inTitle?.trim().orEmpty() }
            .distinctUntilChanged()
            .debounce { query -> if (query.isEmpty()) 0L else 300L },
        _searchState
            .map { it.sort }
            .distinctUntilChanged(),
        site
    ) { query, sort, _ -> query to sort }
        .flatMapLatest { (query, sort) ->
            if (query.isEmpty()) {
                flowOf(PagingData.empty())
            } else  {
                repository.searchQuestions(
                    inTitle = query,
                    sort = sort.name
                )
            }
        }
        .cachedIn(viewModelScope)

    fun searchQuestions() : Flow<PagingData<QuestionItem>> = searchFlow

    fun updateSort(sort : SearchSort) {
        _searchState.update { it.copy(sort = sort) }
    }

    fun updateQuery(query : String) {
        _searchState.update { it.copy(inTitle = query) }
    }

    fun initQuery(query : String) {
        _searchState.update { if (it.inTitle == null) it.copy(inTitle = query) else it }
    }

    fun retryTags() {
        tagsReload.update { it + 1 }
    }

    private companion object {
        const val TAG_LIMIT = 60
    }
}