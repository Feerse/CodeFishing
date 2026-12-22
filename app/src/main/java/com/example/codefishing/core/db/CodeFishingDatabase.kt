package com.example.codefishing.core.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PemainEntity::class,
        StageEntity::class,
        IkanEntity::class,
        MateriEntity::class,
        SoalEntity::class,
        PilihanEntity::class,
        KomposisiKuisEntity::class,
        ProgresStageEntity::class,
        UmpanEntity::class,
        KoleksiIkanEntity::class,
        IkanAkuariumEntity::class,
        MisiEntity::class,
        HasilProgramEntity::class,
        HasilTangkapanEntity::class,
        PengaturanEntity::class,
        RiwayatJawabanEntity::class,
        TantanganHarianEntity::class,
        InventarisEntity::class,
        IkanMatiEntity::class,
    ],
    views = [KoleksiLengkapView::class, StatistikPemainView::class],
    version = 6,
    exportSchema = true,
)
abstract class CodeFishingDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun stageDao(): StageDao
    abstract fun contentDao(): ContentDao
    abstract fun baitDao(): BaitDao
    abstract fun collectionDao(): CollectionDao
    abstract fun akuariumDao(): AkuariumDao
    abstract fun resultDao(): ResultDao
    abstract fun settingsDao(): SettingsDao
    abstract fun historyDao(): HistoryDao
    abstract fun dailyDao(): DailyDao
    abstract fun inventarisDao(): InventarisDao
    abstract fun ikanMatiDao(): IkanMatiDao

    companion object {
        @Volatile
        private var INSTANCE: CodeFishingDatabase? = null

        /** Versi 2: tabel akuarium per ekor, terpisah dari koleksi per spesies. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ikan_akuarium` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `pemain_id` INTEGER NOT NULL,
                        `ikan_id` INTEGER NOT NULL,
                        `nama` TEXT,
                        `ditambahkan_pada` INTEGER NOT NULL,
                        FOREIGN KEY(`pemain_id`) REFERENCES `pemain`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`ikan_id`) REFERENCES `ikan`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ikan_akuarium_pemain_id` ON `ikan_akuarium` (`pemain_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ikan_akuarium_ikan_id` ON `ikan_akuarium` (`ikan_id`)")
            }
        }

        /**
         * Versi 3: alasan singkat per pilihan jawaban. Kolom diberi nilai kosong agar baris
         * lama tetap valid; SeedLoader mengisinya saat konten kuis dimuat ulang.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `pilihan` ADD COLUMN `penjelasan` TEXT NOT NULL DEFAULT ''",
                )
            }
        }

        /**
         * Versi 4: sisa umpan disimpan dalam satuan setengah kail. Nilai lama (kail penuh)
         * dikali dua agar pemain tidak kehilangan umpan saat memperbarui aplikasi.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE `umpan` SET `sisa` = MIN(`maks` * 2, `sisa` * 2)")
            }
        }

        /**
         * Versi 5: koin, kenyang per ekor ikan akuarium, hadiah pakan harian, dan tabel inventaris.
         * Pemain lama mendapat 5 pakan standar; ikan yang sudah dipajang mulai kenyang penuh
         * dihitung sejak migrasi agar tidak langsung mati kelaparan.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `pemain` ADD COLUMN `koin` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `ikan_akuarium` ADD COLUMN `kenyang` INTEGER NOT NULL DEFAULT 100")
                db.execSQL("ALTER TABLE `ikan_akuarium` ADD COLUMN `kenyang_waktu` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `ikan_akuarium` SET `kenyang_waktu` = CAST(strftime('%s','now') AS INTEGER) * 1000")
                db.execSQL("ALTER TABLE `tantangan_harian` ADD COLUMN `reward_pakan` INTEGER NOT NULL DEFAULT 2")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `inventaris` (`item` TEXT NOT NULL, `jumlah` INTEGER NOT NULL, PRIMARY KEY(`item`))",
                )
                db.execSQL("INSERT OR IGNORE INTO `inventaris` (`item`, `jumlah`) VALUES ('pakan_standar', 5)")
            }
        }

        /**
         * Versi 6: catatan ikan mati untuk laporan masuk Akuarium dan karantina per spesies.
         * Data lama tidak disentuh; stok koleksi tidak lagi dikurangi saat ikan mati.
         */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ikan_mati` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `pemain_id` INTEGER NOT NULL,
                        `ikan_id` INTEGER NOT NULL,
                        `nama` TEXT NOT NULL,
                        `spesies` TEXT NOT NULL,
                        `gambar` TEXT,
                        `mati_pada` INTEGER NOT NULL,
                        `karantina_sampai` INTEGER NOT NULL,
                        `dilaporkan_pada` INTEGER,
                        FOREIGN KEY(`pemain_id`) REFERENCES `pemain`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`ikan_id`) REFERENCES `ikan`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ikan_mati_pemain_id` ON `ikan_mati` (`pemain_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ikan_mati_ikan_id` ON `ikan_mati` (`ikan_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ikan_mati_dilaporkan_pada` ON `ikan_mati` (`dilaporkan_pada`)")
            }
        }

        fun get(context: Context): CodeFishingDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CodeFishingDatabase::class.java,
                    "codefishing.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}