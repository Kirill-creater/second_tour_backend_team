package ru.nto.team.validationArgument

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext

class CodeValidator : ConstraintValidator<ValidCode, String> {
    private val regex = Regex("[A-Za-z0-9]{4}")
    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean {
        if (value == null) {
            return false
        }
        return regex.matches(value)
    }
}