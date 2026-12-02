package ru.nto.team

import org.springframework.web.bind.annotation.*
import org.springframework.http.HttpStatus
import ru.nto.team.validationArgument.ValidCode


@RestController
@RequestMapping("/api/{code}/requests")
class RequestController(private val service: RequestService) {
    @GetMapping fun list(@ValidCode @PathVariable code: String, @RequestParam(required = false) status: String?) = service.list(code, status)
    @GetMapping("/{id}") fun details(@ValidCode @PathVariable code: String, @PathVariable id: Long) = service.details(code, id)
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    fun create(@ValidCode @PathVariable code: String, @RequestBody body: CreateRequestBody) = service.create(code, body)
    @PostMapping("/{id}/cancel")
    fun cancel(@ValidCode @PathVariable code: String, @PathVariable id: Long) = service.cancel(code, id)
}
