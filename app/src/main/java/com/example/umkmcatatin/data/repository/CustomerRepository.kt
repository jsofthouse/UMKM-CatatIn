package com.example.umkmcatatin.data.repository

import com.example.umkmcatatin.data.local.dao.CustomerDao
import com.example.umkmcatatin.data.local.entity.CustomerEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerRepository @Inject constructor(
    private val customerDao: CustomerDao
) {
    /** Reuses an existing customer with the same name (case-insensitive), or creates a new one. */
    suspend fun findOrCreateByName(name: String): Long {
        val trimmed = name.trim()
        val existing = customerDao.findByName(trimmed)
        if (existing != null) return existing.id
        return customerDao.insert(CustomerEntity(name = trimmed))
    }
}
