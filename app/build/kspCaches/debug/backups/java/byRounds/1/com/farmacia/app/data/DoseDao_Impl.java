package com.farmacia.app.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.farmacia.app.model.Dose;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DoseDao_Impl implements DoseDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Dose> __insertionAdapterOfDose;

  private final EntityDeletionOrUpdateAdapter<Dose> __updateAdapterOfDose;

  private final SharedSQLiteStatement __preparedStmtOfDeletarPorId;

  public DoseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDose = new EntityInsertionAdapter<Dose>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `doses` (`id`,`remedioId`,`remedioNomeSnapshot`,`descricaoDoseSnapshot`,`dataHoraPrevista`,`dataHoraTomada`,`status`,`qtdAdiamentos`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Dose entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getRemedioId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getRemedioId());
        }
        statement.bindString(3, entity.getRemedioNomeSnapshot());
        statement.bindString(4, entity.getDescricaoDoseSnapshot());
        statement.bindString(5, entity.getDataHoraPrevista());
        if (entity.getDataHoraTomada() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getDataHoraTomada());
        }
        statement.bindString(7, entity.getStatus());
        statement.bindLong(8, entity.getQtdAdiamentos());
      }
    };
    this.__updateAdapterOfDose = new EntityDeletionOrUpdateAdapter<Dose>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `doses` SET `id` = ?,`remedioId` = ?,`remedioNomeSnapshot` = ?,`descricaoDoseSnapshot` = ?,`dataHoraPrevista` = ?,`dataHoraTomada` = ?,`status` = ?,`qtdAdiamentos` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Dose entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getRemedioId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getRemedioId());
        }
        statement.bindString(3, entity.getRemedioNomeSnapshot());
        statement.bindString(4, entity.getDescricaoDoseSnapshot());
        statement.bindString(5, entity.getDataHoraPrevista());
        if (entity.getDataHoraTomada() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getDataHoraTomada());
        }
        statement.bindString(7, entity.getStatus());
        statement.bindLong(8, entity.getQtdAdiamentos());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__preparedStmtOfDeletarPorId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM doses WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object inserir(final Dose dose, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfDose.insertAndReturnId(dose);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object atualizar(final Dose dose, final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        int _total = 0;
        __db.beginTransaction();
        try {
          _total += __updateAdapterOfDose.handle(dose);
          __db.setTransactionSuccessful();
          return _total;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deletarPorId(final int id, final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeletarPorId.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            final Integer _result = _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeletarPorId.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object listarTodas(final Continuation<? super List<Dose>> $completion) {
    final String _sql = "SELECT * FROM doses ORDER BY dataHoraPrevista DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Dose>>() {
      @Override
      @NonNull
      public List<Dose> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemedioId = CursorUtil.getColumnIndexOrThrow(_cursor, "remedioId");
          final int _cursorIndexOfRemedioNomeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "remedioNomeSnapshot");
          final int _cursorIndexOfDescricaoDoseSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "descricaoDoseSnapshot");
          final int _cursorIndexOfDataHoraPrevista = CursorUtil.getColumnIndexOrThrow(_cursor, "dataHoraPrevista");
          final int _cursorIndexOfDataHoraTomada = CursorUtil.getColumnIndexOrThrow(_cursor, "dataHoraTomada");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfQtdAdiamentos = CursorUtil.getColumnIndexOrThrow(_cursor, "qtdAdiamentos");
          final List<Dose> _result = new ArrayList<Dose>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Dose _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final Integer _tmpRemedioId;
            if (_cursor.isNull(_cursorIndexOfRemedioId)) {
              _tmpRemedioId = null;
            } else {
              _tmpRemedioId = _cursor.getInt(_cursorIndexOfRemedioId);
            }
            final String _tmpRemedioNomeSnapshot;
            _tmpRemedioNomeSnapshot = _cursor.getString(_cursorIndexOfRemedioNomeSnapshot);
            final String _tmpDescricaoDoseSnapshot;
            _tmpDescricaoDoseSnapshot = _cursor.getString(_cursorIndexOfDescricaoDoseSnapshot);
            final String _tmpDataHoraPrevista;
            _tmpDataHoraPrevista = _cursor.getString(_cursorIndexOfDataHoraPrevista);
            final String _tmpDataHoraTomada;
            if (_cursor.isNull(_cursorIndexOfDataHoraTomada)) {
              _tmpDataHoraTomada = null;
            } else {
              _tmpDataHoraTomada = _cursor.getString(_cursorIndexOfDataHoraTomada);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpQtdAdiamentos;
            _tmpQtdAdiamentos = _cursor.getInt(_cursorIndexOfQtdAdiamentos);
            _item = new Dose(_tmpId,_tmpRemedioId,_tmpRemedioNomeSnapshot,_tmpDescricaoDoseSnapshot,_tmpDataHoraPrevista,_tmpDataHoraTomada,_tmpStatus,_tmpQtdAdiamentos);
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

  @Override
  public Object buscarPorId(final int id, final Continuation<? super Dose> $completion) {
    final String _sql = "SELECT * FROM doses WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Dose>() {
      @Override
      @Nullable
      public Dose call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemedioId = CursorUtil.getColumnIndexOrThrow(_cursor, "remedioId");
          final int _cursorIndexOfRemedioNomeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "remedioNomeSnapshot");
          final int _cursorIndexOfDescricaoDoseSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "descricaoDoseSnapshot");
          final int _cursorIndexOfDataHoraPrevista = CursorUtil.getColumnIndexOrThrow(_cursor, "dataHoraPrevista");
          final int _cursorIndexOfDataHoraTomada = CursorUtil.getColumnIndexOrThrow(_cursor, "dataHoraTomada");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfQtdAdiamentos = CursorUtil.getColumnIndexOrThrow(_cursor, "qtdAdiamentos");
          final Dose _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final Integer _tmpRemedioId;
            if (_cursor.isNull(_cursorIndexOfRemedioId)) {
              _tmpRemedioId = null;
            } else {
              _tmpRemedioId = _cursor.getInt(_cursorIndexOfRemedioId);
            }
            final String _tmpRemedioNomeSnapshot;
            _tmpRemedioNomeSnapshot = _cursor.getString(_cursorIndexOfRemedioNomeSnapshot);
            final String _tmpDescricaoDoseSnapshot;
            _tmpDescricaoDoseSnapshot = _cursor.getString(_cursorIndexOfDescricaoDoseSnapshot);
            final String _tmpDataHoraPrevista;
            _tmpDataHoraPrevista = _cursor.getString(_cursorIndexOfDataHoraPrevista);
            final String _tmpDataHoraTomada;
            if (_cursor.isNull(_cursorIndexOfDataHoraTomada)) {
              _tmpDataHoraTomada = null;
            } else {
              _tmpDataHoraTomada = _cursor.getString(_cursorIndexOfDataHoraTomada);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpQtdAdiamentos;
            _tmpQtdAdiamentos = _cursor.getInt(_cursorIndexOfQtdAdiamentos);
            _result = new Dose(_tmpId,_tmpRemedioId,_tmpRemedioNomeSnapshot,_tmpDescricaoDoseSnapshot,_tmpDataHoraPrevista,_tmpDataHoraTomada,_tmpStatus,_tmpQtdAdiamentos);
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
  public Object contarPendentesPorRemedio(final int remedioId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM doses WHERE remedioId = ? AND (status = 'PENDENTE' OR status = 'ADIADA')";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remedioId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object listarPendentesPorRemedio(final int remedioId,
      final Continuation<? super List<Dose>> $completion) {
    final String _sql = "SELECT * FROM doses WHERE remedioId = ? AND (status = 'PENDENTE' OR status = 'ADIADA') ORDER BY dataHoraPrevista ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remedioId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Dose>>() {
      @Override
      @NonNull
      public List<Dose> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemedioId = CursorUtil.getColumnIndexOrThrow(_cursor, "remedioId");
          final int _cursorIndexOfRemedioNomeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "remedioNomeSnapshot");
          final int _cursorIndexOfDescricaoDoseSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "descricaoDoseSnapshot");
          final int _cursorIndexOfDataHoraPrevista = CursorUtil.getColumnIndexOrThrow(_cursor, "dataHoraPrevista");
          final int _cursorIndexOfDataHoraTomada = CursorUtil.getColumnIndexOrThrow(_cursor, "dataHoraTomada");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfQtdAdiamentos = CursorUtil.getColumnIndexOrThrow(_cursor, "qtdAdiamentos");
          final List<Dose> _result = new ArrayList<Dose>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Dose _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final Integer _tmpRemedioId;
            if (_cursor.isNull(_cursorIndexOfRemedioId)) {
              _tmpRemedioId = null;
            } else {
              _tmpRemedioId = _cursor.getInt(_cursorIndexOfRemedioId);
            }
            final String _tmpRemedioNomeSnapshot;
            _tmpRemedioNomeSnapshot = _cursor.getString(_cursorIndexOfRemedioNomeSnapshot);
            final String _tmpDescricaoDoseSnapshot;
            _tmpDescricaoDoseSnapshot = _cursor.getString(_cursorIndexOfDescricaoDoseSnapshot);
            final String _tmpDataHoraPrevista;
            _tmpDataHoraPrevista = _cursor.getString(_cursorIndexOfDataHoraPrevista);
            final String _tmpDataHoraTomada;
            if (_cursor.isNull(_cursorIndexOfDataHoraTomada)) {
              _tmpDataHoraTomada = null;
            } else {
              _tmpDataHoraTomada = _cursor.getString(_cursorIndexOfDataHoraTomada);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpQtdAdiamentos;
            _tmpQtdAdiamentos = _cursor.getInt(_cursorIndexOfQtdAdiamentos);
            _item = new Dose(_tmpId,_tmpRemedioId,_tmpRemedioNomeSnapshot,_tmpDescricaoDoseSnapshot,_tmpDataHoraPrevista,_tmpDataHoraTomada,_tmpStatus,_tmpQtdAdiamentos);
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
}
