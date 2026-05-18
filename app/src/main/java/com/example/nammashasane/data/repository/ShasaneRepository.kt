package com.example.nammashasane.data.repository

import com.example.nammashasane.data.dao.ShasaneDao
import com.example.nammashasane.data.entity.Shasane
import kotlinx.coroutines.flow.Flow

class ShasaneRepository(private val shasaneDao: ShasaneDao) {
    val allShasanes: Flow<List<Shasane>> = shasaneDao.getAllShasanes()

    suspend fun insert(shasane: Shasane) {
        shasaneDao.insertShasane(shasane)
    }

    // --- NEW: Repository Update Logic ---
    suspend fun update(shasane: Shasane) {
        shasaneDao.updateShasane(shasane)
    }

    suspend fun getShasaneById(id: Int): Shasane? {
        return shasaneDao.getShasaneById(id)
    }

    suspend fun delete(shasane: Shasane) {
        shasaneDao.delete(shasane)
    }
}