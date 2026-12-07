package at.fightplan.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import at.fightplan.data.FightDatabase
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

/** Alte Datenbank (Version 1 mit Essens-Häkchen) muss beim Update ohne Datenverlust migrieren. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class MigrationTest {
    @Test
    fun v1ToV2KeepsWeightsAndCheckIns() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val path = ctx.getDatabasePath("fightplan.db").apply { parentFile!!.mkdirs(); delete() }

        // Datenbank genau so anlegen, wie Room sie in Version 1 erzeugt hat (aus dem exportierten Schema).
        val schemaFile = listOf(File("schemas"), File("app/schemas")).first { it.exists() }
            .resolve("at.fightplan.data.FightDatabase/1.json")
        val db1 = Json.parseToJsonElement(schemaFile.readText()).jsonObject.getValue("database").jsonObject
        SQLiteDatabase.openOrCreateDatabase(path, null).use { db ->
            db1.getValue("entities").jsonArray.forEach { e ->
                val o = e.jsonObject
                val table = o.getValue("tableName").jsonPrimitive.content
                db.execSQL(o.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table))
            }
            db1.getValue("setupQueries").jsonArray.forEach { db.execSQL(it.jsonPrimitive.content) }
            db.execSQL("INSERT INTO weights VALUES (20500, 78.1), (20501, 77.9)")
            db.execSQL("INSERT INTO checkins VALUES (20503, 7.5, 3, 1, 0, 1, NULL)")
            db.execSQL("INSERT INTO meal_checks VALUES (20500, 'mo-1')")
            db.version = 1
        }

        val db = FightDatabase.create(ctx)
        runBlocking {
            assertEquals(listOf(78.1, 77.9), db.dao().allWeights().map { it.kg })
            assertEquals(1, db.dao().allCheckIns().size)
        }
        val tables = db.openHelper.readableDatabase.query("SELECT name FROM sqlite_master WHERE type='table'").use { c ->
            buildList { while (c.moveToNext()) add(c.getString(0)) }
        }
        assertFalse("meal_checks" in tables)
        db.close()
    }
}
