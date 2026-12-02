package ru.ifmo.se.livecoding.domain.editor

sealed interface TextComponent {
    data class Retain(
        val count: Int,
    ) : TextComponent

    data class Insert(
        val text: String,
    ) : TextComponent

    data class Delete(
        val count: Int,
    ) : TextComponent
}
