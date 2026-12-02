package ru.nto.team

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit



@Service
class RequestService(private val staffService: StaffService, private val passRepository: PassRequestRepository, private val clock: Clock) {
    @Transactional(readOnly = true)
    fun list(code: String, status: String?): List<RequestListDto> {
        val staff = staffService.findStaff(code)

        val requests = if (status == null) {
            passRepository.findAllByHostOrderByValidFromAscIdAsc(staff)
        } else {
            val requestStatus = RequestStatus.entries
                .find { it.name == status }
                ?: throw ApiException(400, "Invalid status")
            passRepository.findAllByHostAndStatusOrderByValidFromAscIdAsc(staff, requestStatus)
        }

        return requests.map { it.toListDto() }
    }
    @Transactional(readOnly = true)
    fun details(code: String, id: Long): RequestDetailsDto {
        val staff = staffService.findStaff(code)

        val request = passRepository.findByIdAndHost(id,staff)
            ?: throw ApiException(404, "Request not found")
        return request.toDetailsDto()
    }
    @Transactional
    fun create(code: String, body: CreateRequestBody): RequestDetailsDto {
        val staff = staffService.findStaff(code)

        val now = LocalDateTime.now(clock)
        val validatedCreate = RequestValidation.validateCreate(body, now)

        val isDuplicateValue: Boolean = passRepository.isDuplicate(requireNotNull(staff.id), validatedCreate.phone, validatedCreate.validFrom, validatedCreate.validTo)

        if (isDuplicateValue) {
            throw ApiException(409, "Duplicate request")
        }

        val timestamp = now.truncatedTo(ChronoUnit.SECONDS)

        val request = PassRequest(
            host = staff,
            fullName = validatedCreate.fullName,
            phone = validatedCreate.phone,
            status = RequestStatus.PENDING,
            organization = validatedCreate.organization,
            purpose = validatedCreate.purpose,
            comment = null,
            validFrom = validatedCreate.validFrom,
            validTo = validatedCreate.validTo,
            createdAt = timestamp,
            updatedAt = timestamp
        )
        val saved = passRepository.save(request)
        return  saved.toDetailsDto()
    }
    @Transactional
    fun cancel(code: String, id: Long): RequestDetailsDto {
        val staff = staffService.findStaff(code)
        val now = LocalDateTime.now(clock)
        val timestamp = now.truncatedTo(ChronoUnit.SECONDS)
        val pass = passRepository.findByIdAndHost(id,staff)
            ?: throw ApiException(404, "Request not found")

        if (pass.status != RequestStatus.PENDING) {
            throw ApiException(409, "Invalid status transition")
        }
        pass.status = RequestStatus.CANCELLED
        pass.updatedAt = timestamp
        val saved = passRepository.save(pass)
        return saved.toDetailsDto()
    }
    @Transactional
    fun decide(id: Long, body: DecisionBody): RequestDetailsDto {
        val now = LocalDateTime.now(clock)
        val timestamp = now.truncatedTo(ChronoUnit.SECONDS)
        val pass = passRepository.findById(id)
            .orElseThrow { ApiException(404, "Request not found") }

        val validatedDecisionBody = RequestValidation.validateDecision(body)

        if (pass.status != RequestStatus.PENDING) {
            throw ApiException(409, "Invalid status transition")
        }

        pass.status = validatedDecisionBody.status
        pass.comment = validatedDecisionBody.comment
        pass.updatedAt = timestamp
        val saved = passRepository.save(pass)
        return saved.toDetailsDto()
    }
}
