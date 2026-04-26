package com.example.newsapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.newsapp.domain.model.Article
import com.example.newsapp.ui.components.*
import com.example.newsapp.ui.main.MainViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MainViewModel = hiltViewModel()
) {
    val headlines by viewModel.headlines.collectAsState()
    val trending by viewModel.trending.collectAsState()
    val worldNews by viewModel.worldNews.collectAsState()
    val technology by viewModel.technology.collectAsState()
    val opinion by viewModel.opinion.collectAsState()
    
    val isAdmin = viewModel.sessionManager.isAdmin()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // HERO SECTION
        item {
            if (headlines.isNotEmpty()) {
                HeroArticleCard(
                    article = headlines.first(),
                    onClick = { navController.navigate("detail/${headlines.first().id}") }
                )
            }
        }

        // TRENDING
        if (trending.isNotEmpty()) {
            item {
                SectionHeader(title = "Trending")
                HorizontalArticleList(
                    articles = trending,
                    onArticleClick = { navController.navigate("detail/${it.id}") }
                )
            }
        }

        // WORLD NEWS
        if (worldNews.isNotEmpty()) {
            item {
                SectionHeader(title = "World News")
            }
            items(worldNews.take(5)) { article ->
                FeaturedArticleCard(
                    article = article,
                    onClick = { navController.navigate("detail/${article.id}") },
                    onDelete = if (isAdmin) { { viewModel.deleteArticle(article.id) } } else null
                )
            }
        }

        // OPINION & EDITORIAL
        if (opinion.isNotEmpty()) {
            item {
                SectionHeader(title = "Opinion & Editorial")
                OpinionArticleList(
                    articles = opinion,
                    onArticleClick = { navController.navigate("detail/${it.id}") }
                )
            }
        }

        // TECHNOLOGY
        if (technology.isNotEmpty()) {
            item {
                SectionHeader(title = "Technology")
            }
            items(technology.chunked(2)) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { article ->
                        Box(modifier = Modifier.weight(1f)) {
                            GridArticleCard(
                                article = article,
                                onClick = { navController.navigate("detail/${article.id}") }
                            )
                            if (isAdmin) {
                                IconButton(
                                    onClick = { viewModel.deleteArticle(article.id) },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
