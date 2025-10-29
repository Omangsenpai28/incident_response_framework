package incident.incidentresponse.event;

import incident.incidentresponse.entity.Incident;
import org.springframework.context.ApplicationEvent;

public class IncidentCreatedEvent extends ApplicationEvent {
    private final Incident incident;

    public IncidentCreatedEvent(Incident incident) {
        super(incident);
        this.incident = incident;
    }

    public Incident getIncident() {
        return incident;
    }
}