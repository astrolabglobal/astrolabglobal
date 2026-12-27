package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    BirthChartEntity::class,
    WaitingListEntity::class,
    ManualUpiRecordEntity::class,
    UploadedPdfEntity::class,
    VastuRecordEntity::class,
  ],
  version = 10,
  exportSchema = false,
)
abstract class AstroDatabase : RoomDatabase() {
  abstract fun birthChartDao(): BirthChartDao
  abstract fun waitingListDao(): WaitingListDao
  abstract fun manualUpiRecordDao(): ManualUpiRecordDao
  abstract fun uploadedPdfDao(): UploadedPdfDao
  abstract fun vastuRecordDao(): VastuRecordDao

  companion object {
    val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `waiting_list` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `chartId` INTEGER NOT NULL,
            `personName` TEXT NOT NULL,
            `birthDetails` TEXT NOT NULL,
            `packageId` TEXT NOT NULL,
            `packageTitle` TEXT NOT NULL,
            `priceLabel` TEXT NOT NULL,
            `durationDays` INTEGER NOT NULL,
            `phoneNumber` TEXT NOT NULL,
            `whatsappNumber` TEXT NOT NULL,
            `emailAddress` TEXT NOT NULL,
            `registeredAtMillis` INTEGER NOT NULL,
            `isConfirmed` INTEGER NOT NULL,
            `confirmedAtMillis` INTEGER,
            `concernsSummary` TEXT NOT NULL,
            `notes` TEXT NOT NULL
          )
          """.trimIndent()
        )
      }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `waiting_list` ADD COLUMN `paymentConfirmed` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `waiting_list` ADD COLUMN `paymentConfirmedAtMillis` INTEGER")
        db.execSQL("ALTER TABLE `waiting_list` ADD COLUMN `paymentReference` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `waiting_list` ADD COLUMN `gpayNumber` TEXT NOT NULL DEFAULT '9855892912'")
      }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `manual_upi_records` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `upiReference` TEXT NOT NULL,
            `normalizedRef` TEXT NOT NULL,
            `payerName` TEXT NOT NULL,
            `amountLabel` TEXT NOT NULL,
            `paymentDate` TEXT NOT NULL,
            `notes` TEXT NOT NULL,
            `sourcePdfName` TEXT NOT NULL,
            `createdAtMillis` INTEGER NOT NULL
          )
          """.trimIndent()
        )
      }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `uploaded_payment_pdfs` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `serialNumber` INTEGER NOT NULL,
            `uriString` TEXT NOT NULL,
            `displayName` TEXT NOT NULL,
            `uploadedAtMillis` INTEGER NOT NULL
          )
          """.trimIndent()
        )
      }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `waiting_list` ADD COLUMN `isDuplicateRef` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `waiting_list` ADD COLUMN `serialNumber` INTEGER")
      }
    }

    val MIGRATION_6_7 = object : Migration(6, 7) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `birth_charts` ADD COLUMN `ownerUserId` TEXT NOT NULL DEFAULT ''")
      }
    }

    val MIGRATION_7_8 = object : Migration(7, 8) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `vastu_records` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `ownerUserId` TEXT NOT NULL DEFAULT '',
            `name` TEXT NOT NULL,
            `address` TEXT NOT NULL,
            `contactNumber` TEXT NOT NULL,
            `facingCode` TEXT NOT NULL DEFAULT '',
            `facingNameEn` TEXT NOT NULL DEFAULT '',
            `facingNameHi` TEXT NOT NULL DEFAULT '',
            `azimuthDegrees` REAL NOT NULL DEFAULT 0.0,
            `accuracyLabelEn` TEXT NOT NULL DEFAULT '',
            `latitude` REAL,
            `longitude` REAL,
            `screenshotFilePath` TEXT NOT NULL DEFAULT '',
            `screenshotFileName` TEXT NOT NULL DEFAULT '',
            `savedToGallery` INTEGER NOT NULL DEFAULT 0,
            `createdAtMillis` INTEGER NOT NULL
          )
          """.trimIndent(),
        )
      }
    }

    val MIGRATION_8_9 = object : Migration(8, 9) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `waiting_list` ADD COLUMN `vastuRecordId` INTEGER NOT NULL DEFAULT -1")
      }
    }

    val MIGRATION_9_10 = object : Migration(9, 10) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `birth_charts` ADD COLUMN `phoneNumber` TEXT NOT NULL DEFAULT ''")
      }
    }

    @Volatile
    private var INSTANCE: AstroDatabase? = null

    fun getInstance(context: Context): AstroDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AstroDatabase::class.java,
          "astrolabe_charts.db"
        )
          .addMigrations(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
          )
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
