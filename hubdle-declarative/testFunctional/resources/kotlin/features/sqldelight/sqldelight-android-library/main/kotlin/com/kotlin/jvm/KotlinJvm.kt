package com.kotlin.jvm

import app.cash.sqldelight.db.SqlDriver
import com.kotlin.jvm.db.Database

object KotlinJvm {

    fun database(driver: SqlDriver): Database = Database(driver)
}
