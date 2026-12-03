package org.route.service;

import org.route.model.Coordinates;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;
import java.util.Map;


@Service
public class RoutingService {
    private final RestClient restClient;

    public RoutingService(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader(
                        "User-Agent",
                        "MyDeliveryApplication/1.0"
                )
                .build();
    }
    public double calculateDistance(Coordinates origin, Coordinates destination){
        String url = String.format(
                "https://router.project-osrm.org/route/v1/driving/%f,%f;%f,%f?overview=false",
                origin.getLon(),
                origin.getLat(),
                destination.getLon(),
                destination.getLat()
        );
//        HttpClient client = HttpClient.newHttpClient();
//        HttpRequest request = HttpRequest.newBuilder()
//                .uri(URI.create(url))
//                .GET()
//                .build();
//        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
//        ObjectMapper mapper = new ObjectMapper();
//        JsonNode root = mapper.readTree(response.body());
//        double distanceInMeters = root
//                .path("routes")
//                .get(0)
//                .path("distance")
//                .asDouble();
//        return distanceInMeters / 1000;

    Map<String, Object> response = restClient.get()
                .uri(URI.create(url))
                .header("Accept-Encoding", "identity")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});




        List<Map<String, Object>> routes = (List<Map<String, Object>>) response.get("routes");

        Map<String, Object> route = routes.getFirst();

        double distanceInMeters = ((Number) route.get("distance")).doubleValue();
        System.out.println("Route Distance: " + distanceInMeters/1000);
        return distanceInMeters / 1000;


    }

}
