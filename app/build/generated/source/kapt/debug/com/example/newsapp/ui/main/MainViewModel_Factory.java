package com.example.newsapp.ui.main;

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
public final class MainViewModel_Factory implements Factory<MainViewModel> {
  private final Provider<NewsRepository> repositoryProvider;

  private final Provider<SessionManager> sessionManagerProvider;

  public MainViewModel_Factory(Provider<NewsRepository> repositoryProvider,
      Provider<SessionManager> sessionManagerProvider) {
    this.repositoryProvider = repositoryProvider;
    this.sessionManagerProvider = sessionManagerProvider;
  }

  @Override
  public MainViewModel get() {
    return newInstance(repositoryProvider.get(), sessionManagerProvider.get());
  }

  public static MainViewModel_Factory create(
      javax.inject.Provider<NewsRepository> repositoryProvider,
      javax.inject.Provider<SessionManager> sessionManagerProvider) {
    return new MainViewModel_Factory(Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(sessionManagerProvider));
  }

  public static MainViewModel_Factory create(Provider<NewsRepository> repositoryProvider,
      Provider<SessionManager> sessionManagerProvider) {
    return new MainViewModel_Factory(repositoryProvider, sessionManagerProvider);
  }

  public static MainViewModel newInstance(NewsRepository repository,
      SessionManager sessionManager) {
    return new MainViewModel(repository, sessionManager);
  }
}
