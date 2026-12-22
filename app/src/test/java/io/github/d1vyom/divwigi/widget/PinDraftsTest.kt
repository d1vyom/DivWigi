package io.github.d1vyom.divwigi.widget

import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesSerializer
import io.github.d1vyom.divwigi.store.*
import kotlinx.coroutines.*
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.Instant

class PinDraftsTest {
    @get:Rule val temporary = TemporaryFolder()
    private val now = Instant.EPOCH
    private val frost = Style("c1", Tint.FROST, 70, 24)
    private val mint = Style("c5", Tint.MINT, 40, 16)

    @Test fun reverseOrderRetryAndCancellation() = runBlocking {
        val job = Job()
        try {
            val drafts = PinDrafts(createStorage(job))
            val a = drafts.create(frost, now)
            val b = drafts.create(mint, now)
            val retry = drafts.create(frost, now)
            assertEquals(mint, drafts.consume(b, now))
            assertNull(drafts.consume(b, now))
            assertEquals(frost, drafts.consume(retry, now.plusSeconds(86399)))
            assertNull(drafts.consume(a, now.plusSeconds(86400)))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test fun lateConfirmationPreservesUserEdits() = runBlocking {
        val job = Job()
        try {
            val styles = Styles(createStorage(job))
            styles.save(7, mint)
            styles.saveIfAbsent(7, frost)
            assertEquals(mint, styles.read(7, io.github.d1vyom.divwigi.catalog.Family.CLOCK))
        } finally {
            job.cancelAndJoin()
        }
    }

    private fun createStorage(job: Job) = PreferenceDataStoreFactory.create(
        storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) {
            temporary.root.resolve("styles.preferences_pb").toOkioPath()
        },
        scope = CoroutineScope(Dispatchers.IO + job),
    )

}
