package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.GameGroup
import com.example.data.model.MatchLog
import com.example.data.model.MatchRuleStatus
import com.example.data.model.RuleItem
import com.example.tactical.data.TacticalDao
import com.example.tactical.model.TacticalEvalItem
import com.example.tactical.model.TacticalMatchEval
import com.example.tactical.model.TacticalPrinciple
import com.example.tactical.model.TacticalRole

@Database(
    entities = [
        GameGroup::class,
        RuleItem::class,
        MatchLog::class,
        MatchRuleStatus::class,
        TacticalRole::class,
        TacticalPrinciple::class,
        TacticalMatchEval::class,
        TacticalEvalItem::class,
        com.example.tactical.model.HeroPlaybook::class,
        com.example.tactical.model.RoleLaneNote::class,
        com.example.tactical.model.TacticalSituation::class
    ],
    version = 13,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun gameDao(): GameDao
    abstract fun tacticalDao(): TacticalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE rule_items ADD COLUMN description TEXT DEFAULT NULL")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tactical_principles ADD COLUMN description TEXT DEFAULT NULL")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `hero_playbooks` (
                        `heroId` TEXT NOT NULL,
                        `heroName` TEXT NOT NULL,
                        `roleLane` TEXT NOT NULL,
                        `avatarUrl` TEXT NOT NULL,
                        `tags` TEXT NOT NULL,
                        `dos` TEXT NOT NULL,
                        `donts` TEXT NOT NULL,
                        `combos` TEXT NOT NULL,
                        `coreItems` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`heroId`)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `role_lane_notes` (
                        `roleLane` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `generalNotes` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`roleLane`)
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Tambah kolom ke tactical_match_evals
                try {
                    db.execSQL("ALTER TABLE `tactical_match_evals` ADD COLUMN `heroName` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) { e.printStackTrace() }
                try {
                    db.execSQL("ALTER TABLE `tactical_match_evals` ADD COLUMN `complexSituation` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) { e.printStackTrace() }

                // Tambah kolom ke hero_playbooks
                try {
                    db.execSQL("ALTER TABLE `hero_playbooks` ADD COLUMN `strongAgainst` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) { e.printStackTrace() }
                try {
                    db.execSQL("ALTER TABLE `hero_playbooks` ADD COLUMN `strongAgainstNotes` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) { e.printStackTrace() }
                try {
                    db.execSQL("ALTER TABLE `hero_playbooks` ADD COLUMN `weakAgainst` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) { e.printStackTrace() }
                try {
                    db.execSQL("ALTER TABLE `hero_playbooks` ADD COLUMN `weakAgainstNotes` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) { e.printStackTrace() }

                // Buat tabel tactical_situations
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `tactical_situations` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Tambah kolom bar atribut ke hero_playbooks
                try {
                    db.execSQL("ALTER TABLE `hero_playbooks` ADD COLUMN `durability` INTEGER NOT NULL DEFAULT 5")
                } catch (e: Exception) { e.printStackTrace() }
                try {
                    db.execSQL("ALTER TABLE `hero_playbooks` ADD COLUMN `offense` INTEGER NOT NULL DEFAULT 5")
                } catch (e: Exception) { e.printStackTrace() }
                try {
                    db.execSQL("ALTER TABLE `hero_playbooks` ADD COLUMN `crowdControl` INTEGER NOT NULL DEFAULT 5")
                } catch (e: Exception) { e.printStackTrace() }
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Tambah kolom isPinned ke hero_playbooks
                try {
                    db.execSQL("ALTER TABLE `hero_playbooks` ADD COLUMN `isPinned` INTEGER NOT NULL DEFAULT 0")
                } catch (e: Exception) { e.printStackTrace() }
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Tambah kolom status (1 = Done, 0 = Blunder, 2 = N/A) ke tactical_eval_items
                try {
                    db.execSQL("ALTER TABLE `tactical_eval_items` ADD COLUMN `status` INTEGER NOT NULL DEFAULT 1")
                    // Sinkronisasi data lama: jika isDone == 0 maka status = 0
                    db.execSQL("UPDATE `tactical_eval_items` SET `status` = 0 WHERE `isDone` = 0")
                } catch (e: Exception) { e.printStackTrace() }
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `match_logs` ADD COLUMN `emotionLevel` TEXT")
                } catch (e: Exception) { e.printStackTrace() }
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `match_logs` ADD COLUMN `matchMode` TEXT")
                    db.execSQL("ALTER TABLE `match_logs` ADD COLUMN `constantCount` INTEGER")
                } catch (e: Exception) { e.printStackTrace() }
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try { db.execSQL("ALTER TABLE `rule_items` ADD COLUMN `groupName` TEXT") }
                catch (e: Exception) { e.printStackTrace() }
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "game_check_db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedDefaultData(dao: GameDao) {
            val now = System.currentTimeMillis()

            // 1. Mobile Legends
            val mlId = dao.insertGameGroup(
                GameGroup(
                    name = "Mobile Legends",
                    iconName = "sports_esports",
                    colorHex = "#D96B43",
                    createdAt = now - 86400000L * 3
                )
            )
            val mlRules = listOf(
                RuleItem(gameGroupId = mlId, title = "Istirahat 10 Menit & Stretching", iconName = "timer", colorHex = "#709775", sortOrder = 0, isDefaultDone = true, description = "Berdiri dari kursi, putar pergelangan kaki dan tangan, lalu rilekskan mata sejenak sebelum antre match baru."),
                RuleItem(gameGroupId = mlId, title = "Minum Air Putih (1 Gelas)", iconName = "water_drop", colorHex = "#457B9D", sortOrder = 1, isDefaultDone = true, description = "Minum minimal 250ml air putih agar konsentrasi dan waktu reaksi reflek tetap optimal."),
                RuleItem(gameGroupId = mlId, title = "Rilekskan Otot Jari & Tangan", iconName = "fitness_center", colorHex = "#E08D46", sortOrder = 2, isDefaultDone = true),
                RuleItem(gameGroupId = mlId, title = "Atur Napas & Mindset (No Tilt)", iconName = "self_improvement", colorHex = "#8E7DBE", sortOrder = 3, isDefaultDone = false, description = "Tarik napas dalam 4 detik, tahan 4 detik, hembuskan 4 detik. Jangan bawa rasa kesal dari match sebelumnya."),
                RuleItem(gameGroupId = mlId, title = "Evaluasi Singkat / Cek Replay", iconName = "psychology", colorHex = "#48A97A", sortOrder = 4, isDefaultDone = false)
            )
            val mlRuleIds = dao.insertRuleItems(mlRules)

            // 2. Honor of Kings
            val hokId = dao.insertGameGroup(
                GameGroup(
                    name = "Honor of Kings",
                    iconName = "shield",
                    colorHex = "#E08D46",
                    createdAt = now - 86400000L * 2
                )
            )
            val hokRules = listOf(
                RuleItem(gameGroupId = hokId, title = "Cek Posisi Duduk Ergonomis", iconName = "airline_seat_recline_normal", colorHex = "#3D5A80", sortOrder = 0, isDefaultDone = true),
                RuleItem(gameGroupId = hokId, title = "Istirahat Mata dari Layar (20-20-20)", iconName = "visibility", colorHex = "#48A97A", sortOrder = 1, isDefaultDone = true),
                RuleItem(gameGroupId = hokId, title = "Peregangan Punggung & Bahu", iconName = "fitness_center", colorHex = "#D96B43", sortOrder = 2, isDefaultDone = false),
                RuleItem(gameGroupId = hokId, title = "Minum Air Hangat", iconName = "water_drop", colorHex = "#457B9D", sortOrder = 3, isDefaultDone = true)
            )
            val hokRuleIds = dao.insertRuleItems(hokRules)

            // 3. PUBG Mobile
            val pubgId = dao.insertGameGroup(
                GameGroup(
                    name = "PUBG Mobile",
                    iconName = "bolt",
                    colorHex = "#709775",
                    createdAt = now - 86400000L
                )
            )
            val pubgRules = listOf(
                RuleItem(gameGroupId = pubgId, title = "Cek Baterai & Suhu Perangkat", iconName = "battery_charging_full", colorHex = "#E76F51", sortOrder = 0, isDefaultDone = true),
                RuleItem(gameGroupId = pubgId, title = "Postur Duduk Tegak & Rileks", iconName = "self_improvement", colorHex = "#8E7DBE", sortOrder = 1, isDefaultDone = true),
                RuleItem(gameGroupId = pubgId, title = "Regangkan Pergelangan Tangan", iconName = "fitness_center", colorHex = "#E08D46", sortOrder = 2, isDefaultDone = false),
                RuleItem(gameGroupId = pubgId, title = "Minum Air Sebelum Antre Match", iconName = "water_drop", colorHex = "#457B9D", sortOrder = 3, isDefaultDone = true)
            )
            val pubgRuleIds = dao.insertRuleItems(pubgRules)

            // Sample matches for initial statistics preview
            if (mlRuleIds.size >= 5) {
                val match1Time = now - (3600000L * 4)
                val m1Id = dao.insertMatchLog(
                    MatchLog(
                        matchNumber = 1,
                        gameGroupId = mlId,
                        timestamp = match1Time,
                        matchResult = "WIN",
                        notes = "Menang comeback! Istirahat 10 menit sangat bantu fokus."
                    )
                )
                dao.insertMatchRuleStatuses(
                    listOf(
                        MatchRuleStatus(matchLogId = m1Id, ruleItemId = mlRuleIds[0], isDone = true),
                        MatchRuleStatus(matchLogId = m1Id, ruleItemId = mlRuleIds[1], isDone = true),
                        MatchRuleStatus(matchLogId = m1Id, ruleItemId = mlRuleIds[2], isDone = true),
                        MatchRuleStatus(matchLogId = m1Id, ruleItemId = mlRuleIds[3], isDone = true),
                        MatchRuleStatus(matchLogId = m1Id, ruleItemId = mlRuleIds[4], isDone = false)
                    )
                )

                val match2Time = now - (3600000L * 2)
                val m2Id = dao.insertMatchLog(
                    MatchLog(
                        matchNumber = 2,
                        gameGroupId = mlId,
                        timestamp = match2Time,
                        matchResult = "LOSE",
                        notes = "Agak tilt di early game, lupa stretching."
                    )
                )
                dao.insertMatchRuleStatuses(
                    listOf(
                        MatchRuleStatus(matchLogId = m2Id, ruleItemId = mlRuleIds[0], isDone = false),
                        MatchRuleStatus(matchLogId = m2Id, ruleItemId = mlRuleIds[1], isDone = true),
                        MatchRuleStatus(matchLogId = m2Id, ruleItemId = mlRuleIds[2], isDone = false),
                        MatchRuleStatus(matchLogId = m2Id, ruleItemId = mlRuleIds[3], isDone = false),
                        MatchRuleStatus(matchLogId = m2Id, ruleItemId = mlRuleIds[4], isDone = true)
                    )
                )
            }

            if (hokRuleIds.size >= 4) {
                val match3Time = now - (3600000L * 1)
                val m3Id = dao.insertMatchLog(
                    MatchLog(
                        matchNumber = 1,
                        gameGroupId = hokId,
                        timestamp = match3Time,
                        matchResult = "WIN",
                        notes = "Posisi duduk ergonomis bikin tangan tidak pegal."
                    )
                )
                dao.insertMatchRuleStatuses(
                    listOf(
                        MatchRuleStatus(matchLogId = m3Id, ruleItemId = hokRuleIds[0], isDone = true),
                        MatchRuleStatus(matchLogId = m3Id, ruleItemId = hokRuleIds[1], isDone = true),
                        MatchRuleStatus(matchLogId = m3Id, ruleItemId = hokRuleIds[2], isDone = true),
                        MatchRuleStatus(matchLogId = m3Id, ruleItemId = hokRuleIds[3], isDone = true)
                    )
                )
            }
        }

        suspend fun seedTacticalDefaultData(dao: TacticalDao) {
            val roles = listOf(
                TacticalRole(name = "Gold Laner", colorHex = "#FFB300", sortOrder = 0),
                TacticalRole(name = "EXP Laner", colorHex = "#00E676", sortOrder = 1),
                TacticalRole(name = "Mid Laner", colorHex = "#00B0FF", sortOrder = 2),
                TacticalRole(name = "Roamer", colorHex = "#E040FB", sortOrder = 3),
                TacticalRole(name = "Jungler", colorHex = "#FF5252", sortOrder = 4)
            )
            val roleIds = dao.insertRoles(roles)
            if (roleIds.isNotEmpty()) {
                val goldId = roleIds[0]
                val goldPrinciples = listOf(
                    TacticalPrinciple(roleId = goldId, text = "Sabar tunggu tank buka map", sortOrder = 0),
                    TacticalPrinciple(roleId = goldId, text = "Perhatikan posisi EXP lawan di mini map", sortOrder = 1),
                    TacticalPrinciple(roleId = goldId, text = "Jangan maju sebelum CC musuh keluar", sortOrder = 2),
                    TacticalPrinciple(roleId = goldId, text = "Cek semak sekitar sebelum ambil wave minion", sortOrder = 3)
                )
                dao.insertPrinciples(goldPrinciples)

                if (roleIds.size > 1) {
                    val expId = roleIds[1]
                    val expPrinciples = listOf(
                        TacticalPrinciple(roleId = expId, text = "Disiplin zoning & tahan wave minion", sortOrder = 0),
                        TacticalPrinciple(roleId = expId, text = "Siap rotasi kontes Turtle menit 2", sortOrder = 1),
                        TacticalPrinciple(roleId = expId, text = "Fokus incar backline / core musuh saat war", sortOrder = 2)
                    )
                    dao.insertPrinciples(expPrinciples)
                }

                if (roleIds.size > 3) {
                    val roamId = roleIds[3]
                    val roamPrinciples = listOf(
                        TacticalPrinciple(roleId = roamId, text = "Buka vision semak sebelum gold laner lewat", sortOrder = 0),
                        TacticalPrinciple(roleId = roamId, text = "Jaga core saat farming, jangan roaming tanpa arah", sortOrder = 1),
                        TacticalPrinciple(roleId = roamId, text = "Simpan skill CC untuk cancel ultimate lawan", sortOrder = 2)
                    )
                    dao.insertPrinciples(roamPrinciples)
                }
            }

            val defaultSituations = listOf(
                com.example.tactical.model.TacticalSituation(title = "MM Lawan Agresif Dive Belakang", sortOrder = 0),
                com.example.tactical.model.TacticalSituation(title = "Ga Ada Tank Tebel / No Frontline", sortOrder = 1),
                com.example.tactical.model.TacticalSituation(title = "Roam Kawan Gak Buka Map / No Vision", sortOrder = 2),
                com.example.tactical.model.TacticalSituation(title = "Kalah Power Draft / Outdrafted", sortOrder = 3),
                com.example.tactical.model.TacticalSituation(title = "Kawan Troll / Feeding / AFK", sortOrder = 4)
            )
            dao.insertSituations(defaultSituations)
        }
    }
}
