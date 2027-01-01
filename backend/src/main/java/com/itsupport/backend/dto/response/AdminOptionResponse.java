package com.itsupport.backend.dto.response;

public record AdminOptionResponse(

        Long id,

        String employeeId,

        String fullName,

        Long departmentId,

        String departmentName

) {
}