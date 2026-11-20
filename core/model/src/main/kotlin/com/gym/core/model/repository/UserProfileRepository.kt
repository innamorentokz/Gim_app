package com.gym.core.model.repository

import com.gym.core.model.Equipment
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.model.UserProfile
import kotlinx.coroutines.flow.Flow

// [START:TASK-024] Clean domain repository contract for user profile and equipment calibration
interface UserProfileRepository {
    fun getUserProfile(id: String = "default_user"): Flow<UserProfile?>
    suspend fun getUserProfileSync(id: String = "default_user"): UserProfile?
    suspend fun saveUserProfile(profile: UserProfile)
    suspend fun updateWeight(newWeight: Float, id: String = "default_user")
    suspend fun hasCompletedProfile(): Boolean
    suspend fun deleteUserProfile(id: String = "default_user")

    fun getAllEquipmentSettings(): Flow<Map<Equipment, EquipmentWeightProfile>>
    suspend fun getSettingsForEquipment(equipment: Equipment): EquipmentWeightProfile
    suspend fun saveEquipmentSettings(profile: EquipmentWeightProfile)
}
// [END:TASK-024]
