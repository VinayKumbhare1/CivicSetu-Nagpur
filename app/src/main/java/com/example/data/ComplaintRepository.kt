package com.example.data

import com.example.model.CivicComplaint
import kotlinx.coroutines.flow.Flow

class ComplaintRepository(private val complaintDao: ComplaintDao) {
    val allComplaints: Flow<List<CivicComplaint>> = complaintDao.getAllComplaints()

    fun getComplaintsByZone(zoneNumber: Int): Flow<List<CivicComplaint>> {
        return complaintDao.getComplaintsByZone(zoneNumber)
    }

    fun getComplaintsByCategory(categoryId: String): Flow<List<CivicComplaint>> {
        return complaintDao.getComplaintsByCategory(categoryId)
    }

    suspend fun getComplaintById(id: String): CivicComplaint? {
        return complaintDao.getComplaintById(id)
    }

    suspend fun insertComplaint(complaint: CivicComplaint) {
        complaintDao.insertComplaint(complaint)
    }

    suspend fun toggleUpvote(complaint: CivicComplaint) {
        if (complaint.isUpvotedByMe) {
            complaintDao.removeUpvoteComplaint(complaint.id)
        } else {
            complaintDao.upvoteComplaint(complaint.id)
        }
    }

    suspend fun deleteComplaint(id: String) {
        complaintDao.deleteComplaint(id)
    }
}
