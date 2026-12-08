package com.academicerp.dto;

// One row in the admin's student list.
public record StudentSummaryResponse(
        Long id,
        String rollNumber,
        String name,
        String email,
        long selectedCount,
        String status      // "COMPLETE" if count is within min..max, else "INCOMPLETE"
) {
}
