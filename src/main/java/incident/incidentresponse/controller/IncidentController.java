package incident.incidentresponse.controller;

import incident.incidentresponse.entity.Incident;
import incident.incidentresponse.entity.IncidentStatus;
import incident.incidentresponse.service.IncidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/incidents")
@CrossOrigin(origins = "*") // Allow frontend
public class IncidentController {

    @Autowired
    private IncidentService service;

    // GET all incidents
    @GetMapping
    public List<Incident> getAll() {
        return service.getAllIncidents();
    }

    // GET one incident
    @GetMapping("/{id}")
    public Incident getById(@PathVariable Long id) {
        return service.getIncidentById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found"));
    }

    // CREATE new incident
    @PostMapping
    public Incident create(@RequestBody Incident incident) {
        return service.createIncident(incident);
    }

    // UPDATE incident (status, assignedTo, etc.)
    @PutMapping("/{id}")
    public Incident updateIncident(@PathVariable Long id, @RequestBody Map<String, String> updates) {
        Incident incident = service.getIncidentById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        // Update status
        if (updates.containsKey("status")) {
            String statusStr = updates.get("status");
            try {
                IncidentStatus status = IncidentStatus.valueOf(statusStr);
                incident.setStatus(status);

                // Auto-set timestamps
                if ("IN_PROGRESS".equals(statusStr) && incident.getAcknowledgedAt() == null) {
                    incident.setAcknowledgedAt(LocalDateTime.now());
                }
                if ("RESOLVED".equals(statusStr) && incident.getResolvedAt() == null) {
                    incident.setResolvedAt(LocalDateTime.now());
                }
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + statusStr);
            }
        }

        // Update assignedTo
        if (updates.containsKey("assignedTo")) {
            incident.setAssignedTo(updates.get("assignedTo"));
        }

        // Always update updatedDate
        incident.setUpdatedDate(LocalDateTime.now());

        return service.updateIncident(incident);
    }

    // DELETE incident
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteIncident(id);
    }

    // GET playbook for incident type
    @GetMapping("/{id}/playbook")
    public String getPlaybook(@PathVariable Long id) {
        Incident incident = getById(id);
        return service.getPlaybook(incident.getType());
    }
}