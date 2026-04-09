package com.ittay.selfreminder.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.ittay.selfreminder.data.model.Recurrence;
import com.ittay.selfreminder.data.model.SubTask;
import com.ittay.selfreminder.data.model.Task;
import com.ittay.selfreminder.data.model.TaskWithSubTasks;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TaskDao_Impl implements TaskDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Task> __insertionAdapterOfTask;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<Task> __deletionAdapterOfTask;

  private final EntityDeletionOrUpdateAdapter<Task> __updateAdapterOfTask;

  private final SharedSQLiteStatement __preparedStmtOfSoftDeleteTask;

  private final SharedSQLiteStatement __preparedStmtOfRestoreTask;

  private final SharedSQLiteStatement __preparedStmtOfPurgeOldDeletedTasks;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllFromBin;

  public TaskDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTask = new EntityInsertionAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `tasks` (`id`,`title`,`description`,`dueDateTimeMillis`,`reminderDateTimeMillis`,`recurrence`,`recurrenceIntervalDays`,`isCompleted`,`isDeleted`,`deletedReason`,`deletedAtMillis`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Task entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDescription());
        if (entity.getDueDateTimeMillis() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getDueDateTimeMillis());
        }
        if (entity.getReminderDateTimeMillis() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getReminderDateTimeMillis());
        }
        final String _tmp = __converters.fromRecurrence(entity.getRecurrence());
        statement.bindString(6, _tmp);
        statement.bindLong(7, entity.getRecurrenceIntervalDays());
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        final int _tmp_2 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(9, _tmp_2);
        statement.bindString(10, entity.getDeletedReason());
        if (entity.getDeletedAtMillis() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getDeletedAtMillis());
        }
        statement.bindLong(12, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfTask = new EntityDeletionOrUpdateAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `tasks` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Task entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfTask = new EntityDeletionOrUpdateAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `tasks` SET `id` = ?,`title` = ?,`description` = ?,`dueDateTimeMillis` = ?,`reminderDateTimeMillis` = ?,`recurrence` = ?,`recurrenceIntervalDays` = ?,`isCompleted` = ?,`isDeleted` = ?,`deletedReason` = ?,`deletedAtMillis` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Task entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDescription());
        if (entity.getDueDateTimeMillis() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getDueDateTimeMillis());
        }
        if (entity.getReminderDateTimeMillis() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getReminderDateTimeMillis());
        }
        final String _tmp = __converters.fromRecurrence(entity.getRecurrence());
        statement.bindString(6, _tmp);
        statement.bindLong(7, entity.getRecurrenceIntervalDays());
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        final int _tmp_2 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(9, _tmp_2);
        statement.bindString(10, entity.getDeletedReason());
        if (entity.getDeletedAtMillis() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getDeletedAtMillis());
        }
        statement.bindLong(12, entity.getCreatedAt());
        statement.bindLong(13, entity.getId());
      }
    };
    this.__preparedStmtOfSoftDeleteTask = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tasks SET isDeleted = 1, isCompleted = ?, deletedReason = ?, deletedAtMillis = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfRestoreTask = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tasks SET isDeleted = 0, isCompleted = 0, deletedReason = '', deletedAtMillis = NULL WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfPurgeOldDeletedTasks = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM tasks WHERE isDeleted = 1 AND deletedAtMillis < ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllFromBin = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM tasks WHERE isDeleted = 1";
        return _query;
      }
    };
  }

  @Override
  public Object insertTask(final Task task, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTask.insertAndReturnId(task);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteTask(final Task task, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfTask.handle(task);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTask(final Task task, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTask.handle(task);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object softDeleteTask(final long id, final String reason, final long now,
      final boolean isCompleted, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSoftDeleteTask.acquire();
        int _argIndex = 1;
        final int _tmp = isCompleted ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindString(_argIndex, reason);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, now);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSoftDeleteTask.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object restoreTask(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfRestoreTask.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfRestoreTask.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object purgeOldDeletedTasks(final long thresholdMillis,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfPurgeOldDeletedTasks.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, thresholdMillis);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfPurgeOldDeletedTasks.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllFromBin(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllFromBin.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllFromBin.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TaskWithSubTasks>> observeActiveTasks() {
    final String _sql = "SELECT * FROM tasks WHERE isDeleted = 0 ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"sub_tasks",
        "tasks"}, new Callable<List<TaskWithSubTasks>>() {
      @Override
      @NonNull
      public List<TaskWithSubTasks> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfDueDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTimeMillis");
            final int _cursorIndexOfReminderDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderDateTimeMillis");
            final int _cursorIndexOfRecurrence = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrence");
            final int _cursorIndexOfRecurrenceIntervalDays = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceIntervalDays");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
            final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
            final int _cursorIndexOfDeletedReason = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedReason");
            final int _cursorIndexOfDeletedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedAtMillis");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<SubTask>> _collectionSubTasks = new LongSparseArray<ArrayList<SubTask>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSubTasks.containsKey(_tmpKey)) {
                _collectionSubTasks.put(_tmpKey, new ArrayList<SubTask>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsubTasksAscomIttaySelfreminderDataModelSubTask(_collectionSubTasks);
            final List<TaskWithSubTasks> _result = new ArrayList<TaskWithSubTasks>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final TaskWithSubTasks _item;
              final Task _tmpTask;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final Long _tmpDueDateTimeMillis;
              if (_cursor.isNull(_cursorIndexOfDueDateTimeMillis)) {
                _tmpDueDateTimeMillis = null;
              } else {
                _tmpDueDateTimeMillis = _cursor.getLong(_cursorIndexOfDueDateTimeMillis);
              }
              final Long _tmpReminderDateTimeMillis;
              if (_cursor.isNull(_cursorIndexOfReminderDateTimeMillis)) {
                _tmpReminderDateTimeMillis = null;
              } else {
                _tmpReminderDateTimeMillis = _cursor.getLong(_cursorIndexOfReminderDateTimeMillis);
              }
              final Recurrence _tmpRecurrence;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfRecurrence);
              _tmpRecurrence = __converters.toRecurrence(_tmp);
              final int _tmpRecurrenceIntervalDays;
              _tmpRecurrenceIntervalDays = _cursor.getInt(_cursorIndexOfRecurrenceIntervalDays);
              final boolean _tmpIsCompleted;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
              _tmpIsCompleted = _tmp_1 != 0;
              final boolean _tmpIsDeleted;
              final int _tmp_2;
              _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
              _tmpIsDeleted = _tmp_2 != 0;
              final String _tmpDeletedReason;
              _tmpDeletedReason = _cursor.getString(_cursorIndexOfDeletedReason);
              final Long _tmpDeletedAtMillis;
              if (_cursor.isNull(_cursorIndexOfDeletedAtMillis)) {
                _tmpDeletedAtMillis = null;
              } else {
                _tmpDeletedAtMillis = _cursor.getLong(_cursorIndexOfDeletedAtMillis);
              }
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpTask = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDateTimeMillis,_tmpReminderDateTimeMillis,_tmpRecurrence,_tmpRecurrenceIntervalDays,_tmpIsCompleted,_tmpIsDeleted,_tmpDeletedReason,_tmpDeletedAtMillis,_tmpCreatedAt);
              final ArrayList<SubTask> _tmpSubTasksCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpSubTasksCollection = _collectionSubTasks.get(_tmpKey_1);
              _item = new TaskWithSubTasks(_tmpTask,_tmpSubTasksCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<TaskWithSubTasks>> observeDeletedTasks() {
    final String _sql = "SELECT * FROM tasks WHERE isDeleted = 1 ORDER BY deletedAtMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"sub_tasks",
        "tasks"}, new Callable<List<TaskWithSubTasks>>() {
      @Override
      @NonNull
      public List<TaskWithSubTasks> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfDueDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTimeMillis");
            final int _cursorIndexOfReminderDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderDateTimeMillis");
            final int _cursorIndexOfRecurrence = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrence");
            final int _cursorIndexOfRecurrenceIntervalDays = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceIntervalDays");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
            final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
            final int _cursorIndexOfDeletedReason = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedReason");
            final int _cursorIndexOfDeletedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedAtMillis");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<SubTask>> _collectionSubTasks = new LongSparseArray<ArrayList<SubTask>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSubTasks.containsKey(_tmpKey)) {
                _collectionSubTasks.put(_tmpKey, new ArrayList<SubTask>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsubTasksAscomIttaySelfreminderDataModelSubTask(_collectionSubTasks);
            final List<TaskWithSubTasks> _result = new ArrayList<TaskWithSubTasks>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final TaskWithSubTasks _item;
              final Task _tmpTask;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final Long _tmpDueDateTimeMillis;
              if (_cursor.isNull(_cursorIndexOfDueDateTimeMillis)) {
                _tmpDueDateTimeMillis = null;
              } else {
                _tmpDueDateTimeMillis = _cursor.getLong(_cursorIndexOfDueDateTimeMillis);
              }
              final Long _tmpReminderDateTimeMillis;
              if (_cursor.isNull(_cursorIndexOfReminderDateTimeMillis)) {
                _tmpReminderDateTimeMillis = null;
              } else {
                _tmpReminderDateTimeMillis = _cursor.getLong(_cursorIndexOfReminderDateTimeMillis);
              }
              final Recurrence _tmpRecurrence;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfRecurrence);
              _tmpRecurrence = __converters.toRecurrence(_tmp);
              final int _tmpRecurrenceIntervalDays;
              _tmpRecurrenceIntervalDays = _cursor.getInt(_cursorIndexOfRecurrenceIntervalDays);
              final boolean _tmpIsCompleted;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
              _tmpIsCompleted = _tmp_1 != 0;
              final boolean _tmpIsDeleted;
              final int _tmp_2;
              _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
              _tmpIsDeleted = _tmp_2 != 0;
              final String _tmpDeletedReason;
              _tmpDeletedReason = _cursor.getString(_cursorIndexOfDeletedReason);
              final Long _tmpDeletedAtMillis;
              if (_cursor.isNull(_cursorIndexOfDeletedAtMillis)) {
                _tmpDeletedAtMillis = null;
              } else {
                _tmpDeletedAtMillis = _cursor.getLong(_cursorIndexOfDeletedAtMillis);
              }
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpTask = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDateTimeMillis,_tmpReminderDateTimeMillis,_tmpRecurrence,_tmpRecurrenceIntervalDays,_tmpIsCompleted,_tmpIsDeleted,_tmpDeletedReason,_tmpDeletedAtMillis,_tmpCreatedAt);
              final ArrayList<SubTask> _tmpSubTasksCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpSubTasksCollection = _collectionSubTasks.get(_tmpKey_1);
              _item = new TaskWithSubTasks(_tmpTask,_tmpSubTasksCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getTaskWithSubTasks(final long id,
      final Continuation<? super TaskWithSubTasks> $completion) {
    final String _sql = "SELECT * FROM tasks WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<TaskWithSubTasks>() {
      @Override
      @Nullable
      public TaskWithSubTasks call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfDueDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTimeMillis");
            final int _cursorIndexOfReminderDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderDateTimeMillis");
            final int _cursorIndexOfRecurrence = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrence");
            final int _cursorIndexOfRecurrenceIntervalDays = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceIntervalDays");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
            final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
            final int _cursorIndexOfDeletedReason = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedReason");
            final int _cursorIndexOfDeletedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedAtMillis");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<SubTask>> _collectionSubTasks = new LongSparseArray<ArrayList<SubTask>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSubTasks.containsKey(_tmpKey)) {
                _collectionSubTasks.put(_tmpKey, new ArrayList<SubTask>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsubTasksAscomIttaySelfreminderDataModelSubTask(_collectionSubTasks);
            final TaskWithSubTasks _result;
            if (_cursor.moveToFirst()) {
              final Task _tmpTask;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final Long _tmpDueDateTimeMillis;
              if (_cursor.isNull(_cursorIndexOfDueDateTimeMillis)) {
                _tmpDueDateTimeMillis = null;
              } else {
                _tmpDueDateTimeMillis = _cursor.getLong(_cursorIndexOfDueDateTimeMillis);
              }
              final Long _tmpReminderDateTimeMillis;
              if (_cursor.isNull(_cursorIndexOfReminderDateTimeMillis)) {
                _tmpReminderDateTimeMillis = null;
              } else {
                _tmpReminderDateTimeMillis = _cursor.getLong(_cursorIndexOfReminderDateTimeMillis);
              }
              final Recurrence _tmpRecurrence;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfRecurrence);
              _tmpRecurrence = __converters.toRecurrence(_tmp);
              final int _tmpRecurrenceIntervalDays;
              _tmpRecurrenceIntervalDays = _cursor.getInt(_cursorIndexOfRecurrenceIntervalDays);
              final boolean _tmpIsCompleted;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
              _tmpIsCompleted = _tmp_1 != 0;
              final boolean _tmpIsDeleted;
              final int _tmp_2;
              _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
              _tmpIsDeleted = _tmp_2 != 0;
              final String _tmpDeletedReason;
              _tmpDeletedReason = _cursor.getString(_cursorIndexOfDeletedReason);
              final Long _tmpDeletedAtMillis;
              if (_cursor.isNull(_cursorIndexOfDeletedAtMillis)) {
                _tmpDeletedAtMillis = null;
              } else {
                _tmpDeletedAtMillis = _cursor.getLong(_cursorIndexOfDeletedAtMillis);
              }
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpTask = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDateTimeMillis,_tmpReminderDateTimeMillis,_tmpRecurrence,_tmpRecurrenceIntervalDays,_tmpIsCompleted,_tmpIsDeleted,_tmpDeletedReason,_tmpDeletedAtMillis,_tmpCreatedAt);
              final ArrayList<SubTask> _tmpSubTasksCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpSubTasksCollection = _collectionSubTasks.get(_tmpKey_1);
              _result = new TaskWithSubTasks(_tmpTask,_tmpSubTasksCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getTask(final long id, final Continuation<? super Task> $completion) {
    final String _sql = "SELECT * FROM tasks WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Task>() {
      @Override
      @Nullable
      public Task call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTimeMillis");
          final int _cursorIndexOfReminderDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderDateTimeMillis");
          final int _cursorIndexOfRecurrence = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrence");
          final int _cursorIndexOfRecurrenceIntervalDays = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceIntervalDays");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfDeletedReason = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedReason");
          final int _cursorIndexOfDeletedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedAtMillis");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final Task _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final Long _tmpDueDateTimeMillis;
            if (_cursor.isNull(_cursorIndexOfDueDateTimeMillis)) {
              _tmpDueDateTimeMillis = null;
            } else {
              _tmpDueDateTimeMillis = _cursor.getLong(_cursorIndexOfDueDateTimeMillis);
            }
            final Long _tmpReminderDateTimeMillis;
            if (_cursor.isNull(_cursorIndexOfReminderDateTimeMillis)) {
              _tmpReminderDateTimeMillis = null;
            } else {
              _tmpReminderDateTimeMillis = _cursor.getLong(_cursorIndexOfReminderDateTimeMillis);
            }
            final Recurrence _tmpRecurrence;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfRecurrence);
            _tmpRecurrence = __converters.toRecurrence(_tmp);
            final int _tmpRecurrenceIntervalDays;
            _tmpRecurrenceIntervalDays = _cursor.getInt(_cursorIndexOfRecurrenceIntervalDays);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpDeletedReason;
            _tmpDeletedReason = _cursor.getString(_cursorIndexOfDeletedReason);
            final Long _tmpDeletedAtMillis;
            if (_cursor.isNull(_cursorIndexOfDeletedAtMillis)) {
              _tmpDeletedAtMillis = null;
            } else {
              _tmpDeletedAtMillis = _cursor.getLong(_cursorIndexOfDeletedAtMillis);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDateTimeMillis,_tmpReminderDateTimeMillis,_tmpRecurrence,_tmpRecurrenceIntervalDays,_tmpIsCompleted,_tmpIsDeleted,_tmpDeletedReason,_tmpDeletedAtMillis,_tmpCreatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getActiveTasksWithReminders(final Continuation<? super List<Task>> $completion) {
    final String _sql = "SELECT * FROM tasks WHERE isDeleted = 0 AND reminderDateTimeMillis IS NOT NULL";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTimeMillis");
          final int _cursorIndexOfReminderDateTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderDateTimeMillis");
          final int _cursorIndexOfRecurrence = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrence");
          final int _cursorIndexOfRecurrenceIntervalDays = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceIntervalDays");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfDeletedReason = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedReason");
          final int _cursorIndexOfDeletedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "deletedAtMillis");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final Long _tmpDueDateTimeMillis;
            if (_cursor.isNull(_cursorIndexOfDueDateTimeMillis)) {
              _tmpDueDateTimeMillis = null;
            } else {
              _tmpDueDateTimeMillis = _cursor.getLong(_cursorIndexOfDueDateTimeMillis);
            }
            final Long _tmpReminderDateTimeMillis;
            if (_cursor.isNull(_cursorIndexOfReminderDateTimeMillis)) {
              _tmpReminderDateTimeMillis = null;
            } else {
              _tmpReminderDateTimeMillis = _cursor.getLong(_cursorIndexOfReminderDateTimeMillis);
            }
            final Recurrence _tmpRecurrence;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfRecurrence);
            _tmpRecurrence = __converters.toRecurrence(_tmp);
            final int _tmpRecurrenceIntervalDays;
            _tmpRecurrenceIntervalDays = _cursor.getInt(_cursorIndexOfRecurrenceIntervalDays);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpDeletedReason;
            _tmpDeletedReason = _cursor.getString(_cursorIndexOfDeletedReason);
            final Long _tmpDeletedAtMillis;
            if (_cursor.isNull(_cursorIndexOfDeletedAtMillis)) {
              _tmpDeletedAtMillis = null;
            } else {
              _tmpDeletedAtMillis = _cursor.getLong(_cursorIndexOfDeletedAtMillis);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDateTimeMillis,_tmpReminderDateTimeMillis,_tmpRecurrence,_tmpRecurrenceIntervalDays,_tmpIsCompleted,_tmpIsDeleted,_tmpDeletedReason,_tmpDeletedAtMillis,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshipsubTasksAscomIttaySelfreminderDataModelSubTask(
      @NonNull final LongSparseArray<ArrayList<SubTask>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipsubTasksAscomIttaySelfreminderDataModelSubTask(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`taskId`,`title`,`reminderDateTimeMillis`,`isCompleted` FROM `sub_tasks` WHERE `taskId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "taskId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfTaskId = 1;
      final int _cursorIndexOfTitle = 2;
      final int _cursorIndexOfReminderDateTimeMillis = 3;
      final int _cursorIndexOfIsCompleted = 4;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<SubTask> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final SubTask _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpTaskId;
          _tmpTaskId = _cursor.getLong(_cursorIndexOfTaskId);
          final String _tmpTitle;
          _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
          final Long _tmpReminderDateTimeMillis;
          if (_cursor.isNull(_cursorIndexOfReminderDateTimeMillis)) {
            _tmpReminderDateTimeMillis = null;
          } else {
            _tmpReminderDateTimeMillis = _cursor.getLong(_cursorIndexOfReminderDateTimeMillis);
          }
          final boolean _tmpIsCompleted;
          final int _tmp;
          _tmp = _cursor.getInt(_cursorIndexOfIsCompleted);
          _tmpIsCompleted = _tmp != 0;
          _item_1 = new SubTask(_tmpId,_tmpTaskId,_tmpTitle,_tmpReminderDateTimeMillis,_tmpIsCompleted);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
