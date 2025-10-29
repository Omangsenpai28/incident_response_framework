package incident.incidentresponse.service;

import incident.incidentresponse.entity.*;
import incident.incidentresponse.event.IncidentCreatedEvent;
import incident.incidentresponse.repository.IncidentRepository;
import incident.incidentresponse.repository.PlaybookRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class IncidentService {

    @Autowired private IncidentRepository incidentRepo;
    @Autowired private PlaybookRepository playbookRepo;
    @Autowired private ThreatIntelService threatIntelService;
    @Autowired private ApplicationEventPublisher eventPublisher;

    // CREATE
    @Transactional
    public Incident createIncident(Incident incident) {
        incident.setReportedDate(LocalDateTime.now());

        // Simulate detection delay
        try { Thread.sleep(5000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        incident.setDetectedAt(LocalDateTime.now());
        incident.setStatus(IncidentStatus.REPORTED);
        incident.setPriority(determinePriority(incident.getType()));
        incident.setRiskScore(calculateRiskScore(incident));

        // Fetch threat intel
        if (incident.getSuspectIp() != null && !incident.getSuspectIp().isBlank()) {
            String intel = threatIntelService.fetchThreatIntel(incident.getSuspectIp());
            incident.setThreatIntel(intel);
        }

        Incident saved = incidentRepo.save(incident);
        eventPublisher.publishEvent(new IncidentCreatedEvent(saved));
        return saved;
    }

    // READ ALL
    public List<Incident> getAllIncidents() {
        return incidentRepo.findAll();
    }

    // READ ONE
    public Optional<Incident> getIncidentById(Long id) {
        return incidentRepo.findById(id);
    }

    // UPDATE (now accepts full Incident object)
    @Transactional
    public Incident updateIncident(Incident incident) {
        return incidentRepo.save(incident);
    }

    // DELETE
    @Transactional
    public void deleteIncident(Long id) {
        incidentRepo.deleteById(id);
    }

    // GET PLAYBOOK
    public String getPlaybook(IncidentType type) {
        return playbookRepo.findByType(type)
                .map(Playbook::getSteps)
                .orElse("No playbook available for " + type);
    }

    // Helper: Priority
    private Priority determinePriority(IncidentType type) {
        return switch (type) {
            case PHISHING, RANSOMWARE -> Priority.HIGH;
            case DATA_BREACH -> Priority.CRITICAL;
            default -> Priority.MEDIUM;
        };
    }

    // Helper: Risk Score
    private int calculateRiskScore(Incident incident) {
        int score = 50;
        if (incident.getType() == IncidentType.RANSOMWARE) score += 40;
        if (incident.getType() == IncidentType.DATA_BREACH) score += 30;
        if (incident.getSuspectIp() != null) score += 10;
        return Math.min(score, 100);
    }
}