package com.parasol;

import java.util.List;

public record ClaimRequest(
        String claimNumber,
        String category,
        String clientName,
        String clientEmail,
        String clientPhone,
        String policyNumber,
        String status,
        String dateOfEvent,
        String locationOfEvent,
        String summary,
        String estimatedAmount,
        String adjuster,
        List<String> images) {
}
