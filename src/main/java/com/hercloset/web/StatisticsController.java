package com.hercloset.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import com.hercloset.model.Outfit;
import com.hercloset.service.ClosetStatistics;
import com.hercloset.service.OutfitStatistics;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class StatisticsController {

    private final ClosetStatistics closetStatistics;
    private final OutfitStatistics outfitStatistics;
    private final Gson gson;

    public StatisticsController(
            ClosetStatistics closetStatistics,
            OutfitStatistics outfitStatistics) {

        this.closetStatistics =
                Objects.requireNonNull(closetStatistics);

        this.outfitStatistics =
                Objects.requireNonNull(outfitStatistics);

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .create();
    }

    /**
     * Handles statistics HTTP requests.
     */
    public void handle(
            HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if (!method.equals("GET")) {

            exchange.getResponseHeaders().set(
                    "Allow",
                    "GET"
            );

            sendJson(
                    exchange,
                    405,
                    Map.of("error", "Method not allowed")
            );

            return;
        }

        switch (path) {

            case "/api/statistics",
                 "/api/statistics/" ->
                    sendJson(exchange, 200, getOverview());

            case "/api/statistics/closet" ->
                    sendJson(exchange, 200, getClosetStats());

            case "/api/statistics/outfits" ->
                    sendJson(exchange, 200, getOutfitStats());

            case "/api/statistics/colors" ->
                    sendJson(
                            exchange,
                            200,
                            closetStatistics.getColorDistribution()
                    );

            case "/api/statistics/categories" ->
                    sendJson(
                            exchange,
                            200,
                            closetStatistics.getCategoryDistribution()
                    );

            case "/api/statistics/brands" ->
                    sendJson(
                            exchange,
                            200,
                            closetStatistics.getBrandDistribution()
                    );

            case "/api/statistics/seasons" ->
                    sendJson(
                            exchange,
                            200,
                            closetStatistics.getSeasonDistribution()
                    );

            case "/api/statistics/occasions" ->
                    sendJson(
                            exchange,
                            200,
                            outfitStatistics.getOccasionDistribution()
                    );

            case "/api/statistics/top-items" ->
                    sendJson(
                            exchange,
                            200,
                            closetStatistics.getTopWornItems(5)
                    );

            case "/api/statistics/never-worn" ->
                    sendJson(
                            exchange,
                            200,
                            closetStatistics.getNeverWornItems()
                    );

            default -> sendJson(
                    exchange,
                    404,
                    Map.of("error", "Statistics endpoint not found")
            );
        }
    }

    /**
     * General dashboard statistics.
     */
    private Map<String, Object> getOverview() {

        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put(
                "totalItems",
                closetStatistics.getTotalItems()
        );

        stats.put(
                "totalValue",
                closetStatistics.getTotalValue()
        );

        stats.put(
                "averagePrice",
                closetStatistics.getAveragePrice()
        );

        stats.put(
                "usagePercentage",
                closetStatistics.getUsagePercentage()
        );

        stats.put(
                "neverWornItems",
                closetStatistics.getNeverWornCount()
        );

        stats.put(
                "neverWornValue",
                closetStatistics.getNeverWornValue()
        );

        stats.put(
                "totalWearCount",
                closetStatistics.getTotalWearCount()
        );

        stats.put(
                "costPerWear",
                closetStatistics.getGlobalCostPerWear()
                        .orElse(null)
        );

        stats.put(
                "totalOutfits",
                outfitStatistics.getTotalOutfits()
        );

        stats.put(
                "favoriteOutfits",
                outfitStatistics.getFavoriteCount()
        );

        stats.put(
                "favoritePercentage",
                outfitStatistics.getFavoritePercentage()
        );

        stats.put(
                "colors",
                closetStatistics.getColorDistribution()
        );

        stats.put(
                "categories",
                closetStatistics.getCategoryDistribution()
        );

        stats.put(
                "brands",
                closetStatistics.getBrandDistribution()
        );

        stats.put(
                "seasons",
                closetStatistics.getSeasonDistribution()
        );

        stats.put(
                "occasions",
                outfitStatistics.getOccasionDistribution()
        );

        return stats;
    }

    /**
     * Detailed clothing statistics.
     */
    private Map<String, Object> getClosetStats() {

        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put(
                "totalItems",
                closetStatistics.getTotalItems()
        );

        stats.put(
                "totalValue",
                closetStatistics.getTotalValue()
        );

        stats.put(
                "averagePrice",
                closetStatistics.getAveragePrice()
        );

        stats.put(
                "mostExpensiveItem",
                closetStatistics.getMostExpensiveItem()
                        .orElse(null)
        );

        stats.put(
                "cheapestItem",
                closetStatistics.getCheapestItem()
                        .orElse(null)
        );

        stats.put(
                "mostWornItem",
                closetStatistics.getMostWornItem()
                        .orElse(null)
        );

        stats.put(
                "leastWornItem",
                closetStatistics.getLeastWornItem()
                        .orElse(null)
        );

        stats.put(
                "neverWornCount",
                closetStatistics.getNeverWornCount()
        );

        stats.put(
                "neverWornValue",
                closetStatistics.getNeverWornValue()
        );

        stats.put(
                "usagePercentage",
                closetStatistics.getUsagePercentage()
        );

        stats.put(
                "totalWearCount",
                closetStatistics.getTotalWearCount()
        );

        stats.put(
                "globalCostPerWear",
                closetStatistics.getGlobalCostPerWear()
                        .orElse(null)
        );

        stats.put(
                "dominantColor",
                closetStatistics.getDominantColor()
                        .orElse(null)
        );

        stats.put(
                "dominantCategory",
                closetStatistics.getDominantCategory()
                        .orElse(null)
        );

        stats.put(
                "dominantBrand",
                closetStatistics.getDominantBrand()
                        .orElse(null)
        );

        stats.put(
                "topWornItems",
                closetStatistics.getTopWornItems(5)
        );

        return stats;
    }

    /**
     * Detailed outfit statistics.
     */
    private Map<String, Object> getOutfitStats() {

        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put(
                "totalOutfits",
                outfitStatistics.getTotalOutfits()
        );

        stats.put(
                "favoriteCount",
                outfitStatistics.getFavoriteCount()
        );

        stats.put(
                "favoritePercentage",
                outfitStatistics.getFavoritePercentage()
        );

        stats.put(
                "totalOutfitValue",
                outfitStatistics.getTotalOutfitValue()
        );

        stats.put(
                "averageOutfitPrice",
                outfitStatistics.getAverageOutfitPrice()
        );

        stats.put(
                "averageItemsPerOutfit",
                outfitStatistics.getAverageItemsPerOutfit()
        );

        stats.put(
                "mostExpensiveOutfit",
                outfitStatistics.getMostExpensiveOutfit()
                        .map(this::outfitSummary)
                        .orElse(null)
        );

        stats.put(
                "cheapestOutfit",
                outfitStatistics.getCheapestOutfit()
                        .map(this::outfitSummary)
                        .orElse(null)
        );

        stats.put(
                "largestOutfit",
                outfitStatistics.getLargestOutfit()
                        .map(this::outfitSummary)
                        .orElse(null)
        );

        stats.put(
                "smallestOutfit",
                outfitStatistics.getSmallestOutfit()
                        .map(this::outfitSummary)
                        .orElse(null)
        );

        stats.put(
                "dominantOccasion",
                outfitStatistics.getDominantOccasion()
                        .orElse(null)
        );

        stats.put(
                "distinctItemCount",
                outfitStatistics.getDistinctItemCount()
        );

        stats.put(
                "distinctItemsValue",
                outfitStatistics.getDistinctItemsValue()
        );

        stats.put(
                "mostUsedItem",
                outfitStatistics.getMostUsedItem()
                        .orElse(null)
        );

        stats.put(
                "dominantColor",
                outfitStatistics.getDominantColor()
                        .orElse(null)
        );

        stats.put(
                "colors",
                outfitStatistics.getColorDistribution()
        );

        stats.put(
                "categories",
                outfitStatistics.getCategoryDistribution()
        );

        stats.put(
                "occasions",
                outfitStatistics.getOccasionDistribution()
        );

        stats.put(
                "seasons",
                outfitStatistics.getSeasonDistribution()
        );

        stats.put(
                "recentOutfits",
                outfitStatistics.getRecentOutfits(5)
                        .stream()
                        .map(this::outfitSummary)
                        .toList()
        );

        stats.put(
                "topExpensiveOutfits",
                outfitStatistics.getTopExpensiveOutfits(5)
                        .stream()
                        .map(this::outfitSummary)
                        .toList()
        );

        return stats;
    }

    /**
     * Converts an outfit to a JSON-friendly summary.
     */
    private Map<String, Object> outfitSummary(
            Outfit outfit) {

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("id", outfit.getId());
        result.put("name", outfit.getName());
        result.put("occasion", outfit.getOccasion());
        result.put("favorite", outfit.isFavorite());
        result.put("totalPrice", outfit.getTotalPrice());
        result.put("itemCount", outfit.size());

        result.put(
                "createdAt",
                outfit.getCreatedAt().toString()
        );

        return result;
    }

    /**
     * Sends an HTTP JSON response.
     */
    private void sendJson(
            HttpExchange exchange,
            int status,
            Object data) throws IOException {

        byte[] response = gson.toJson(data)
                .getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
                "Cache-Control",
                "no-store"
        );

        exchange.getResponseHeaders().set(
                "X-Content-Type-Options",
                "nosniff"
        );

        exchange.sendResponseHeaders(
                status,
                response.length
        );

        try (OutputStream output =
                     exchange.getResponseBody()) {

            output.write(response);
        }
    }
}