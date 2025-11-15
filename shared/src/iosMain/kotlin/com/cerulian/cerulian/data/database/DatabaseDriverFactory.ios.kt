package com.cerulian.cerulian.data.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.cerulian.cerulian.database.CerulianDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(
            schema = CerulianDatabase.Schema,
            name = "cerulian.db"
        )
    }
}
