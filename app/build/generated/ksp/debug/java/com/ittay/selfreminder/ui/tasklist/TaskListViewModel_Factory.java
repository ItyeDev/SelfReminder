package com.ittay.selfreminder.ui.tasklist;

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
public final class TaskListViewModel_Factory implements Factory<TaskListViewModel> {
  private final Provider<TaskRepository> repositoryProvider;

  public TaskListViewModel_Factory(Provider<TaskRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public TaskListViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static TaskListViewModel_Factory create(Provider<TaskRepository> repositoryProvider) {
    return new TaskListViewModel_Factory(repositoryProvider);
  }

  public static TaskListViewModel newInstance(TaskRepository repository) {
    return new TaskListViewModel(repository);
  }
}
