package com.ittay.selfreminder.ui.taskdetail;

import androidx.lifecycle.SavedStateHandle;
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
public final class TaskDetailViewModel_Factory implements Factory<TaskDetailViewModel> {
  private final Provider<TaskRepository> repositoryProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public TaskDetailViewModel_Factory(Provider<TaskRepository> repositoryProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.repositoryProvider = repositoryProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public TaskDetailViewModel get() {
    return newInstance(repositoryProvider.get(), savedStateHandleProvider.get());
  }

  public static TaskDetailViewModel_Factory create(Provider<TaskRepository> repositoryProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new TaskDetailViewModel_Factory(repositoryProvider, savedStateHandleProvider);
  }

  public static TaskDetailViewModel newInstance(TaskRepository repository,
      SavedStateHandle savedStateHandle) {
    return new TaskDetailViewModel(repository, savedStateHandle);
  }
}
