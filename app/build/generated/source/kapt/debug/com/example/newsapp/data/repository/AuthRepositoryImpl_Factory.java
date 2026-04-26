package com.example.newsapp.data.repository;

import com.example.newsapp.utils.SessionManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class AuthRepositoryImpl_Factory implements Factory<AuthRepositoryImpl> {
  private final Provider<SessionManager> sessionManagerProvider;

  public AuthRepositoryImpl_Factory(Provider<SessionManager> sessionManagerProvider) {
    this.sessionManagerProvider = sessionManagerProvider;
  }

  @Override
  public AuthRepositoryImpl get() {
    return newInstance(sessionManagerProvider.get());
  }

  public static AuthRepositoryImpl_Factory create(
      javax.inject.Provider<SessionManager> sessionManagerProvider) {
    return new AuthRepositoryImpl_Factory(Providers.asDaggerProvider(sessionManagerProvider));
  }

  public static AuthRepositoryImpl_Factory create(Provider<SessionManager> sessionManagerProvider) {
    return new AuthRepositoryImpl_Factory(sessionManagerProvider);
  }

  public static AuthRepositoryImpl newInstance(SessionManager sessionManager) {
    return new AuthRepositoryImpl(sessionManager);
  }
}
