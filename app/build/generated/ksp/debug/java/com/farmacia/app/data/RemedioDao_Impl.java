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
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.farmacia.app.model.Remedio;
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
public final class RemedioDao_Impl implements RemedioDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Remedio> __insertionAdapterOfRemedio;

  private final EntityDeletionOrUpdateAdapter<Remedio> __deletionAdapterOfRemedio;

  private final EntityDeletionOrUpdateAdapter<Remedio> __updateAdapterOfRemedio;

  public RemedioDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfRemedio = new EntityInsertionAdapter<Remedio>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `remedios` (`id`,`nome`,`dosagem`,`frequenciaHoras`,`qtdEstoque`,`estoqueMin`,`validade`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Remedio entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getNome());
        statement.bindLong(3, entity.getDosagem());
        statement.bindLong(4, entity.getFrequenciaHoras());
        statement.bindLong(5, entity.getQtdEstoque());
        statement.bindLong(6, entity.getEstoqueMin());
        statement.bindLong(7, entity.getValidade());
      }
    };
    this.__deletionAdapterOfRemedio = new EntityDeletionOrUpdateAdapter<Remedio>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `remedios` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Remedio entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfRemedio = new EntityDeletionOrUpdateAdapter<Remedio>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `remedios` SET `id` = ?,`nome` = ?,`dosagem` = ?,`frequenciaHoras` = ?,`qtdEstoque` = ?,`estoqueMin` = ?,`validade` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Remedio entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getNome());
        statement.bindLong(3, entity.getDosagem());
        statement.bindLong(4, entity.getFrequenciaHoras());
        statement.bindLong(5, entity.getQtdEstoque());
        statement.bindLong(6, entity.getEstoqueMin());
        statement.bindLong(7, entity.getValidade());
        statement.bindLong(8, entity.getId());
      }
    };
  }

  @Override
  public Object inserir(final Remedio remedio, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfRemedio.insertAndReturnId(remedio);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deletar(final Remedio remedio, final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        int _total = 0;
        __db.beginTransaction();
        try {
          _total += __deletionAdapterOfRemedio.handle(remedio);
          __db.setTransactionSuccessful();
          return _total;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object atualizar(final Remedio remedio, final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        int _total = 0;
        __db.beginTransaction();
        try {
          _total += __updateAdapterOfRemedio.handle(remedio);
          __db.setTransactionSuccessful();
          return _total;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object listarTodos(final Continuation<? super List<Remedio>> $completion) {
    final String _sql = "SELECT * FROM remedios ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Remedio>>() {
      @Override
      @NonNull
      public List<Remedio> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNome = CursorUtil.getColumnIndexOrThrow(_cursor, "nome");
          final int _cursorIndexOfDosagem = CursorUtil.getColumnIndexOrThrow(_cursor, "dosagem");
          final int _cursorIndexOfFrequenciaHoras = CursorUtil.getColumnIndexOrThrow(_cursor, "frequenciaHoras");
          final int _cursorIndexOfQtdEstoque = CursorUtil.getColumnIndexOrThrow(_cursor, "qtdEstoque");
          final int _cursorIndexOfEstoqueMin = CursorUtil.getColumnIndexOrThrow(_cursor, "estoqueMin");
          final int _cursorIndexOfValidade = CursorUtil.getColumnIndexOrThrow(_cursor, "validade");
          final List<Remedio> _result = new ArrayList<Remedio>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Remedio _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpNome;
            _tmpNome = _cursor.getString(_cursorIndexOfNome);
            final int _tmpDosagem;
            _tmpDosagem = _cursor.getInt(_cursorIndexOfDosagem);
            final int _tmpFrequenciaHoras;
            _tmpFrequenciaHoras = _cursor.getInt(_cursorIndexOfFrequenciaHoras);
            final int _tmpQtdEstoque;
            _tmpQtdEstoque = _cursor.getInt(_cursorIndexOfQtdEstoque);
            final int _tmpEstoqueMin;
            _tmpEstoqueMin = _cursor.getInt(_cursorIndexOfEstoqueMin);
            final int _tmpValidade;
            _tmpValidade = _cursor.getInt(_cursorIndexOfValidade);
            _item = new Remedio(_tmpId,_tmpNome,_tmpDosagem,_tmpFrequenciaHoras,_tmpQtdEstoque,_tmpEstoqueMin,_tmpValidade);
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
  public Object buscarPorId(final int id, final Continuation<? super Remedio> $completion) {
    final String _sql = "SELECT * FROM remedios WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Remedio>() {
      @Override
      @Nullable
      public Remedio call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNome = CursorUtil.getColumnIndexOrThrow(_cursor, "nome");
          final int _cursorIndexOfDosagem = CursorUtil.getColumnIndexOrThrow(_cursor, "dosagem");
          final int _cursorIndexOfFrequenciaHoras = CursorUtil.getColumnIndexOrThrow(_cursor, "frequenciaHoras");
          final int _cursorIndexOfQtdEstoque = CursorUtil.getColumnIndexOrThrow(_cursor, "qtdEstoque");
          final int _cursorIndexOfEstoqueMin = CursorUtil.getColumnIndexOrThrow(_cursor, "estoqueMin");
          final int _cursorIndexOfValidade = CursorUtil.getColumnIndexOrThrow(_cursor, "validade");
          final Remedio _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpNome;
            _tmpNome = _cursor.getString(_cursorIndexOfNome);
            final int _tmpDosagem;
            _tmpDosagem = _cursor.getInt(_cursorIndexOfDosagem);
            final int _tmpFrequenciaHoras;
            _tmpFrequenciaHoras = _cursor.getInt(_cursorIndexOfFrequenciaHoras);
            final int _tmpQtdEstoque;
            _tmpQtdEstoque = _cursor.getInt(_cursorIndexOfQtdEstoque);
            final int _tmpEstoqueMin;
            _tmpEstoqueMin = _cursor.getInt(_cursorIndexOfEstoqueMin);
            final int _tmpValidade;
            _tmpValidade = _cursor.getInt(_cursorIndexOfValidade);
            _result = new Remedio(_tmpId,_tmpNome,_tmpDosagem,_tmpFrequenciaHoras,_tmpQtdEstoque,_tmpEstoqueMin,_tmpValidade);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
