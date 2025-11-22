package com.cerulian.cerulian.data.database

import app.cash.sqldelight.db.SqlDriver

/**
 * Expect/Actual pattern for platform-specific database driver creation
 * Each platform provides its own driver implementation
 */
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}
