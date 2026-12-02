package ru.nto.team.validationPackage

import java.time.LocalDateTime

data class ValidatedCreateRequest (
    val fullName: String,
    val phone: String,
    val organization: String? = null,
    val purpose: String,
    val validFrom: LocalDateTime,
    val validTo: LocalDateTime,
)