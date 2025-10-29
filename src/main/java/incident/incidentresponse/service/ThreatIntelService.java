package incident.incidentresponse.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ThreatIntelService {

    @Value("${otx.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String fetchThreatIntel(String ip) {
        String url = "https://otx.alienvault.com/api/v1/indicators/IPv4/" + ip + "/general";
        try {
            String response = restTemplate.getForObject(url, String.class);
            return response != null ? response : "{}";
        } catch (Exception e) {
            return "{\"error\": \"OTX API failed: " + e.getMessage() + "\"}";
        }
    }
}