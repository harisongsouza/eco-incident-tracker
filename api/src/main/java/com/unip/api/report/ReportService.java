package com.unip.api.report;

import com.unip.api.incident.IncidentRepository;
import com.unip.api.incident.IncidentStatus;
import com.unip.api.incident.IncidentType;
import com.unip.api.report.dto.SummaryResponse;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ReportService {

    private final IncidentRepository incidents;

    public ReportService(IncidentRepository incidents) {
        this.incidents = incidents;
    }

    public SummaryResponse summary() {
        Map<String, Long> byStatus = zeroed(IncidentStatus.values());
        incidents.countByStatus().forEach(r -> byStatus.put(((IncidentStatus) r[0]).name(), (Long) r[1]));

        Map<String, Long> byType = zeroed(IncidentType.values());
        incidents.countByType().forEach(r -> byType.put(((IncidentType) r[0]).name(), (Long) r[1]));

        Map<String, Long> bySector = new LinkedHashMap<>();
        incidents.countBySector().forEach(r -> bySector.put((String) r[0], (Long) r[1]));

        long total = byStatus.values().stream().mapToLong(Long::longValue).sum();
        return new SummaryResponse(total, byStatus, byType, bySector);
    }

    private Map<String, Long> zeroed(Enum<?>[] values) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Enum<?> v : values) map.put(v.name(), 0L);
        return map;
    }
}