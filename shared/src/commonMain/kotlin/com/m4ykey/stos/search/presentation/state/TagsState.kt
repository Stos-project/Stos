package com.m4ykey.stos.search.presentation.state

import com.m4ykey.stos.search.domain.model.TagsItem

sealed interface TagsState {

    data object Loading : TagsState
    data class Success(val tags : List<TagsItem>) : TagsState
    data class Error(val message : String) : TagsState

}
