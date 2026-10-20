package com.example.tactical.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.tactical.model.TacticalEvalItem
import com.example.tactical.model.TacticalMatchEval
import com.example.tactical.model.TacticalPrinciple
import com.example.tactical.model.TacticalRole
import kotlinx.coroutines.flow.Flow

@Dao
interface TacticalDao {

    // --- ROLES ---
    @Query("SELECT * FROM tactical_roles WHERE isDeleted = 0 ORDER BY sortOrder ASC, createdAt ASC")
    fun getActiveRolesFlow(): Flow<List<TacticalRole>>

    @Query("SELECT * FROM tactical_roles WHERE isDeleted = 0 ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getActiveRoles(): List<TacticalRole>

    @Query("SELECT * FROM tactical_roles ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getAllRoles(): List<TacticalRole>

    @Query("SELECT * FROM tactical_roles WHERE id = :id LIMIT 1")
    suspend fun getRoleById(id: Long): TacticalRole?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRole(role: TacticalRole): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoles(roles: List<TacticalRole>): List<Long>

    @Update
    suspend fun updateRole(role: TacticalRole)

    @Query("UPDATE tactical_roles SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeleteRole(id: Long)

    // --- PRINCIPLES (INGATAN SINGKAT) ---
    @Query("SELECT * FROM tactical_principles WHERE roleId = :roleId AND isDeleted = 0 ORDER BY sortOrder ASC, createdAt ASC")
    fun getPrinciplesForRoleFlow(roleId: Long): Flow<List<TacticalPrinciple>>

    @Query("SELECT * FROM tactical_principles WHERE isDeleted = 0 ORDER BY roleId ASC, sortOrder ASC, createdAt ASC")
    fun getAllActivePrinciplesFlow(): Flow<List<TacticalPrinciple>>

    @Query("SELECT * FROM tactical_principles WHERE roleId = :roleId AND isDeleted = 0 ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getPrinciplesForRole(roleId: Long): List<TacticalPrinciple>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrinciple(principle: TacticalPrinciple): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrinciples(principles: List<TacticalPrinciple>): List<Long>

    @Update
    suspend fun updatePrinciple(principle: TacticalPrinciple)

    @Query("UPDATE tactical_principles SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeletePrinciple(id: Long)

    @Query("DELETE FROM tactical_principles WHERE id = :id")
    suspend fun hardDeletePrinciple(id: Long)

    // --- MATCH EVALUATIONS ---
    @Query("SELECT * FROM tactical_match_evals ORDER BY timestamp DESC")
    fun getAllMatchEvalsFlow(): Flow<List<TacticalMatchEval>>

    @Query("SELECT * FROM tactical_match_evals WHERE roleId = :roleId ORDER BY timestamp DESC")
    fun getMatchEvalsForRoleFlow(roleId: Long): Flow<List<TacticalMatchEval>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchEval(eval: TacticalMatchEval): Long

    @Update
    suspend fun updateMatchEval(eval: TacticalMatchEval)

    @Query("SELECT * FROM tactical_match_evals WHERE id = :id LIMIT 1")
    suspend fun getMatchEvalById(id: Long): TacticalMatchEval?

    @Query("DELETE FROM tactical_match_evals WHERE id = :id")
    suspend fun deleteMatchEval(id: Long)

    @Query("SELECT COUNT(*) FROM tactical_match_evals WHERE roleId = :roleId")
    suspend fun getMatchCountForRole(roleId: Long): Int

    // --- EVAL ITEMS (STATUS ✅ / ❎) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvalItems(items: List<TacticalEvalItem>): List<Long>

    @Query("SELECT * FROM tactical_eval_items WHERE evalId = :evalId")
    suspend fun getEvalItemsForEval(evalId: Long): List<TacticalEvalItem>

    @Query("SELECT * FROM tactical_eval_items")
    suspend fun getAllEvalItems(): List<TacticalEvalItem>

    @Query("SELECT * FROM tactical_eval_items")
    fun getAllEvalItemsFlow(): Flow<List<TacticalEvalItem>>

    @Query("DELETE FROM tactical_eval_items WHERE evalId = :evalId")
    suspend fun deleteEvalItemsForEval(evalId: Long)

    @Query("SELECT * FROM tactical_principles")
    suspend fun getAllPrinciples(): List<TacticalPrinciple>

    @Query("SELECT * FROM tactical_match_evals")
    suspend fun getAllMatchEvals(): List<TacticalMatchEval>

    @Query("DELETE FROM tactical_roles")
    suspend fun deleteAllRoles()

    @Query("DELETE FROM tactical_principles")
    suspend fun deleteAllPrinciples()

    @Query("DELETE FROM tactical_match_evals")
    suspend fun deleteAllMatchEvals()

    @Query("DELETE FROM tactical_eval_items")
    suspend fun deleteAllEvalItems()

    // --- HERO PLAYBOOK & ROLE LANE NOTES ---
    @Query("SELECT * FROM hero_playbooks ORDER BY heroName ASC")
    fun getAllHeroPlaybooksFlow(): Flow<List<com.example.tactical.model.HeroPlaybook>>

    @Query("SELECT * FROM hero_playbooks WHERE roleLane = :lane ORDER BY heroName ASC")
    fun getHeroPlaybooksByLaneFlow(lane: String): Flow<List<com.example.tactical.model.HeroPlaybook>>

    @Query("SELECT * FROM hero_playbooks WHERE heroId = :heroId LIMIT 1")
    suspend fun getHeroPlaybookById(heroId: String): com.example.tactical.model.HeroPlaybook?

    @Query("SELECT * FROM hero_playbooks")
    suspend fun getAllHeroPlaybooks(): List<com.example.tactical.model.HeroPlaybook>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeroPlaybook(hero: com.example.tactical.model.HeroPlaybook)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeroPlaybooks(heroes: List<com.example.tactical.model.HeroPlaybook>)

    @Update
    suspend fun updateHeroPlaybook(hero: com.example.tactical.model.HeroPlaybook)

    @Query("SELECT * FROM role_lane_notes")
    fun getAllRoleLaneNotesFlow(): Flow<List<com.example.tactical.model.RoleLaneNote>>

    @Query("SELECT * FROM role_lane_notes WHERE roleLane = :lane LIMIT 1")
    suspend fun getRoleLaneNote(lane: String): com.example.tactical.model.RoleLaneNote?

    @Query("SELECT * FROM role_lane_notes")
    suspend fun getAllRoleLaneNotes(): List<com.example.tactical.model.RoleLaneNote>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoleLaneNotes(notes: List<com.example.tactical.model.RoleLaneNote>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoleLaneNote(note: com.example.tactical.model.RoleLaneNote)

    @Query("DELETE FROM hero_playbooks")
    suspend fun deleteAllHeroPlaybooks()

    @Query("DELETE FROM role_lane_notes")
    suspend fun deleteAllRoleLaneNotes()

    // --- TACTICAL SITUATIONS (SITUASI RUMIT) ---
    @Query("SELECT * FROM tactical_situations ORDER BY sortOrder ASC, id ASC")
    fun getAllSituationsFlow(): Flow<List<com.example.tactical.model.TacticalSituation>>

    @Query("SELECT * FROM tactical_situations ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllSituations(): List<com.example.tactical.model.TacticalSituation>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSituations(situations: List<com.example.tactical.model.TacticalSituation>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSituation(situation: com.example.tactical.model.TacticalSituation): Long

    @Update
    suspend fun updateSituation(situation: com.example.tactical.model.TacticalSituation)

    @Query("DELETE FROM tactical_situations WHERE id = :id")
    suspend fun deleteSituation(id: Long)

    @Query("DELETE FROM tactical_situations")
    suspend fun deleteAllSituations()

}
