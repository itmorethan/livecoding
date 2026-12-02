package ru.ifmo.se.livecoding.infrastructure.postgres.common

import java.sql.SQLException

data class PostgresError(
    val sqlState: String,
    val message: String,
)

fun Throwable.findPostgresError(): PostgresError? {
    var current: Throwable? = this
    while (current != null) {
        val sqlState = (current as? SQLException)?.sqlState
        if (sqlState != null) {
            return PostgresError(
                sqlState = sqlState,
                message =
                    current.message
                        .orEmpty()
                        .substringAfter("ERROR: ")
                        .substringBefore("\n")
                        .trim(),
            )
        }
        current = current.cause
    }
    return null
}
