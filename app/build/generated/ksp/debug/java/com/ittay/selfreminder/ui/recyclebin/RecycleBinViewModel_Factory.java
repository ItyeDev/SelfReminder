package com.ittay.selfreminder.ui.recyclebin;

import com.ittay.selfreminder.data.repository.TaskRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class RecycleBinViewModel_Factory implements Factory<RecycleBinViewModel> {
  private final Provider<TaskRepository> repositoryProvider;

  public RecycleBinViewModel_Factory(Provider<TaskRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public RecycleBinViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static RecycleBinViewModel_Factory create(Provider<TaskRepository> repositoryProvider) {
    return new RecycleBinViewModel_Factory(repositoryProvider);
  }

  public static RecycleBinViewModel newInstance(TaskRepository repository) {
    return new RecycleBinViewModel(repository);
  }
}
