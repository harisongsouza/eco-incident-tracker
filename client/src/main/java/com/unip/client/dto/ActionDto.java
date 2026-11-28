package com.unip.client.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ActionDto(
        Long id, Long incidentId, String description, Long responsibleId, String responsible,
        LocalDate deadline, String status, int cycle,
        String completionNote, LocalDateTime completedAt
) { }