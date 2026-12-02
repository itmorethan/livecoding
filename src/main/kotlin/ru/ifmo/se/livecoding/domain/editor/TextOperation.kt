package ru.ifmo.se.livecoding.domain.editor

import ru.ifmo.se.livecoding.domain.editor.TextComponent.Delete
import ru.ifmo.se.livecoding.domain.editor.TextComponent.Insert
import ru.ifmo.se.livecoding.domain.editor.TextComponent.Retain

class TextOperation private constructor(
    val components: List<TextComponent>,
    val baseLength: Int,
    val targetLength: Int,
) {
    val isNoop: Boolean
        get() = components.all { it is Retain }

    fun apply(document: String): String {
        if (document.length != baseLength) {
            throw InvalidOperationException("Operation length $baseLength does not match document length ${document.length}.")
        }

        val result = StringBuilder(targetLength)
        var index = 0
        for (component in components) {
            when (component) {
                is Retain -> {
                    result.append(document, index, index + component.count)
                    index += component.count
                }

                is Insert -> {
                    result.append(component.text)
                }

                is Delete -> {
                    index += component.count
                }
            }
        }
        return result.toString()
    }

    fun compose(other: TextOperation): TextOperation {
        if (targetLength != other.baseLength) {
            throw InvalidOperationException("The base length of the second operation has to be the target length of the first.")
        }

        val builder = Builder()
        val first = Cursor(components)
        val second = Cursor(other.components)

        while (first.current != null || second.current != null) {
            val a = first.current
            val b = second.current

            if (a is Delete) {
                builder.delete(a.count)
                first.next()
                continue
            }
            if (b is Insert) {
                builder.insert(b.text)
                second.next()
                continue
            }
            if (a == null) {
                throw InvalidOperationException("Cannot compose operations: the first operation is too short.")
            }
            if (b == null) {
                throw InvalidOperationException("Cannot compose operations: the first operation is too long.")
            }

            val length = minOf(a.length, b.length)
            when {
                a is Retain && b is Retain -> builder.retain(length)
                a is Insert && b is Retain -> builder.insert(a.text.substring(0, length))
                a is Retain && b is Delete -> builder.delete(length)
                a is Insert && b is Delete -> Unit
            }
            first.consume(length)
            second.consume(length)
        }

        return builder.build()
    }

    fun transformIndex(index: Int): Int {
        var remaining = index
        var newIndex = index
        for (component in components) {
            when (component) {
                is Retain -> {
                    remaining -= component.count
                }

                is Insert -> {
                    newIndex += component.text.length
                }

                is Delete -> {
                    newIndex -= minOf(remaining, component.count)
                    remaining -= component.count
                }
            }
            if (remaining < 0) {
                break
            }
        }
        return newIndex
    }

    fun toWire(): List<Any> =
        components.map {
            when (it) {
                is Retain -> it.count
                is Insert -> it.text
                is Delete -> -it.count
            }
        }

    override fun equals(other: Any?): Boolean = other is TextOperation && components == other.components

    override fun hashCode(): Int = components.hashCode()

    override fun toString(): String = toWire().toString()

    class Builder {
        private val components = mutableListOf<TextComponent>()
        private var baseLength = 0L
        private var targetLength = 0L

        fun retain(count: Int): Builder {
            require(count >= 0) { "Retain count must be non-negative." }
            if (count == 0) {
                return this
            }
            baseLength += count
            targetLength += count
            val last = components.lastOrNull()
            if (last is Retain) {
                components[components.lastIndex] = Retain(last.count + count)
            } else {
                components.add(Retain(count))
            }
            return this
        }

        fun insert(text: String): Builder {
            if (text.isEmpty()) {
                return this
            }
            targetLength += text.length
            val last = components.lastOrNull()
            val beforeLast = components.getOrNull(components.lastIndex - 1)
            when {
                last is Insert -> {
                    components[components.lastIndex] = Insert(last.text + text)
                }

                last is Delete && beforeLast is Insert -> {
                    components[components.lastIndex - 1] = Insert(beforeLast.text + text)
                }

                last is Delete -> {
                    components.add(components.lastIndex, Insert(text))
                }

                else -> {
                    components.add(Insert(text))
                }
            }
            return this
        }

        fun delete(count: Int): Builder {
            require(count >= 0) { "Delete count must be non-negative." }
            if (count == 0) {
                return this
            }
            baseLength += count
            val last = components.lastOrNull()
            if (last is Delete) {
                components[components.lastIndex] = Delete(last.count + count)
            } else {
                components.add(Delete(count))
            }
            return this
        }

        fun build(): TextOperation {
            if (baseLength > Int.MAX_VALUE || targetLength > Int.MAX_VALUE) {
                throw InvalidOperationException("Operation is too long.")
            }
            return TextOperation(components.toList(), baseLength.toInt(), targetLength.toInt())
        }
    }

    private class Cursor(
        private val components: List<TextComponent>,
    ) {
        private var index = 0
        var current: TextComponent? = components.firstOrNull()
            private set

        fun next() {
            index++
            current = components.getOrNull(index)
        }

        fun consume(length: Int) {
            val component = current ?: return
            if (component.length == length) {
                next()
                return
            }
            current =
                when (component) {
                    is Retain -> Retain(component.count - length)
                    is Insert -> Insert(component.text.substring(length))
                    is Delete -> Delete(component.count - length)
                }
        }
    }

    companion object {
        private val TextComponent.length: Int
            get() =
                when (this) {
                    is Retain -> count
                    is Insert -> text.length
                    is Delete -> count
                }

        fun builder(): Builder = Builder()

        fun fromWire(values: List<Any?>): TextOperation {
            val builder = Builder()
            for (value in values) {
                when (value) {
                    is String -> {
                        if (value.isEmpty()) {
                            throw InvalidOperationException("An inserted string must not be empty.")
                        }
                        builder.insert(value)
                    }

                    is Int, is Long, is Short -> {
                        val count = (value as Number).toLong()
                        if (count == 0L || count > Int.MAX_VALUE || count < -Int.MAX_VALUE) {
                            throw InvalidOperationException("A retained or deleted count must be a non-zero 32-bit integer.")
                        }
                        if (count > 0) {
                            builder.retain(count.toInt())
                        } else {
                            builder.delete((-count).toInt())
                        }
                    }

                    else -> {
                        throw InvalidOperationException("An operation may contain only integers and strings.")
                    }
                }
            }
            return builder.build()
        }

        fun transform(
            a: TextOperation,
            b: TextOperation,
        ): Pair<TextOperation, TextOperation> {
            if (a.baseLength != b.baseLength) {
                throw InvalidOperationException("Both operations have to have the same base length.")
            }

            val aPrime = Builder()
            val bPrime = Builder()
            val first = Cursor(a.components)
            val second = Cursor(b.components)

            while (first.current != null || second.current != null) {
                val x = first.current
                val y = second.current

                if (x is Insert) {
                    aPrime.insert(x.text)
                    bPrime.retain(x.text.length)
                    first.next()
                    continue
                }
                if (y is Insert) {
                    aPrime.retain(y.text.length)
                    bPrime.insert(y.text)
                    second.next()
                    continue
                }
                if (x == null || y == null) {
                    throw InvalidOperationException("Cannot transform operations: the lengths do not match.")
                }

                val length = minOf(x.length, y.length)
                when {
                    x is Retain && y is Retain -> {
                        aPrime.retain(length)
                        bPrime.retain(length)
                    }

                    x is Delete && y is Retain -> {
                        aPrime.delete(length)
                    }

                    x is Retain && y is Delete -> {
                        bPrime.delete(length)
                    }

                    x is Delete && y is Delete -> {
                        Unit
                    }
                }
                first.consume(length)
                second.consume(length)
            }

            return aPrime.build() to bPrime.build()
        }
    }
}
