package com.rootlocalghost.finflow

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.rootlocalghost.finflow.data.local.LocalAutoBackupManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class LocalAutoBackupTest {

    @Test
    fun backupDirectoryIsCreatedInsideAppPrivateFilesDir() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dir = LocalAutoBackupManager.getBackupDirectory(context)
        assertTrue(dir.exists())
        assertTrue(dir.isDirectory)
        assertTrue(dir.absolutePath.startsWith(context.filesDir.absolutePath))
    }

    @Test
    fun listBackupsReturnsSortedFilesAndCalculatesSize() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dir = LocalAutoBackupManager.getBackupDirectory(context)
        dir.listFiles()?.forEach { it.delete() }

        val older = File(dir, "finflow_auto_20260101_100000.db").apply {
            writeBytes(ByteArray(128))
            setLastModified(1_000L)
        }
        val newer = File(dir, "finflow_auto_20260102_100000.db").apply {
            writeBytes(ByteArray(256))
            setLastModified(2_000L)
        }

        val backups = LocalAutoBackupManager.listBackups(context)
        assertEquals(2, backups.size)
        assertEquals(newer.name, backups[0].name)
        assertEquals(older.name, backups[1].name)
        assertEquals(384L, LocalAutoBackupManager.getTotalBackupSizeBytes(context))

        older.delete()
        newer.delete()
    }
}
