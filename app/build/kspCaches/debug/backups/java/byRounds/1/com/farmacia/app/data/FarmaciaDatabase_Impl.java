package com.farmacia.app.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class FarmaciaDatabase_Impl extends FarmaciaDatabase {
  private volatile RemedioDao _remedioDao;

  private volatile DoseDao _doseDao;

  private volatile LembreteDao _lembreteDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(4) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `remedios` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nome` TEXT NOT NULL, `lote` TEXT NOT NULL, `dosagem` REAL NOT NULL, `frequenciaHoras` INTEGER NOT NULL, `qtdEstoque` REAL NOT NULL, `estoqueMin` REAL NOT NULL, `validade` INTEGER NOT NULL, `diasAlertaValidade` INTEGER NOT NULL, `usoContinuo` INTEGER NOT NULL, `ehLiquido` INTEGER NOT NULL, `concentracaoMgMl` REAL NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `doses` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `remedioId` INTEGER, `remedioNomeSnapshot` TEXT NOT NULL, `descricaoDoseSnapshot` TEXT NOT NULL, `dataHoraPrevista` TEXT NOT NULL, `dataHoraTomada` TEXT, `status` TEXT NOT NULL, `qtdAdiamentos` INTEGER NOT NULL, FOREIGN KEY(`remedioId`) REFERENCES `remedios`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_doses_remedioId` ON `doses` (`remedioId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `lembretes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `remedioId` INTEGER NOT NULL, `horario` TEXT NOT NULL, `mensagem` TEXT NOT NULL, `status` INTEGER NOT NULL, `dataInicio` TEXT NOT NULL, `dataFim` TEXT NOT NULL, `qtdDias` INTEGER NOT NULL, `tipo` TEXT NOT NULL, FOREIGN KEY(`remedioId`) REFERENCES `remedios`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_lembretes_remedioId` ON `lembretes` (`remedioId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '4c359f4f8146f80a03292df06e91c42c')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `remedios`");
        db.execSQL("DROP TABLE IF EXISTS `doses`");
        db.execSQL("DROP TABLE IF EXISTS `lembretes`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsRemedios = new HashMap<String, TableInfo.Column>(12);
        _columnsRemedios.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("nome", new TableInfo.Column("nome", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("lote", new TableInfo.Column("lote", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("dosagem", new TableInfo.Column("dosagem", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("frequenciaHoras", new TableInfo.Column("frequenciaHoras", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("qtdEstoque", new TableInfo.Column("qtdEstoque", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("estoqueMin", new TableInfo.Column("estoqueMin", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("validade", new TableInfo.Column("validade", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("diasAlertaValidade", new TableInfo.Column("diasAlertaValidade", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("usoContinuo", new TableInfo.Column("usoContinuo", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("ehLiquido", new TableInfo.Column("ehLiquido", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRemedios.put("concentracaoMgMl", new TableInfo.Column("concentracaoMgMl", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRemedios = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRemedios = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoRemedios = new TableInfo("remedios", _columnsRemedios, _foreignKeysRemedios, _indicesRemedios);
        final TableInfo _existingRemedios = TableInfo.read(db, "remedios");
        if (!_infoRemedios.equals(_existingRemedios)) {
          return new RoomOpenHelper.ValidationResult(false, "remedios(com.farmacia.app.model.Remedio).\n"
                  + " Expected:\n" + _infoRemedios + "\n"
                  + " Found:\n" + _existingRemedios);
        }
        final HashMap<String, TableInfo.Column> _columnsDoses = new HashMap<String, TableInfo.Column>(8);
        _columnsDoses.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDoses.put("remedioId", new TableInfo.Column("remedioId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDoses.put("remedioNomeSnapshot", new TableInfo.Column("remedioNomeSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDoses.put("descricaoDoseSnapshot", new TableInfo.Column("descricaoDoseSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDoses.put("dataHoraPrevista", new TableInfo.Column("dataHoraPrevista", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDoses.put("dataHoraTomada", new TableInfo.Column("dataHoraTomada", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDoses.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDoses.put("qtdAdiamentos", new TableInfo.Column("qtdAdiamentos", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDoses = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysDoses.add(new TableInfo.ForeignKey("remedios", "SET NULL", "NO ACTION", Arrays.asList("remedioId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesDoses = new HashSet<TableInfo.Index>(1);
        _indicesDoses.add(new TableInfo.Index("index_doses_remedioId", false, Arrays.asList("remedioId"), Arrays.asList("ASC")));
        final TableInfo _infoDoses = new TableInfo("doses", _columnsDoses, _foreignKeysDoses, _indicesDoses);
        final TableInfo _existingDoses = TableInfo.read(db, "doses");
        if (!_infoDoses.equals(_existingDoses)) {
          return new RoomOpenHelper.ValidationResult(false, "doses(com.farmacia.app.model.Dose).\n"
                  + " Expected:\n" + _infoDoses + "\n"
                  + " Found:\n" + _existingDoses);
        }
        final HashMap<String, TableInfo.Column> _columnsLembretes = new HashMap<String, TableInfo.Column>(9);
        _columnsLembretes.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLembretes.put("remedioId", new TableInfo.Column("remedioId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLembretes.put("horario", new TableInfo.Column("horario", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLembretes.put("mensagem", new TableInfo.Column("mensagem", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLembretes.put("status", new TableInfo.Column("status", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLembretes.put("dataInicio", new TableInfo.Column("dataInicio", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLembretes.put("dataFim", new TableInfo.Column("dataFim", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLembretes.put("qtdDias", new TableInfo.Column("qtdDias", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLembretes.put("tipo", new TableInfo.Column("tipo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLembretes = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysLembretes.add(new TableInfo.ForeignKey("remedios", "CASCADE", "NO ACTION", Arrays.asList("remedioId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesLembretes = new HashSet<TableInfo.Index>(1);
        _indicesLembretes.add(new TableInfo.Index("index_lembretes_remedioId", false, Arrays.asList("remedioId"), Arrays.asList("ASC")));
        final TableInfo _infoLembretes = new TableInfo("lembretes", _columnsLembretes, _foreignKeysLembretes, _indicesLembretes);
        final TableInfo _existingLembretes = TableInfo.read(db, "lembretes");
        if (!_infoLembretes.equals(_existingLembretes)) {
          return new RoomOpenHelper.ValidationResult(false, "lembretes(com.farmacia.app.model.Lembrete).\n"
                  + " Expected:\n" + _infoLembretes + "\n"
                  + " Found:\n" + _existingLembretes);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "4c359f4f8146f80a03292df06e91c42c", "7aa30b27f1af41782aff4dc25d47451b");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "remedios","doses","lembretes");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `remedios`");
      _db.execSQL("DELETE FROM `doses`");
      _db.execSQL("DELETE FROM `lembretes`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(RemedioDao.class, RemedioDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DoseDao.class, DoseDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(LembreteDao.class, LembreteDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public RemedioDao remedioDao() {
    if (_remedioDao != null) {
      return _remedioDao;
    } else {
      synchronized(this) {
        if(_remedioDao == null) {
          _remedioDao = new RemedioDao_Impl(this);
        }
        return _remedioDao;
      }
    }
  }

  @Override
  public DoseDao doseDao() {
    if (_doseDao != null) {
      return _doseDao;
    } else {
      synchronized(this) {
        if(_doseDao == null) {
          _doseDao = new DoseDao_Impl(this);
        }
        return _doseDao;
      }
    }
  }

  @Override
  public LembreteDao lembreteDao() {
    if (_lembreteDao != null) {
      return _lembreteDao;
    } else {
      synchronized(this) {
        if(_lembreteDao == null) {
          _lembreteDao = new LembreteDao_Impl(this);
        }
        return _lembreteDao;
      }
    }
  }
}
