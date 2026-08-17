package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.CivicComplaint
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM civic_complaints ORDER BY createdAt DESC")
    fun getAllComplaints(): Flow<List<CivicComplaint>>

    @Query("SELECT * FROM civic_complaints WHERE id = :id")
    suspend fun getComplaintById(id: String): CivicComplaint?

    @Query("SELECT * FROM civic_complaints WHERE zoneNumber = :zoneNumber ORDER BY createdAt DESC")
    fun getComplaintsByZone(zoneNumber: Int): Flow<List<CivicComplaint>>

    @Query("SELECT * FROM civic_complaints WHERE categoryId = :categoryId ORDER BY createdAt DESC")
    fun getComplaintsByCategory(categoryId: String): Flow<List<CivicComplaint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: CivicComplaint)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(complaints: List<CivicComplaint>)

    @Update
    suspend fun updateComplaint(complaint: CivicComplaint)

    @Query("UPDATE civic_complaints SET upvotes = upvotes + 1, isUpvotedByMe = 1 WHERE id = :id")
    suspend fun upvoteComplaint(id: String)

    @Query("UPDATE civic_complaints SET upvotes = upvotes - 1, isUpvotedByMe = 0 WHERE id = :id")
    suspend fun removeUpvoteComplaint(id: String)

    @Query("DELETE FROM civic_complaints WHERE id = :id")
    suspend fun deleteComplaint(id: String)
}
