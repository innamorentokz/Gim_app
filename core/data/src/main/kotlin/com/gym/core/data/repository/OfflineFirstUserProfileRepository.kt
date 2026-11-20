package com.gym.core.data.repository

import com.gym.core.database.dao.EquipmentSettingsDao
import com.gym.core.database.dao.UserProfileDao
import com.gym.core.database.mapper.toDomain
import com.gym.core.database.mapper.toEntity
import com.gym.core.model.Equipment
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.model.UserProfile
import com.gym.core.model.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// [START:TASK-024] Offline-first UserProfileRepository implementation isolating UserProfileDao and EquipmentSettingsDao
class OfflineFirstUserProfileRepository(
    private val userProfileDao: UserProfileDao,
    private val equipmentSettingsDao: EquipmentSettingsDao
) : UserProfileRepository {

    override fun getUserProfile(id: String): Flow<UserProfile?> =
        userProfileDao.getUserProfile(id).map { it?.toDomain() }

    override suspend fun getUserProfileSync(id: String): UserProfile? =
        userProfileDao.getUserProfileSync(id)?.toDomain()

    override suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.saveUserProfile(profile.toEntity())
    }

    override suspend fun updateWeight(newWeight: Float, id: String) {
        userProfileDao.updateWeight(newWeight, id)
    }

    override suspend fun hasCompletedProfile(): Boolean =
        userProfileDao.hasCompletedProfile() > 0

    override suspend fun deleteUserProfile(id: String) {
        userProfileDao.deleteUserProfile(id)
    }

    override fun getAllEquipmentSettings(): Flow<Map<Equipment, EquipmentWeightProfile>> =
        equipmentSettingsDao.getAllSettings().map { list ->
            val map = Equipment.entries.associateWith { EquipmentWeightProfile.defaultFor(it) }.toMutableMap()
            list.forEach { entity ->
                map[entity.equipment] = entity.toDomain()
            }
            map
        }

    override suspend fun getSettingsForEquipment(equipment: Equipment): EquipmentWeightProfile =
        equipmentSettingsDao.getSettingsForEquipment(equipment)?.toDomain()
            ?: EquipmentWeightProfile.defaultFor(equipment)

    override suspend fun saveEquipmentSettings(profile: EquipmentWeightProfile) {
        equipmentSettingsDao.saveSettings(profile.toEntity())
    }
}
// [END:TASK-024]
