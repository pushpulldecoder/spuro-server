package sh.recompile.spuro.database.databaseFactory

import sh.recompile.spuro.application.AppConfig


data class DbConfig(
    val jdbcUrl: String,
    val username: String,
    val password: String,
) {
    constructor(appConfig: AppConfig) : this(
        jdbcUrl = appConfig.jdbcUrl,
        username = appConfig.postgresUser,
        password = appConfig.postgresPassword
    )
}
