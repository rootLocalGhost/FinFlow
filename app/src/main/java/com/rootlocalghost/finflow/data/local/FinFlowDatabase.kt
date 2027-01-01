package com.rootlocalghost.finflow.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rootlocalghost.finflow.data.local.converter.RoomConverters
import com.rootlocalghost.finflow.data.local.dao.AiHistoryDao
import com.rootlocalghost.finflow.data.local.dao.BalanceAdjustmentDao
import com.rootlocalghost.finflow.data.local.dao.BudgetAlertStateDao
import com.rootlocalghost.finflow.data.local.dao.BudgetDao
import com.rootlocalghost.finflow.data.local.dao.CategoryDao
import com.rootlocalghost.finflow.data.local.dao.DebtDao
import com.rootlocalghost.finflow.data.local.dao.DebtPaymentDao
import com.rootlocalghost.finflow.data.local.dao.ExpensePlanDao
import com.rootlocalghost.finflow.data.local.dao.IncomeSourceDao
import com.rootlocalghost.finflow.data.local.dao.RecurringBillDao
import com.rootlocalghost.finflow.data.local.dao.TransactionDao
import com.rootlocalghost.finflow.data.local.dao.WalletDao
import com.rootlocalghost.finflow.data.local.entity.AiChatMessageEntity
import com.rootlocalghost.finflow.data.local.entity.AiMemoryFactEntity
import com.rootlocalghost.finflow.data.local.entity.AiPinnedCardEntity
import com.rootlocalghost.finflow.data.local.entity.BalanceAdjustmentEntity
import com.rootlocalghost.finflow.data.local.entity.Budget
import com.rootlocalghost.finflow.data.local.entity.BudgetAlertStateEntity
import com.rootlocalghost.finflow.data.local.entity.CategoryEntity
import com.rootlocalghost.finflow.data.local.entity.Debt
import com.rootlocalghost.finflow.data.local.entity.DebtPaymentEntity
import com.rootlocalghost.finflow.data.local.entity.ExpensePlanEntity
import com.rootlocalghost.finflow.data.local.entity.ExpensePlanItemEntity
import com.rootlocalghost.finflow.data.local.entity.IncomeSourceEntity
import com.rootlocalghost.finflow.data.local.entity.IncomeSourcePaymentEntity
import com.rootlocalghost.finflow.data.local.entity.RecurringBillEntity
import com.rootlocalghost.finflow.data.local.entity.TransactionEntity
import com.rootlocalghost.finflow.data.local.entity.WalletEntity
import com.rootlocalghost.finflow.data.local.entity.WalletTransferEntity
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.SqliteBackupValidator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

