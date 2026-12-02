package ru.ifmo.se.livecoding.infrastructure.security.annotation

import ru.ifmo.se.livecoding.domain.person.PersonRole

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresRole(
    vararg val value: PersonRole,
)
