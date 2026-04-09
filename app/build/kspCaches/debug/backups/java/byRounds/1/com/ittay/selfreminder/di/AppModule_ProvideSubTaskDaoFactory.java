package com.ittay.selfreminder.di;

import com.ittay.selfreminder.data.db.AppDatabase;
import com.ittay.selfreminder.data.db.SubTaskDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "deprecation"
})
public final class AppModule_ProvideSubTaskDaoFactory implements Factory<SubTaskDao> {
  private final Provider<AppDatabase> dbProvider;

  public AppModule_ProvideSubTaskDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public SubTaskDao get() {
    return provideSubTaskDao(dbProvider.get());
  }

  public static AppModule_ProvideSubTaskDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new AppModule_ProvideSubTaskDaoFactory(dbProvider);
  }

  public static SubTaskDao provideSubTaskDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideSubTaskDao(db));
  }
}
