package at.fightplan.data

import at.fightplan.domain.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupCodecTest {
    private val sample = BackupData(
        exportedAt = "2026-11-25T12:00:00",
        settings = AppSettings(
            startWeightKg = 78.0,
            goalWeightKg = 74.0,
            kcalOffsets = mapOf("LIGHT" to -150),
            lastAdjustmentDecisionEpochDay = 20500,
            maintenanceApplied = false,
        ),
        weights = listOf(WeightEntity(20500, 78.2), WeightEntity(20501, 77.95)),
        waist = listOf(WaistEntity(20500, 81.5)),
        checkIns = listOf(
            CheckInEntity(20503, 7.5, 3, true, false, true, null),
            CheckInEntity(20510, 8.25, 4, false, true, false, 52.5),
        ),
    )

    @Test
    fun roundTripIsIdentical() {
        val text = BackupCodec.encode(sample)
        assertEquals(sample, BackupCodec.decode(text))
        // zweimal kodieren ergibt denselben Text
        assertEquals(text, BackupCodec.encode(BackupCodec.decode(text)))
    }

    @Test
    fun emptyBackup() {
        val empty = BackupData(exportedAt = "x", settings = AppSettings(), weights = emptyList(), waist = emptyList(),
            checkIns = emptyList())
        assertEquals(empty, BackupCodec.decode(BackupCodec.encode(empty)))
    }

    @Test
    fun oldBackupWithAlarmFieldsStillImports() {
        val old = BackupCodec.encode(sample).replace(
            "\"kcalOffsets\"",
            "\"alarmTimeOverrides\": {\"checkin\": \"19:00\"},\n        \"disabledAlarms\": [\"x\"],\n        \"kcalOffsets\"",
        )
        assertEquals(sample, BackupCodec.decode(old))
    }

    @Test
    fun oldBackupWithMealChecksStillImports() {
        val old = BackupCodec.encode(sample).replace(
            "\"checkIns\"",
            "\"mealChecks\": [{\"epochDay\": 20500, \"mealId\": \"mo-1\"}],\n    \"checkIns\"",
        )
        assertEquals(sample, BackupCodec.decode(old))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsForeignJson() {
        BackupCodec.decode(BackupCodec.encode(sample).replace("fightplan-backup", "something-else"))
    }
}
