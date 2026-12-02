package ru.nto.team

fun PassRequest.toListDto(): RequestListDto {
    return RequestListDto(
        id = this.id,
        fullName = this.fullName,
        validFrom = this.validFrom,
        validTo = this.validTo,
        status = this.status,
    )
}

fun PassRequest.toDetailsDto(): RequestDetailsDto {
    return RequestDetailsDto(
        id = this.id,
        fullName = this.fullName,
        validFrom = this.validFrom,
        validTo = this.validTo,
        status = this.status,
        phone = this.phone,
        organization = this.organization,
        purpose = this.purpose,
        comment = this.comment,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}