package com.ittay.selfreminder.notifications;

import com.ittay.selfreminder.data.repository.TaskRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class SnoozePickerActivity_MembersInjector implements MembersInjector<SnoozePickerActivity> {
  private final Provider<TaskRepository> repositoryProvider;

  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  public SnoozePickerActivity_MembersInjector(Provider<TaskRepository> repositoryProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    this.repositoryProvider = repositoryProvider;
    this.alarmSchedulerProvider = alarmSchedulerProvider;
  }

  public static MembersInjector<SnoozePickerActivity> create(
      Provider<TaskRepository> repositoryProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    return new SnoozePickerActivity_MembersInjector(repositoryProvider, alarmSchedulerProvider);
  }

  @Override
  public void injectMembers(SnoozePickerActivity instance) {
    injectRepository(instance, repositoryProvider.get());
    injectAlarmScheduler(instance, alarmSchedulerProvider.get());
  }

  @InjectedFieldSignature("com.ittay.selfreminder.notifications.SnoozePickerActivity.repository")
  public static void injectRepository(SnoozePickerActivity instance, TaskRepository repository) {
    instance.repository = repository;
  }

  @InjectedFieldSignature("com.ittay.selfreminder.notifications.SnoozePickerActivity.alarmScheduler")
  public static void injectAlarmScheduler(SnoozePickerActivity instance,
      AlarmScheduler alarmScheduler) {
    instance.alarmScheduler = alarmScheduler;
  }
}
