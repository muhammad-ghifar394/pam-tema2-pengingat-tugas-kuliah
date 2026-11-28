package com.example.pengingattugaskuliah.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(TugasDatabase.Schema, "pengingat_tugas.db")
    }
}