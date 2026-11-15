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
import com.farmacia.app.model.Lembrete;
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
public final class LembreteDao_Impl implements LembreteDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Lembrete> __insertionAdapterOfLembrete;

  private final EntityDeletionOrUpdateAdapter<Lembrete> __updateAdapterOfLembrete;

  private final SharedSQLiteStatement __preparedStmtOfDeletarPorId;

  private final SharedSQLiteStatement __preparedStmtOfAtualizarStatus;

  public LembreteDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfLembrete = new EntityInsertionAdapter<Lembrete>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `lembretes` (`id`,`remedioId`,`horario`,`mensagem`,`status`,`dataInicio`,`dataFim`,`qtdDias`,`tipo`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Lembrete entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getRemedioId());
        statement.bindString(3, entity.getHorario());
        statement.bindString(4, entity.getMensagem());
        final int _tmp = entity.getStatus() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindString(6, entity.getDataInicio());
        statement.bindString(7, entity.getDataFim());
        statement.bindLong(8, entity.getQtdDias());
        statement.bindString(9, entity.getTipo());
      }
    };
    this.__updateAdapterOfLembrete = new EntityDeletionOrUpdateAdapter<Lembrete>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `lembretes` SET `id` = ?,`remedioId` = ?,`horario` = ?,`mensagem` = ?,`status` = ?,`dataInicio` = ?,`dataFim` = ?,`qtdDias` = ?,`tipo` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Lembrete entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getRemedioId());
        statement.bindString(3, entity.getHorario());
        statement.bindString(4, entity.getMensagem());
        final int _tmp = entity.getStatus() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindString(6, entity.getDataInicio());
        statement.bindString(7, entity.getDataFim());
        statement.bindLong(8, entity.getQtdDias());
        statement.bindString(9, entity.getTipo());
        statement.bindLong(10, entity.getId());
      }
    };
    this.__preparedStmtOfDeletarPorId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM lembretes WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfAtualizarStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE lembretes SET status = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object inserir(final Lembrete lembrete, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfLembrete.insertAndReturnId(lembrete);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object atualizar(final Lembrete lembrete,
      final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        int _total = 0;
        __db.beginTransaction();
        try {
          _total += __updateAdapterOfLembrete.handle(lembrete);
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
  public Object atualizarStatus(final int id, final boolean status,
      final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfAtualizarStatus.acquire();
        int _argIndex = 1;
        final int _tmp = status ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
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
          __preparedStmtOfAtualizarStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object listarTodos(final Continuation<? super List<Lembrete>> $completion) {
    final String _sql = "SELECT * FROM lembretes ORDER BY horario ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Lembrete>>() {
      @Override
      @NonNull
      public List<Lembrete> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemedioId = CursorUtil.getColumnIndexOrThrow(_cursor, "remedioId");
          final int _cursorIndexOfHorario = CursorUtil.getColumnIndexOrThrow(_cursor, "horario");
          final int _cursorIndexOfMensagem = CursorUtil.getColumnIndexOrThrow(_cursor, "mensagem");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfDataInicio = CursorUtil.getColumnIndexOrThrow(_cursor, "dataInicio");
          final int _cursorIndexOfDataFim = CursorUtil.getColumnIndexOrThrow(_cursor, "dataFim");
          final int _cursorIndexOfQtdDias = CursorUtil.getColumnIndexOrThrow(_cursor, "qtdDias");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final List<Lembrete> _result = new ArrayList<Lembrete>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Lembrete _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpRemedioId;
            _tmpRemedioId = _cursor.getInt(_cursorIndexOfRemedioId);
            final String _tmpHorario;
            _tmpHorario = _cursor.getString(_cursorIndexOfHorario);
            final String _tmpMensagem;
            _tmpMensagem = _cursor.getString(_cursorIndexOfMensagem);
            final boolean _tmpStatus;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfStatus);
            _tmpStatus = _tmp != 0;
            final String _tmpDataInicio;
            _tmpDataInicio = _cursor.getString(_cursorIndexOfDataInicio);
            final String _tmpDataFim;
            _tmpDataFim = _cursor.getString(_cursorIndexOfDataFim);
            final int _tmpQtdDias;
            _tmpQtdDias = _cursor.getInt(_cursorIndexOfQtdDias);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            _item = new Lembrete(_tmpId,_tmpRemedioId,_tmpHorario,_tmpMensagem,_tmpStatus,_tmpDataInicio,_tmpDataFim,_tmpQtdDias,_tmpTipo);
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
  public Object buscarPorId(final int id, final Continuation<? super Lembrete> $completion) {
    final String _sql = "SELECT * FROM lembretes WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Lembrete>() {
      @Override
      @Nullable
      public Lembrete call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemedioId = CursorUtil.getColumnIndexOrThrow(_cursor, "remedioId");
          final int _cursorIndexOfHorario = CursorUtil.getColumnIndexOrThrow(_cursor, "horario");
          final int _cursorIndexOfMensagem = CursorUtil.getColumnIndexOrThrow(_cursor, "mensagem");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfDataInicio = CursorUtil.getColumnIndexOrThrow(_cursor, "dataInicio");
          final int _cursorIndexOfDataFim = CursorUtil.getColumnIndexOrThrow(_cursor, "dataFim");
          final int _cursorIndexOfQtdDias = CursorUtil.getColumnIndexOrThrow(_cursor, "qtdDias");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final Lembrete _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpRemedioId;
            _tmpRemedioId = _cursor.getInt(_cursorIndexOfRemedioId);
            final String _tmpHorario;
            _tmpHorario = _cursor.getString(_cursorIndexOfHorario);
            final String _tmpMensagem;
            _tmpMensagem = _cursor.getString(_cursorIndexOfMensagem);
            final boolean _tmpStatus;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfStatus);
            _tmpStatus = _tmp != 0;
            final String _tmpDataInicio;
            _tmpDataInicio = _cursor.getString(_cursorIndexOfDataInicio);
            final String _tmpDataFim;
            _tmpDataFim = _cursor.getString(_cursorIndexOfDataFim);
            final int _tmpQtdDias;
            _tmpQtdDias = _cursor.getInt(_cursorIndexOfQtdDias);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            _result = new Lembrete(_tmpId,_tmpRemedioId,_tmpHorario,_tmpMensagem,_tmpStatus,_tmpDataInicio,_tmpDataFim,_tmpQtdDias,_tmpTipo);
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
  public Object listarPorRemedio(final int idRemedio,
      final Continuation<? super List<Lembrete>> $completion) {
    final String _sql = "SELECT * FROM lembretes WHERE remedioId = ? ORDER BY horario ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, idRemedio);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Lembrete>>() {
      @Override
      @NonNull
      public List<Lembrete> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemedioId = CursorUtil.getColumnIndexOrThrow(_cursor, "remedioId");
          final int _cursorIndexOfHorario = CursorUtil.getColumnIndexOrThrow(_cursor, "horario");
          final int _cursorIndexOfMensagem = CursorUtil.getColumnIndexOrThrow(_cursor, "mensagem");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfDataInicio = CursorUtil.getColumnIndexOrThrow(_cursor, "dataInicio");
          final int _cursorIndexOfDataFim = CursorUtil.getColumnIndexOrThrow(_cursor, "dataFim");
          final int _cursorIndexOfQtdDias = CursorUtil.getColumnIndexOrThrow(_cursor, "qtdDias");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final List<Lembrete> _result = new ArrayList<Lembrete>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Lembrete _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpRemedioId;
            _tmpRemedioId = _cursor.getInt(_cursorIndexOfRemedioId);
            final String _tmpHorario;
            _tmpHorario = _cursor.getString(_cursorIndexOfHorario);
            final String _tmpMensagem;
            _tmpMensagem = _cursor.getString(_cursorIndexOfMensagem);
            final boolean _tmpStatus;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfStatus);
            _tmpStatus = _tmp != 0;
            final String _tmpDataInicio;
            _tmpDataInicio = _cursor.getString(_cursorIndexOfDataInicio);
            final String _tmpDataFim;
            _tmpDataFim = _cursor.getString(_cursorIndexOfDataFim);
            final int _tmpQtdDias;
            _tmpQtdDias = _cursor.getInt(_cursorIndexOfQtdDias);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            _item = new Lembrete(_tmpId,_tmpRemedioId,_tmpHorario,_tmpMensagem,_tmpStatus,_tmpDataInicio,_tmpDataFim,_tmpQtdDias,_tmpTipo);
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
