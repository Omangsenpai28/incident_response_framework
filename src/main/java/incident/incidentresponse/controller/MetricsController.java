package incident.incidentresponse.controller;

import incident.incidentresponse.entity.Incident;
import incident.incidentresponse.service.IncidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    @Autowired private IncidentService service;

    @GetMapping
    public Map<String, Double> get() {
        List<Incident> list = service.getAllIncidents();

        double mttd = avgSeconds(list, i -> i.getReportedDate() != null && i.getDetectedAt() != null
                ? Duration.between(i.getReportedDate(), i.getDetectedAt()).getSeconds()
                : 0);

        double mtta = avgSeconds(list, i -> i.getDetectedAt() != null && i.getAcknowledgedAt() != null
                ? Duration.between(i.getDetectedAt(), i.getAcknowledgedAt()).getSeconds()
                : 0);

        double mttr = avgSeconds(list, i -> i.getAcknowledgedAt() != null && i.getResolvedAt() != null
                ? Duration.between(i.getAcknowledgedAt(), i.getResolvedAt()).getSeconds()
                : 0);

        return Map.of("MTTD", mttd, "MTTA", mtta, "MTTR", mttr);
    }

    private double avgSeconds(List<Incident> list, java.util.function.ToLongFunction<Incident> mapper) {
        return list.stream()
                .mapToLong(mapper)
                .filter(d -> d > 0)
                .average()
                .orElse(0.0);
    }
}