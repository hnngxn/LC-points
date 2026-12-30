package com.group3.learningcommonsproject.service;

import java.time.LocalDate;

/** Details needed to notify the submitter, the staff member and their supervisor about a saved point entry. */
public record PointEntrySubmitted(
        Long entryId,
        String submitterName,
        String submitterEmail,
        String supervisorName,
        String supervisorEmail,
        String staffName,
        String eventName,
        String eventType,
        int pointsApplied,
        LocalDate eventDate,
        LocalDate submittedDate,
        String comments,
        String staffEmail
) {
}