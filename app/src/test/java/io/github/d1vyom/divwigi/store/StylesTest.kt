package io.github.d1vyom.divwigi.store

import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.d1vyom.divwigi.catalog.Family.BATTERY
import io.github.d1vyom.divwigi.catalog.Family.CALENDAR
import io.github.d1vyom.divwigi.catalog.Family.CLOCK
import io.github.d1vyom.divwigi.store.Tint.FROST
import io.github.d1vyom.divwigi.store.Tint.MINT
import io.github.d1vyom.divwigi.store.Tint.SKY
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class StylesTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun savesIndependentInstancesAndPersistsAcrossReopen() = runBlocking {
        val first = Style("c2", MINT, 40, 16)
        val second = Style("d2", SKY, 90, 32)
        withStorage { store ->
            store.save(7, first)
            store.save(8, second)
            assertEquals(Style("b1", FROST, 70, 24), store.read(9, BATTERY))
        }
        withStorage { store ->
            assertEquals(first, store.read(7, CLOCK))
            assertEquals(second, store.read(8, CALENDAR))
            store.restore(7, 9)
            assertEquals(first, store.read(9, CLOCK))
            assertEquals(Style("c1", FROST, 70, 24), store.read(7, CLOCK))
            store.remove(9)
            assertEquals(Style("c1", FROST, 70, 24), store.read(9, CLOCK))
            assertEquals(second, store.read(8, CALENDAR))
        }
    }

    @Test
    fun validatesFieldsIndependently() = withStorageTest { store ->
        store.save(7, Style("unknown", MINT, 45, 32))
        assertEquals(Style("c1", MINT, 45, 32), store.read(7, CLOCK))
        store.save(7, Style("d2", SKY, 55, 16))
        assertEquals(Style("c1", SKY, 55, 16), store.read(7, CLOCK))
        for (invalidOpacity in listOf(39, 41, 91)) {
            store.save(7, Style("c3", MINT, invalidOpacity, 0))
            assertEquals(Style("c3", MINT, 70, 24), store.read(7, CLOCK))
        }
    }

    @Test
    fun malformedEntriesKeepUnrelatedInstancesIntact() = runBlocking {
        val job = Job()
        val data = createStorage(job)
        try {
            val store = Styles(data)
            val valid = Style("c3", SKY, 45, 32)
            store.save(8, valid)
            data.edit {
                it[stringPreferencesKey("widget_7")] = "1|c2|PURPLE|45|32"
                it[stringPreferencesKey("widget_9")] = "2|c2|MINT|45|32"
                it[intPreferencesKey("widget_10")] = 100
            }
            assertEquals(Style("c2", FROST, 45, 32), store.read(7, CLOCK))
            assertEquals(Style("c1", FROST, 70, 24), store.read(9, CLOCK))
            assertEquals(Style("c1", FROST, 70, 24), store.read(10, CLOCK))
            assertEquals(valid, store.read(8, CLOCK))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun remapsOverlappingIdsInOneTransactionAndIgnoresMissingSources() = withStorageTest { store ->
        val first = Style("c2", MINT, 40, 16)
        val second = Style("c3", SKY, 50, 32)
        store.save(7, first)
        store.save(8, second)
        store.restore(mapOf(7 to 8, 8 to 9))
        store.restore(99, 9)
        store.restore(8, 8)
        assertEquals(Style("c1", FROST, 70, 24), store.read(7, CLOCK))
        assertEquals(first, store.read(8, CLOCK))
        assertEquals(second, store.read(9, CLOCK))
    }

    private fun createStorage(job: Job) = PreferenceDataStoreFactory.create(
        storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) {
            temporary.root.resolve("styles.preferences_pb").toOkioPath()
        },
        scope = CoroutineScope(Dispatchers.IO + job),
    )

    private fun withStorageTest(block: suspend (Styles) -> Unit) = runBlocking {
        withStorage(block)
    }

    private suspend fun withStorage(block: suspend (Styles) -> Unit) {
        val job = Job()
        val data = createStorage(job)
        try {
            block(Styles(data))
        } finally {
            job.cancelAndJoin()
        }
    }
}
