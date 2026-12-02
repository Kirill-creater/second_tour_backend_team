package ru.nto.team.validationPackage

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

class ValidationException(val errors: Map<String, String>): RuntimeException("Validation failed")

@RestControllerAdvice
class ValidationExceptionHandler {
    @ExceptionHandler(ValidationException::class)
    fun handleValidation(exception: ValidationException): ResponseEntity<Map<String, Map<String, String>>> {
        return ResponseEntity.status(400).body(mapOf("errors" to exception.errors))
    }
}