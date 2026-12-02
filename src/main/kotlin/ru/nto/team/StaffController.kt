package ru.nto.team

import org.springframework.web.bind.annotation.*
import ru.nto.team.validationArgument.ValidCode


@RestController
class StaffController(private val service: StaffService) {
    @GetMapping("/api/{code}/auth")
    fun profile(@ValidCode @PathVariable code: String) = service.profile(code)

}
