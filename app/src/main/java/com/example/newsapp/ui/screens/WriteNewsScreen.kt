package com.example.newsapp.ui.screens

import android.os.Parcelable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.newsapp.domain.model.Article
import com.example.newsapp.ui.main.MainViewModel
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// ─── State Management ─────────────────────────────────────────────

@Parcelize
data class ArticleFormState(
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val category: String = "World",
    val imageUrl: String = "",
    val author: String = ""
) : Parcelable {
    val isTitleValid: Boolean get() = title.trim().length >= 3
    val isSummaryValid: Boolean get() = summary.trim().length >= 10
    val isContentValid: Boolean get() = content.trim().length >= 50
    val isValid: Boolean get() = isTitleValid && isSummaryValid && isContentValid
}

// ─── Screen ───────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteNewsScreen(
    navController: NavController,
    articleId: String? = null,
    viewModel: MainViewModel = hiltViewModel()
) {
    val headlines by viewModel.headlines.collectAsState()
    val worldNews by viewModel.worldNews.collectAsState()
    val technology by viewModel.technology.collectAsState()
    val opinion by viewModel.opinion.collectAsState()
    val trending by viewModel.trending.collectAsState()

    val allArticles = remember(headlines, worldNews, technology, opinion, trending) {
        headlines + worldNews + technology + opinion + trending
    }

    val existingArticle by remember(articleId, allArticles) {
        derivedStateOf { allArticles.find { it.id == articleId } }
    }

    var formState by rememberSaveable(existingArticle) {
        mutableStateOf(
            ArticleFormState(
                title = existingArticle?.title ?: "",
                summary = existingArticle?.summary ?: "",
                content = existingArticle?.content ?: "",
                category = existingArticle?.category ?: "World",
                imageUrl = existingArticle?.imageUrl ?: "",
                author = existingArticle?.author
                    ?: viewModel.sessionManager.currentUser.value?.username
                    ?: "Admin"
            )
        )
    }

    var showUnsavedDialog by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    val categories = listOf("World", "Technology", "Opinion", "Trending", "Headlines", "Business", "Sports")
    val isEditing = articleId != null
    val hasChanges = remember(existingArticle, formState) {
        val changes = existingArticle?.let { article ->
            formState.title != article.title ||
                    formState.summary != article.summary ||
                    formState.content != article.content ||
                    formState.category != article.category ||
                    formState.imageUrl != article.imageUrl ||
                    formState.author != article.author
        } ?: (formState != ArticleFormState())
        changes == true
    }

    // Handle back navigation with unsaved changes
    BackHandler(enabled = hasChanges) {
        showUnsavedDialog = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit News" else "Write News",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (hasChanges) showUnsavedDialog = true
                        else navController.popBackStack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                actions = {
                    val canSubmit = formState.isValid
                    IconButton(
                        onClick = {
                            if (!canSubmit) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Please fix validation errors before publishing"
                                    )
                                }
                                return@IconButton
                            }
                            submitArticle(
                                articleId = articleId,
                                formState = formState,
                                existingArticle = existingArticle,
                                viewModel = viewModel,
                                navController = navController
                            )
                        },
                        enabled = canSubmit
                    ) {
                        Icon(
                            Icons.Default.Done,
                            contentDescription = if (isEditing) "Update article" else "Publish article"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // ── Image Preview ──────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (formState.imageUrl.isNotBlank()) {
                        Image(
                            painter = rememberAsyncImagePainter(
                                model = formState.imageUrl,
                                error = painterResource(android.R.drawable.ic_menu_gallery)
                            ),
                            contentDescription = "Article header image preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.Image,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No image selected",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ── Basic Info Section ─────────────────────────────────
            SectionTitle("Basic Information")

            OutlinedTextField(
                value = formState.title,
                onValueChange = { formState = formState.copy(title = it) },
                label = { Text("Title *") },
                modifier = Modifier.fillMaxWidth(),
                isError = formState.title.isNotBlank() && !formState.isTitleValid,
                supportingText = {
                    if (formState.title.isNotBlank() && !formState.isTitleValid) {
                        Text("Title must be at least 3 characters", color = MaterialTheme.colorScheme.error)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = showCategoryMenu,
                onExpandedChange = { showCategoryMenu = it }
            ) {
                OutlinedTextField(
                    value = formState.category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryMenu) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = showCategoryMenu,
                    onDismissRequest = { showCategoryMenu = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                formState = formState.copy(category = category)
                                showCategoryMenu = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = formState.author,
                onValueChange = { formState = formState.copy(author = it) },
                label = { Text("Author") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            OutlinedTextField(
                value = formState.imageUrl,
                onValueChange = { formState = formState.copy(imageUrl = it) },
                label = { Text("Image URL") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            // ── Content Section ────────────────────────────────────
            SectionTitle("Content")

            OutlinedTextField(
                value = formState.summary,
                onValueChange = { formState = formState.copy(summary = it) },
                label = { Text("Summary *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                isError = formState.summary.isNotBlank() && !formState.isSummaryValid,
                supportingText = {
                    if (formState.summary.isNotBlank() && !formState.isSummaryValid) {
                        Text("Summary must be at least 10 characters", color = MaterialTheme.colorScheme.error)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                )
            )

            OutlinedTextField(
                value = formState.content,
                onValueChange = { formState = formState.copy(content = it) },
                label = { Text("Full Content *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 12,
                isError = formState.content.isNotBlank() && !formState.isContentValid,
                supportingText = {
                    if (formState.content.isNotBlank() && !formState.isContentValid) {
                        Text("Content must be at least 50 characters", color = MaterialTheme.colorScheme.error)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default
                )
            )

            // ── Submit Button ──────────────────────────────────────
            val buttonText = if (isEditing) "Update News" else "Publish News"
            Button(
                onClick = {
                    submitArticle(
                        articleId = articleId,
                        formState = formState,
                        existingArticle = existingArticle,
                        viewModel = viewModel,
                        navController = navController
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = formState.isValid
            ) {
                Text(buttonText)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // ── Unsaved Changes Dialog ─────────────────────────────────
    if (showUnsavedDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            title = { Text("Unsaved Changes") },
            text = { Text("You have unsaved changes. Are you sure you want to leave?") },
            confirmButton = {
                TextButton(onClick = { navController.popBackStack() }) {
                    Text("Discard")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnsavedDialog = false }) {
                    Text("Keep Editing")
                }
            }
        )
    }
}

// ─── Helper Composables ───────────────────────────────────────────

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp)
    )
}

// ─── Helper Functions ─────────────────────────────────────────────

private fun submitArticle(
    articleId: String?,
    formState: ArticleFormState,
    existingArticle: Article?,
    viewModel: MainViewModel,
    navController: NavController
) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())

    val article = Article(
        id = articleId ?: UUID.randomUUID().toString(),
        title = formState.title.trim(),
        summary = formState.summary.trim(),
        content = formState.content.trim(),
        category = formState.category,
        imageUrl = formState.imageUrl.trim().ifBlank { "https://via.placeholder.com/600x400" },
        author = formState.author.trim(),
        publishedAt = existingArticle?.publishedAt ?: dateFormat.format(Date())
    )

    if (articleId == null) {
        viewModel.addArticle(article)
    } else {
        viewModel.updateArticle(article)
    }
    navController.popBackStack()
}