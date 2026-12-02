package ru.nto.team


import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Service
class StaffService(private val staffRepository: StaffRepository) {

    fun profile(code: String): ProfileDto {
        val staff = findStaff(code)
        return ProfileDto(name = staff.fullName)
    }

    fun findStaff(code: String): Staff {
        return staffRepository.findByCode(code)
            ?: throw ApiException(401, "Unauthorized")
    }
}