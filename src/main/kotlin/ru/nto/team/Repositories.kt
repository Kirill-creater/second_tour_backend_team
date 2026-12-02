package ru.nto.team

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime


interface StaffRepository: JpaRepository<Staff, Long> {
    fun findByCode(code: String): Staff?
}
interface PassRequestRepository: JpaRepository<PassRequest, Long> {
    fun findAllByHostOrderByValidFromAscIdAsc(host: Staff): List<PassRequest>
    fun findAllByHostAndStatusOrderByValidFromAscIdAsc(host: Staff, status: RequestStatus): List<PassRequest>
    fun findByIdAndHost(id:Long, host: Staff): PassRequest?

    @Query(
        value = """
            SELECT EXISTS (
                SELECT id
                FROM pass_request p
                WHERE p.host_id = :hostId
                  AND p.phone = :phone
                  AND p.status IN ('PENDING', 'APPROVED')
                  AND p.valid_from < :newTo
                  AND p.valid_to > :newFrom
            )
        """,
        nativeQuery = true
    )
    fun isDuplicate(@Param("hostId") hostId: Long, @Param("phone") phone: String, @Param("newFrom") newFrom: LocalDateTime, @Param("newTo") newTo: LocalDateTime): Boolean
}