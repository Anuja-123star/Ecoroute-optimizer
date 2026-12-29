package com.ecoroute;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class RouteController {
    public record Stop(double lat, double lng) {}
    public record Request(List<Stop> stops) {}
    public record Summary(List<Integer> order, double distanceKm, double minutes, double fuelLitres, double co2Kg) {}
    public record Response(Summary original, Summary optimised) {}

    private final RouteService service;

    public RouteController(RouteService service) { this.service = service; }

    @PostMapping("/optimise")
    public Response optimise(@RequestBody Request request) {
        List<Stop> stops = request.stops();
        if (stops == null || stops.size() < 2 || stops.size() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Send 2 to 50 stops");
        }
        return service.optimise(stops);
    }
}
