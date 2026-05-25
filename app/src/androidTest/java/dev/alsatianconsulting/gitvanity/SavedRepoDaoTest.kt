package dev.alsatianconsulting.gitvanity

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.alsatianconsulting.gitvanity.data.local.AppDatabase
import dev.alsatianconsulting.gitvanity.data.local.dao.SavedRepoDao
import dev.alsatianconsulting.gitvanity.data.local.entity.SavedRepoEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavedRepoDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: SavedRepoDao

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java
        ).build()
        dao = db.savedRepoDao()
    }

    @After
    fun teardown() = db.close()

    @Test
    fun insertAndRetrieveRepo() = runTest {
        val entity = SavedRepoEntity("1", "owner", "repo", "owner/repo", false, 1000L, null)
        dao.insertRepo(entity)
        val repos = dao.getAllRepos().first()
        assertEquals(1, repos.size)
        assertEquals("owner/repo", repos[0].fullName)
    }

    @Test
    fun deleteRepo() = runTest {
        val entity = SavedRepoEntity("1", "owner", "repo", "owner/repo", false, 1000L, null)
        dao.insertRepo(entity)
        dao.deleteRepo(entity)
        val repos = dao.getAllRepos().first()
        assertTrue(repos.isEmpty())
    }

    @Test
    fun updateLastViewed() = runTest {
        val entity = SavedRepoEntity("1", "owner", "repo", "owner/repo", false, 1000L, null)
        dao.insertRepo(entity)
        dao.updateLastViewed("1", 9999L)
        val updated = dao.getRepoById("1")
        assertEquals(9999L, updated?.lastViewedAt)
    }
}
