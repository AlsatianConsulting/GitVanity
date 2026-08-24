package dev.alsatianconsulting.gitvanity.util

object VersionComparator {
    fun isNewer(latest: String, current: String): Boolean {
        val latestParts = numericParts(latest) ?: return false
        val currentParts = numericParts(current) ?: return false
        val partCount = maxOf(latestParts.size, currentParts.size)

        for (index in 0 until partCount) {
            val latestPart = latestParts.getOrElse(index) { 0 }
            val currentPart = currentParts.getOrElse(index) { 0 }
            if (latestPart != currentPart) return latestPart > currentPart
        }

        return false
    }

    private fun numericParts(version: String): List<Int>? {
        val normalized = version.trim().removePrefix("v").substringBefore('-')
        if (normalized.isBlank()) return null
        return normalized.split('.').map { it.toIntOrNull() ?: return null }
    }
}
