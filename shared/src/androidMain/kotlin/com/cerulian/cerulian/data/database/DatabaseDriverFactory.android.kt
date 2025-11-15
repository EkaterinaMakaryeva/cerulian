package com.cerulian.cerulian.data.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.cerulian.cerulian.database.CerulianDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = CerulianDatabase.Schema,
            context = context,
            name = "cerulian.db"
        )
    }
}
