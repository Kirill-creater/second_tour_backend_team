package ru.nto.team

import ru.nto.team.validationPackage.ValidatedDecision
import ru.nto.team.validationPackage.ValidatedCreateRequest
import ru.nto.team.validationPackage.ValidationException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle


object RequestValidation {
    private val dateFormatter = DateTimeFormatter
        .ofPattern("uuuu-MM-dd'T'HH:mm:ss")
        .withResolverStyle(ResolverStyle.STRICT)
    private val phoneRegex = Regex("\\+7[0-9]{10}")
    private val dateRegex = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}")
    private fun parseDate(value: String?): LocalDateTime? {
        if (value == null || !dateRegex.matches(value)) {
            return null
        }

        return try {
            LocalDateTime.parse(value, dateFormatter)
        } catch (e: DateTimeParseException) {
            null
        }
    }

    fun validateCreate(body: CreateRequestBody, now : LocalDateTime): ValidatedCreateRequest {
        val fullName = body.fullName?.trim()
        val phone = body.phone?.trim()
        val organization = body.organization?.trim()
            ?.takeIf { it.isNotEmpty() }
        val purpose = body.purpose?.trim()
        val validFrom = body.validFrom?.trim()
        val validTo = body.validTo?.trim()

        val errors = mutableMapOf<String, String>()

        if (fullName == null || fullName.length !in 5..150) {
            errors["fullName"] = "Invalid full name"
        }

        if (phone == null || !phoneRegex.matches(phone)) {
            errors["phone"] = "Invalid phone"
        }
        if (organization != null && organization.length > 150) {
            errors["organization"] = "Invalid organization"
        }

        if (purpose == null || purpose.length !in 5..200) {
            errors["purpose"] = "Invalid purpose"
        }

        val parsedFrom = parseDate(validFrom)
        val parsedTo = parseDate(validTo)
        if (parsedFrom == null) {
            errors["validFrom"] = "Invalid start date"
        }
        if (parsedTo == null) {
            errors["validTo"] = "Invalid end date"
        }

        if (parsedFrom != null && parsedFrom.isBefore(now)) {
            errors["validFrom"] = "Start date is in the past"
        }

        if (parsedFrom != null && parsedTo != null) {
            if (!parsedTo.isAfter(parsedFrom)) {
                errors["validTo"] = "End date must be after start date"
            } else if (!parsedFrom.toLocalDate().isEqual(parsedTo.toLocalDate())) {
                errors["validTo"] = "Dates must be on the same day"
            }
        }
        if (errors.isNotEmpty()) {
            throw ValidationException(errors)
        }
        return ValidatedCreateRequest(
            fullName = requireNotNull(fullName),
            phone = requireNotNull(phone),
            organization = organization,
            purpose = requireNotNull(purpose),
            validFrom = requireNotNull(parsedFrom),
            validTo = requireNotNull(parsedTo)
        )
    }

    fun validateDecision(body: DecisionBody): ValidatedDecision {
        val status  = body.status?.trim()
        var comment = body.comment?.trim()

        val errors = mutableMapOf<String, String>()

        val validatedStatus = when(status) {
            "APPROVED" -> RequestStatus.APPROVED
            "REJECTED" -> RequestStatus.REJECTED
            else -> null
        }
        if (validatedStatus == null) {
            errors["status"] = "Invalid status"
        }
        if (validatedStatus == RequestStatus.REJECTED) {
            if (comment == null || comment.length !in 1..500) {
                errors["comment"] = "Invalid comment"
            }
        } else {
            comment = null
        }

        if (errors.isNotEmpty()) {
            throw ValidationException(errors)
        }

        return ValidatedDecision(status = requireNotNull(validatedStatus), comment = comment)
    }
}
