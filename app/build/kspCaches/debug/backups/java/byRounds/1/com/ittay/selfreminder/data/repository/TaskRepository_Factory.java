package com.ittay.selfreminder.data.repository;

import com.ittay.selfreminder.data.db.SubTaskDao;
import com.ittay.selfreminder.data.db.TaskDao;
import com.ittay.selfreminder.notifications.AlarmScheduler;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "deprecation"
})
public final class TaskRepository_Factory implements Factory<TaskRepository> {
  private final Provider<TaskDao> taskDaoProvider;

  private final Provider<SubTaskDao> subTaskDaoProvider;

  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  public TaskRepository_Factory(Provider<TaskDao> taskDaoProvider,
      Provider<SubTaskDao> subTaskDaoProvider, Provider<AlarmScheduler> alarmSchedulerProvider) {
    this.taskDaoProvider = taskDaoProvider;
    this.subTaskDaoProvider = subTaskDaoProvider;
    this.alarmSchedulerProvider = alarmSchedulerProvider;
  }

  @Override
  public TaskRepository get() {
    return newInstance(taskDaoProvider.get(), subTaskDaoProvider.get(), alarmSchedulerProvider.get());
  }

  public static TaskRepository_Factory create(Provider<TaskDao> taskDaoProvider,
      Provider<SubTaskDao> subTaskDaoProvider, Provider<AlarmScheduler> alarmSchedulerProvider) {
    return new TaskRepository_Factory(taskDaoProvider, subTaskDaoProvider, alarmSchedulerProvider);
  }

  public static TaskRepository newInstance(TaskDao taskDao, SubTaskDao subTaskDao,
      AlarmScheduler alarmScheduler) {
    return new TaskRepository(taskDao, subTaskDao, alarmScheduler);
  }
}
