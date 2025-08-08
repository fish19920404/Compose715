package com.example.compose715.wan

import Article
import ArticleList
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ArticleModule(result: ArticleList?) : ViewModel() {

    private val _firstArticle = MutableLiveData<Article?>()
    val firstArticle: LiveData<Article?>
        get() = _firstArticle

    fun setCurrent(article: Article) {
        _firstArticle.value = article
    }
}