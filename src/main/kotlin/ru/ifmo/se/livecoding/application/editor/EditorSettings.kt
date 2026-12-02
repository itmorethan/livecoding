package ru.ifmo.se.livecoding.application.editor

import java.time.Duration

interface EditorSettings {
    val maxDocumentLength: Int
    val historyTailSize: Int
    val maxResyncOperations: Int
    val idleTimeout: Duration
}
