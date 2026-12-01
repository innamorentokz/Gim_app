package com.gym.core.database

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// [START:TASK-043] Test suite verifying exercises catalog data integrity and translation sanity
class ExercisesCatalogIntegrityTest {

    private fun loadCatalog(): JSONArray {
        // Try multiple relative paths depending on test execution working dir
        val candidates = listOf(
            File("src/main/assets/exercises_catalog.json"),
            File("core/database/src/main/assets/exercises_catalog.json"),
            File("../core/database/src/main/assets/exercises_catalog.json")
        )
        val file = candidates.find { it.exists() }
            ?: throw IllegalStateException("exercises_catalog.json not found in test working dir: ${File(".").absolutePath}")
        val jsonStr = file.readText(Charsets.UTF_8)
        return JSONArray(jsonStr)
    }

    @Test
    fun testCatalogSize_containsFullDataset() {
        val array = loadCatalog()
        assertEquals(1324, array.length())
    }

    @Test
    fun testTricepsKickbacks_notTranslatedAsLegKicks() {
        val array = loadCatalog()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val nameEn = obj.optString("nameEn", "").lowercase()
            val nameRu = obj.optString("name", "").lowercase()
            val muscle = obj.optString("primaryMuscleGroup", "")

            if (nameEn.contains("kickback") && muscle == "TRICEPS") {
                assertFalse(
                    "Exercise ID ${obj.get("id")} ($nameEn) should not contain 'махи ногой' in Russian name: '$nameRu'",
                    nameRu.contains("махи ногой")
                )
                assertTrue(
                    "Exercise ID ${obj.get("id")} ($nameEn) should mention 'разгибан': '$nameRu'",
                    nameRu.contains("разгибан")
                )
            }
        }
    }

    @Test
    fun testPushUps_notClassifiedAsHamstrings() {
        val array = loadCatalog()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val nameEn = obj.optString("nameEn", "").lowercase()
            val muscle = obj.optString("primaryMuscleGroup", "")

            if (nameEn.contains("push-up") || nameEn.contains("pushup")) {
                assertFalse(
                    "Push-up ID ${obj.get("id")} ($nameEn) must not be classified as LEGS_HAMSTRINGS",
                    muscle == "LEGS_HAMSTRINGS"
                )
            }
        }
    }

    @Test
    fun testElevatorExercise_classifiedAsCalves() {
        val array = loadCatalog()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            if (obj.optInt("id") == 751) {
                assertEquals("CALVES", obj.optString("primaryMuscleGroup"))
            }
        }
    }
}
// [END:TASK-043]