@Database(
    entities = [
        CategoryEntity::class,
        TransactionEntity::class,
        Budget::class,
        Debt::class,
        BalanceAdjustmentEntity::class,
        DebtPaymentEntity::class,
        IncomeSourceEntity::class,
        IncomeSourcePaymentEntity::class,
        RecurringBillEntity::class,
        BudgetAlertStateEntity::class,
        ExpensePlanEntity::class,
        ExpensePlanItemEntity::class,
        WalletEntity::class,
        WalletTransferEntity::class,
        AiMemoryFactEntity::class,
        AiChatMessageEntity::class,
        AiPinnedCardEntity::class
    ],
    version = 8,
    exportSchema = true
)
@TypeConverters(RoomConverters::class)
abstract class FinFlowDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun debtDao(): DebtDao
    abstract fun balanceAdjustmentDao(): BalanceAdjustmentDao
    abstract fun debtPaymentDao(): DebtPaymentDao
    abstract fun incomeSourceDao(): IncomeSourceDao
    abstract fun recurringBillDao(): RecurringBillDao
    abstract fun budgetAlertStateDao(): BudgetAlertStateDao
    abstract fun expensePlanDao(): ExpensePlanDao
    abstract fun walletDao(): WalletDao
    abstract fun aiHistoryDao(): AiHistoryDao

    fun checkpointWal() {
        val db = openHelper.writableDatabase
        db.query("PRAGMA wal_checkpoint(FULL)").use { cursor ->
            if (cursor.moveToFirst()) {
                // Cursor read executes checkpoint synchronously
                cursor.getInt(0)
            }
        }
    }

    companion object {
        private const val DATABASE_NAME = "finflow_database.db"

        @Volatile
        private var INSTANCE: FinFlowDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `category_budgets` (
                        `categoryId` INTEGER NOT NULL,
                        `monthlyLimit` REAL NOT NULL,
                        `warningThresholdPercent` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`categoryId`),
                        FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_category_budgets_categoryId` ON `category_budgets` (`categoryId`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `debts_owed` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `personName` TEXT NOT NULL,
                        `totalAmount` REAL NOT NULL,
                        `paidAmount` REAL NOT NULL,
                        `note` TEXT NOT NULL,
                        `dueDate` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        `isSettled` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_debts_owed_isSettled` ON `debts_owed` (`isSettled`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_debts_owed_createdAt` ON `debts_owed` (`createdAt`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `budgets` (
                        `categoryId` INTEGER NOT NULL,
                        `monthlyLimit` REAL NOT NULL,
                        `warningThresholdPercent` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`categoryId`),
                        FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_budgets_categoryId` ON `budgets` (`categoryId`)"
                )
                db.execSQL(
                    """
                    INSERT OR REPLACE INTO `budgets` (`categoryId`, `monthlyLimit`, `warningThresholdPercent`, `updatedAt`)
                    SELECT `categoryId`, `monthlyLimit`, `warningThresholdPercent`, `updatedAt` FROM `category_budgets`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE IF EXISTS `category_budgets`")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `debts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `personName` TEXT NOT NULL,
                        `totalAmount` REAL NOT NULL,
                        `paidAmount` REAL NOT NULL,
                        `direction` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `dueDate` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        `isSettled` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_debts_direction` ON `debts` (`direction`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_debts_isSettled` ON `debts` (`isSettled`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_debts_createdAt` ON `debts` (`createdAt`)"
                )
                db.execSQL(
                    """
                    INSERT OR REPLACE INTO `debts` (`id`, `personName`, `totalAmount`, `paidAmount`, `direction`, `note`, `dueDate`, `createdAt`, `isSettled`)
                    SELECT `id`, `personName`, `totalAmount`, `paidAmount`, 'OWED_BY_OTHERS', `note`, `dueDate`, `createdAt`, `isSettled` FROM `debts_owed`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE IF EXISTS `debts_owed`")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `balance_adjustments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `deltaAmount` REAL NOT NULL,
                        `note` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_balance_adjustments_timestamp` ON `balance_adjustments` (`timestamp`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `debt_payments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `debtId` INTEGER NOT NULL,
                        `amount` REAL NOT NULL,
                        `note` TEXT NOT NULL,
                        `paidAt` INTEGER NOT NULL,
                        FOREIGN KEY(`debtId`) REFERENCES `debts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_debt_payments_debtId` ON `debt_payments` (`debtId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_debt_payments_paidAt` ON `debt_payments` (`paidAt`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `income_sources` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `expectedAmount` REAL NOT NULL,
                        `expectedStartDay` INTEGER NOT NULL,
                        `expectedEndDay` INTEGER NOT NULL,
                        `frequency` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_income_sources_isActive` ON `income_sources` (`isActive`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_income_sources_createdAt` ON `income_sources` (`createdAt`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `income_source_payments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sourceId` INTEGER NOT NULL,
                        `amount` REAL NOT NULL,
                        `receivedAt` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        FOREIGN KEY(`sourceId`) REFERENCES `income_sources`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_income_source_payments_sourceId` ON `income_source_payments` (`sourceId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_income_source_payments_receivedAt` ON `income_source_payments` (`receivedAt`)"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recurring_bills` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `categoryId` INTEGER NOT NULL,
                        `dueDayOfMonth` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `autoLogEnabled` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `lastLoggedYearMonth` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_recurring_bills_categoryId` ON `recurring_bills` (`categoryId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_recurring_bills_isActive` ON `recurring_bills` (`isActive`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `budget_alert_states` (
                        `categoryId` INTEGER NOT NULL,
                        `yearMonth` TEXT NOT NULL,
                        `lastNotifiedRank` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`categoryId`, `yearMonth`),
                        FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_budget_alert_states_categoryId` ON `budget_alert_states` (`categoryId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_budget_alert_states_yearMonth` ON `budget_alert_states` (`yearMonth`)"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `debt_payments` ADD COLUMN `linkedTransactionId` INTEGER")
                db.execSQL("ALTER TABLE `income_source_payments` ADD COLUMN `linkedTransactionId` INTEGER")
                db.execSQL("ALTER TABLE `transactions` ADD COLUMN `refundOfTransactionId` INTEGER")
                db.execSQL("ALTER TABLE `transactions` ADD COLUMN `originalCurrencyCode` TEXT")
                db.execSQL("ALTER TABLE `transactions` ADD COLUMN `originalAmount` REAL")
                db.execSQL("ALTER TABLE `transactions` ADD COLUMN `exchangeRate` REAL")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `expense_plans` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `yearMonth` TEXT NOT NULL,
                        `totalBudgetAmount` REAL NOT NULL,
                        `sourceNote` TEXT NOT NULL,
                        `aiRationale` TEXT NOT NULL,
                        `visualMode` TEXT NOT NULL,
                        `isApplied` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `refinementCount` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_expense_plans_yearMonth` ON `expense_plans` (`yearMonth`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_expense_plans_isActive` ON `expense_plans` (`isActive`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `expense_plan_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `planId` INTEGER NOT NULL,
                        `label` TEXT NOT NULL,
                        `bucket` TEXT NOT NULL,
                        `plannedAmount` REAL NOT NULL,
                        `categoryId` INTEGER,
                        `colorHex` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        FOREIGN KEY(`planId`) REFERENCES `expense_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_expense_plan_items_planId` ON `expense_plan_items` (`planId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_expense_plan_items_categoryId` ON `expense_plan_items` (`categoryId`)"
                )
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `wallets` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `initialBalance` REAL NOT NULL,
                        `colorHex` INTEGER NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `isDefault` INTEGER NOT NULL,
                        `isArchived` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wallets_isDefault` ON `wallets` (`isDefault`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wallets_isArchived` ON `wallets` (`isArchived`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `wallet_transfers` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `fromWalletId` INTEGER NOT NULL,
                        `toWalletId` INTEGER NOT NULL,
                        `amount` REAL NOT NULL,
                        `note` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        FOREIGN KEY(`fromWalletId`) REFERENCES `wallets`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`toWalletId`) REFERENCES `wallets`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wallet_transfers_fromWalletId` ON `wallet_transfers` (`fromWalletId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wallet_transfers_toWalletId` ON `wallet_transfers` (`toWalletId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wallet_transfers_timestamp` ON `wallet_transfers` (`timestamp`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_memory_facts` (
                        `id` TEXT NOT NULL,
                        `text` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `source` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_memory_facts_category` ON `ai_memory_facts` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_memory_facts_createdAt` ON `ai_memory_facts` (`createdAt`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_chat_messages` (
                        `id` TEXT NOT NULL,
                        `isUser` INTEGER NOT NULL,
                        `text` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `executedActionsJson` TEXT NOT NULL,
                        `metaBadge` TEXT,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_chat_messages_timestamp` ON `ai_chat_messages` (`timestamp`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_pinned_cards` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `markdown` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_pinned_cards_updatedAt` ON `ai_pinned_cards` (`updatedAt`)")
            }
        }

        val DefaultCategories: List<CategoryEntity> = listOf(
            // Expenses (distinct non-overlapping set)
            CategoryEntity(name = "Food & Dining", iconKey = "restaurant", colorHex = 0xFFE06D53, type = TransactionType.EXPENSE, isDefault = true),
            CategoryEntity(name = "Groceries", iconKey = "shopping_basket", colorHex = 0xFF4CAF7D, type = TransactionType.EXPENSE, isDefault = true),
            CategoryEntity(name = "Transport", iconKey = "directions_car", colorHex = 0xFF3E7CB1, type = TransactionType.EXPENSE, isDefault = true),
            CategoryEntity(name = "Housing & Rent", iconKey = "home", colorHex = 0xFF8C5E58, type = TransactionType.EXPENSE, isDefault = true),
            CategoryEntity(name = "Utilities & Bills", iconKey = "bolt", colorHex = 0xFFD99B26, type = TransactionType.EXPENSE, isDefault = true),
            CategoryEntity(name = "Shopping", iconKey = "shopping_bag", colorHex = 0xFFC75B7A, type = TransactionType.EXPENSE, isDefault = true),
            CategoryEntity(name = "Health", iconKey = "medical_services", colorHex = 0xFF2FA4A9, type = TransactionType.EXPENSE, isDefault = true),
            CategoryEntity(name = "Entertainment", iconKey = "movie", colorHex = 0xFF8E5EC7, type = TransactionType.EXPENSE, isDefault = true),
            CategoryEntity(name = "Education", iconKey = "school", colorHex = 0xFF4D6CFA, type = TransactionType.EXPENSE, isDefault = true),
            CategoryEntity(name = "Other Expense", iconKey = "category", colorHex = 0xFF6C7A89, type = TransactionType.EXPENSE, isDefault = true),

            // Income (distinct non-overlapping set)
            CategoryEntity(name = "Salary", iconKey = "work", colorHex = 0xFF0E8A5F, type = TransactionType.INCOME, isDefault = true),
            CategoryEntity(name = "Freelance", iconKey = "laptop", colorHex = 0xFF1F9D8B, type = TransactionType.INCOME, isDefault = true),
            CategoryEntity(name = "Business", iconKey = "storefront", colorHex = 0xFF2B7A78, type = TransactionType.INCOME, isDefault = true),
            CategoryEntity(name = "Investments", iconKey = "trending_up", colorHex = 0xFF3B945E, type = TransactionType.INCOME, isDefault = true),
            CategoryEntity(name = "Gift & Bonus", iconKey = "card_giftcard", colorHex = 0xFF57A773, type = TransactionType.INCOME, isDefault = true),

            // Savings (distinct non-overlapping set)
            CategoryEntity(name = "Emergency Fund", iconKey = "shield", colorHex = 0xFF0B5D8E, type = TransactionType.SAVINGS, isDefault = true),
            CategoryEntity(name = "Travel Goal", iconKey = "flight", colorHex = 0xFF2E86AB, type = TransactionType.SAVINGS, isDefault = true),
            CategoryEntity(name = "House & Asset", iconKey = "account_balance", colorHex = 0xFF3A5A98, type = TransactionType.SAVINGS, isDefault = true),
            CategoryEntity(name = "Retirement", iconKey = "savings", colorHex = 0xFF4B7BEC, type = TransactionType.SAVINGS, isDefault = true),
            CategoryEntity(name = "Rainy Day", iconKey = "umbrella", colorHex = 0xFF008B8B, type = TransactionType.SAVINGS, isDefault = true)
        )

        fun getDatabaseFile(context: Context): File =
            context.applicationContext.getDatabasePath(DATABASE_NAME)

        fun getInstance(context: Context): FinFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        fun validateCandidateSqliteFile(candidateFile: File) {
            require(candidateFile.exists() && candidateFile.length() >= 100L) {
                "Selected file is empty or unreadable."
            }
            val header = ByteArray(16)
            candidateFile.inputStream().use { input ->
                val read = input.read(header)
                require(read == 16 && SqliteBackupValidator.hasValidSqliteHeader(header)) {
                    "Selected file is not a valid SQLite 3 database."
                }
            }

            val sqliteDb = SQLiteDatabase.openDatabase(
                candidateFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            sqliteDb.use { db ->
                db.rawQuery("PRAGMA quick_check", null).use { cursor ->
                    val status = if (cursor.moveToFirst()) cursor.getString(0) else ""
                    require(status.equals("ok", ignoreCase = true)) {
                        "SQLite integrity check failed ($status)."
                    }
                }
                val tables = mutableSetOf<String>()
                db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type = 'table'",
                    null
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        tables.add(cursor.getString(0))
                    }
                }
                require(SqliteBackupValidator.hasRequiredSchemaTables(tables)) {
                    "This SQLite database does not contain FinFlow data tables."
                }
            }
        }

        fun replaceWithVerifiedDatabaseFile(context: Context, verifiedFile: File): FinFlowDatabase {
            return synchronized(this) {
                val appContext = context.applicationContext
                INSTANCE?.close()
                INSTANCE = null

                val targetFile = getDatabaseFile(appContext)
                targetFile.parentFile?.mkdirs()
                File("${targetFile.absolutePath}-wal").delete()
                File("${targetFile.absolutePath}-shm").delete()
                File("${targetFile.absolutePath}-journal").delete()

                verifiedFile.copyTo(targetFile, overwrite = true)

                buildDatabase(appContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): FinFlowDatabase {
            return Room.databaseBuilder(
                context,
                FinFlowDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.categoryDao()?.insertCategories(DefaultCategories)
                        }
                    }
                })
                .build()
        }
    }
}
