package com.example.newsapp.ui.screens;

import android.os.Parcelable;
import androidx.compose.foundation.layout.*;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.material.icons.Icons;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.text.input.ImeAction;
import androidx.compose.ui.text.input.KeyboardCapitalization;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.navigation.NavController;
import com.example.newsapp.domain.model.Article;
import com.example.newsapp.ui.main.MainViewModel;
import kotlinx.parcelize.Parcelize;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000,\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u001a\u0010\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0003H\u0003\u001a&\u0010\u0004\u001a\u00020\u00012\u0006\u0010\u0005\u001a\u00020\u00062\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\b\u001a\u00020\tH\u0007\u001a4\u0010\n\u001a\u00020\u00012\b\u0010\u0007\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\u000e2\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u0005\u001a\u00020\u0006H\u0002\u00a8\u0006\u000f"}, d2 = {"SectionTitle", "", "text", "", "WriteNewsScreen", "navController", "Landroidx/navigation/NavController;", "articleId", "viewModel", "Lcom/example/newsapp/ui/main/MainViewModel;", "submitArticle", "formState", "Lcom/example/newsapp/ui/screens/ArticleFormState;", "existingArticle", "Lcom/example/newsapp/domain/model/Article;", "app_debug"})
public final class WriteNewsScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable()
    public static final void WriteNewsScreen(@org.jetbrains.annotations.NotNull()
    androidx.navigation.NavController navController, @org.jetbrains.annotations.Nullable()
    java.lang.String articleId, @org.jetbrains.annotations.NotNull()
    com.example.newsapp.ui.main.MainViewModel viewModel) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void SectionTitle(java.lang.String text) {
    }
    
    private static final void submitArticle(java.lang.String articleId, com.example.newsapp.ui.screens.ArticleFormState formState, com.example.newsapp.domain.model.Article existingArticle, com.example.newsapp.ui.main.MainViewModel viewModel, androidx.navigation.NavController navController) {
    }
}