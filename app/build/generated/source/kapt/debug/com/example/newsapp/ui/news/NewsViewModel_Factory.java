package com.example.newsapp.ui.news;

import com.example.newsapp.domain.repository.NewsRepository;
import com.example.newsapp.utils.SessionManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class NewsViewModel_Factory implements Factory<NewsViewModel> {
  private final Provider<NewsRepository> repositoryProvider;

  private final Provider<SessionManager> sessionManagerProvider;

  public NewsViewModel_Factory(Provider<NewsRepository> repositoryProvider,
      Provider<SessionManager> sessionManagerProvider) {
    this.repositoryProvider = repositoryProvider;
    this.sessionManagerProvider = sessionManagerProvider;
  }

  @Override
  public NewsViewModel get() {
    return newInstance(repositoryProvider.get(), sessionManagerProvider.get());
  }

  public static NewsViewModel_Factory create(
      javax.inject.Provider<NewsRepository> repositoryProvider,
      javax.inject.Provider<SessionManager> sessionManagerProvider) {
    return new NewsViewModel_Factory(Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(sessionManagerProvider));
  }

  public static NewsViewModel_Factory create(Provider<NewsRepository> repositoryProvider,
      Provider<SessionManager> sessionManagerProvider) {
    return new NewsViewModel_Factory(repositoryProvider, sessionManagerProvider);
  }

  public static NewsViewModel newInstance(NewsRepository repository,
      SessionManager sessionManager) {
    return new NewsViewModel(repository, sessionManager);
  }
}
