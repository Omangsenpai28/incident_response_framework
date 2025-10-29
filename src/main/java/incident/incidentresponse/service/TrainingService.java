package incident.incidentresponse.service;

import incident.incidentresponse.entity.IncidentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TrainingService {

    @Autowired
    private IncidentService incidentService;

    public String getTrainingMaterial(IncidentType type) {
        return incidentService.getPlaybook(type);
    }

    public String getQuiz() {
        return """
            Q1: What is the first step in PHISHING response?
            A) Click the link
            B) Do NOT click links
            C) Pay the ransom

            Answer: B
            """;
    }
}