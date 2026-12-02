package ru.nto.team.validationPackage


import ru.nto.team.RequestStatus

data class ValidatedDecision(
    val status: RequestStatus,
    val comment: String? = null,
)