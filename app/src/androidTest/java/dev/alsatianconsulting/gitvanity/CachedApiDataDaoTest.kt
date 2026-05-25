package dev.alsatianconsulting.gitvanity

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.alsatianconsulting.gitvanity.data.local.AppDatabase
import dev.alsatianconsulting.gitvanity.data.local.dao.CachedApiDataDao
import dev.alsatianconsulting.gitvanity.data.local.entity.CachedApiDataEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CachedApiDataDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: CachedApiDataDao

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java
        ).build()
        dao = db.cachedApiDataDao()
    }

    @After
    fun teardown() = db.close()

    @Test
    fun insertAndRetrieve() = runTest {
        val entity = CachedApiDataEntity("repo1", "details/owner/repo", """{"id":1}""", 1000L)
        dao.insertOrUpdate(entity)
        val result = dao.getCachedData("repo1", "details/owner/repo")
        assertNotNull(result)
        assertEquals("""{"id":1}""", result?.data)
    }

    @Test
    fun updateExisting() = runTest {
        dao.insertOrUpdate(CachedApiDataEntity("r1", "ep", "old", 1000L))
        dao.insertOrUpdate(CachedApiDataEntity("r1", "ep", "new", 2000L))
        val result = dao.getCachedData("r1", "ep")
        assertEquals("new", result?.data)
    }

    @Test
    fun deleteForRepo() = runTest {
        dao.insertOrUpdate(CachedApiDataEntity("r1", "ep1", "data1", 1000L))
        dao.insertOrUpdate(CachedApiDataEntity("r1", "ep2", "data2", 1000L))
        dao.deleteForRepo("r1")
        assertNull(dao.getCachedData("r1", "ep1"))
        assertNull(dao.getCachedData("r1", "ep2"))
    }
}
