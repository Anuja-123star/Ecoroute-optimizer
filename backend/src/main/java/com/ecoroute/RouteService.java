package com.ecoroute;

import com.ecoroute.RouteController.*;
import com.google.ortools.Loader;
import com.google.ortools.constraintsolver.*;
import com.google.protobuf.Duration;
import java.util.*;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;

@Service
public class RouteService {
    // Assumptions for the estimates: change them to suit the vehicle.
    private static final double KM_PER_LITRE = 12.0;
    private static final double KG_CO2_PER_LITRE = 2.68; // diesel
    private static final double SPEED_KMPH = 30.0;

    static { Loader.loadNativeLibraries(); }

    public Response optimise(List<Stop> stops) {
        int n = stops.size();
        long[][] metres = new long[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                metres[i][j] = haversine(stops.get(i), stops.get(j));

        // The first stop is the depot; the vehicle returns to it.
        List<Integer> original = new ArrayList<>(IntStream.range(0, n).boxed().toList());
        original.add(0);
        List<Integer> best = solve(metres);
        if (length(best, metres) > length(original, metres)) best = original;
        return new Response(summary(original, metres), summary(best, metres));
    }

    private List<Integer> solve(long[][] metres) {
        RoutingIndexManager manager = new RoutingIndexManager(metres.length, 1, 0);
        RoutingModel routing = new RoutingModel(manager);
        int callback = routing.registerTransitCallback(
            (from, to) -> metres[manager.indexToNode(from)][manager.indexToNode(to)]);
        routing.setArcCostEvaluatorOfAllVehicles(callback);

        RoutingSearchParameters params = main.defaultRoutingSearchParameters().toBuilder()
            .setFirstSolutionStrategy(FirstSolutionStrategy.Value.PATH_CHEAPEST_ARC)
            .setLocalSearchMetaheuristic(LocalSearchMetaheuristic.Value.GUIDED_LOCAL_SEARCH)
            .setTimeLimit(Duration.newBuilder().setSeconds(2).build())
            .build();

        Assignment solution = routing.solveWithParameters(params);
        if (solution == null) throw new IllegalStateException("No route found");

        List<Integer> order = new ArrayList<>();
        long index = routing.start(0);
        while (!routing.isEnd(index)) {
            order.add(manager.indexToNode(index));
            index = solution.value(routing.nextVar(index));
        }
        order.add(0);
        return order;
    }

    private long length(List<Integer> order, long[][] metres) {
        long total = 0;
        for (int i = 1; i < order.size(); i++) total += metres[order.get(i - 1)][order.get(i)];
        return total;
    }

    private Summary summary(List<Integer> order, long[][] metres) {
        double km = length(order, metres) / 1000.0;
        double litres = km / KM_PER_LITRE;
        return new Summary(order, km, km / SPEED_KMPH * 60, litres, litres * KG_CO2_PER_LITRE);
    }

    // Straight-line distance in metres between two points on Earth.
    private long haversine(Stop a, Stop b) {
        double dLat = Math.toRadians(b.lat() - a.lat());
        double dLng = Math.toRadians(b.lng() - a.lng());
        double h = Math.pow(Math.sin(dLat / 2), 2)
            + Math.cos(Math.toRadians(a.lat())) * Math.cos(Math.toRadians(b.lat()))
            * Math.pow(Math.sin(dLng / 2), 2);
        return Math.round(2 * 6_371_000 * Math.asin(Math.sqrt(h)));
    }
}
