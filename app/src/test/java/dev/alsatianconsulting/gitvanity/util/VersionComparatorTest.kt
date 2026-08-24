package dev.alsatianconsulting.gitvanity.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {
    @Test
    fun newerPatchVersionIsDetected() {
        assertTrue(VersionComparator.isNewer("v1.0.1", "1.0"))
    }

    @Test
    fun equalVersionsAreNotNewer() {
        assertFalse(VersionComparator.isNewer("v1.0.1", "1.0.1"))
    }

    @Test
    fun missingVersionPartsAreTreatedAsZero() {
        assertFalse(VersionComparator.isNewer("1.0", "1.0.0"))
        assertTrue(VersionComparator.isNewer("1.1", "1.0.9"))
    }

    @Test
    fun malformedLatestVersionIsNotReportedAsAnUpdate() {
        assertFalse(VersionComparator.isNewer("latest", "1.0.1"))
    }
}
