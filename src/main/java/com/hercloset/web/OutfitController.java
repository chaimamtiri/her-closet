package com.hercloset.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

import com.hercloset.model.ClothingItem;
import com.hercloset.model.Closet;
import com.hercloset.model.Occasion;
import com.hercloset.model.Outfit;
import com.hercloset.service.OutfitManager;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class OutfitController {

    private static final String BASE_PATH = "/api/outfits";

    private final OutfitManager outfitManager;
    private final Closet closet;
    private final Gson gson;

    public OutfitController(
            OutfitManager outfitManager,
            Closet closet) {

        this.outfitManager = Objects.requireNonNull(
                outfitManager
        );

        this.closet = Objects.requireNonNull(closet);

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .setStrictness(Strictness.STRICT)
                .create();
    }

    /**
     * Handles HTTP requests related to outfits.
     */
    public synchronized void handle(
            HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {

            if (!method.equals("GET")) {

                String origin = exchange.getRequestHeaders()
                        .getFirst("Origin");

                String host = exchange.getRequestHeaders()
                        .getFirst("Host");

                if (origin != null
                        && !origin.equals("http://" + host)) {

                    sendError(exchange, 403, "Invalid origin");
                    return;
                }
            }

            if (path.equals(BASE_PATH)
                    || path.equals(BASE_PATH + "/")) {

                switch (method) {

                    case "GET" -> getAllOutfits(exchange);

                    case "POST" -> createOutfit(exchange);

                    default -> methodNotAllowed(
                            exchange,
                            "GET, POST"
                    );
                }

                return;
            }

            if (path.equals(BASE_PATH + "/favorites")) {

                if (method.equals("GET")) {
                    getFavorites(exchange);
                } else {
                    methodNotAllowed(exchange, "GET");
                }

                return;
            }

            if (path.equals(BASE_PATH + "/occasions")) {

                if (method.equals("GET")) {
                    getOccasions(exchange);
                } else {
                    methodNotAllowed(exchange, "GET");
                }

                return;
            }

            if (!path.startsWith(BASE_PATH + "/")) {
                sendError(exchange, 404, "Route not found");
                return;
            }

            String remainingPath =
                    path.substring(BASE_PATH.length() + 1);

            String[] parts = remainingPath.split("/", -1);

            if (parts.length > 2
                    || (parts.length == 2
                    && !parts[1].equals("favorite"))) {

                sendError(exchange, 404, "Route not found");
                return;
            }

            UUID id = UUID.fromString(parts[0]);

            if (parts.length == 2) {

                if (method.equals("POST")) {

                    toggleFavorite(exchange, id);

                } else {

                    methodNotAllowed(exchange, "POST");
                }

                return;
            }

            switch (method) {

                case "GET" -> getOutfitById(exchange, id);

                case "DELETE" -> deleteOutfit(exchange, id);

                default -> methodNotAllowed(
                        exchange,
                        "GET, DELETE"
                );
            }

        } catch (JsonParseException e) {

            sendError(exchange, 400, "Invalid JSON");

        } catch (IllegalArgumentException e) {

            sendError(
                    exchange,
                    400,
                    "Invalid outfit data or identifier"
            );
        }
    }

    /**
     * GET /api/outfits
     */
    private void getAllOutfits(
            HttpExchange exchange) throws IOException {

        List<Map<String, Object>> outfits =
                outfitManager.getAllOutfits()
                        .stream()
                        .map(this::toResponse)
                        .toList();

        sendJson(exchange, 200, outfits);
    }

    /**
     * GET /api/outfits/{id}
     */
    private void getOutfitById(
            HttpExchange exchange,
            UUID id) throws IOException {

        Outfit outfit = outfitManager.findById(id)
                .orElse(null);

        if (outfit == null) {

            sendError(
                    exchange,
                    404,
                    "Outfit not found"
            );

            return;
        }

        sendJson(exchange, 200, toResponse(outfit));
    }

    /**
     * POST /api/outfits
     */
    private void createOutfit(
            HttpExchange exchange) throws IOException {

        if (!isJsonRequest(exchange)) {

            sendError(
                    exchange,
                    415,
                    "Content-Type must be application/json"
            );

            return;
        }

        byte[] bytes = exchange.getRequestBody()
                .readNBytes(65537);

        if (bytes.length > 65536) {

            sendError(exchange, 413, "Request too large");
            return;
        }

        String body = new String(
                bytes,
                StandardCharsets.UTF_8
        );

        OutfitRequest request = gson.fromJson(
                body,
                OutfitRequest.class
        );

        if (request == null
                || request.name() == null
                || request.name().isBlank()
                || request.occasion() == null
                || request.itemIds() == null
                || request.itemIds().isEmpty()
                || request.itemIds().stream()
                        .anyMatch(Objects::isNull)) {

            sendError(
                    exchange,
                    400,
                    "Missing outfit information"
            );

            return;
        }

        Outfit outfit = new Outfit(
                request.name(),
                request.occasion()
        );

        for (UUID itemId : request.itemIds()) {

            ClothingItem item = closet.findById(itemId)
                    .orElse(null);

            if (item == null) {

                sendError(
                        exchange,
                        404,
                        "Clothing item not found: " + itemId
                );

                return;
            }

            if (!outfit.addItem(item)) {

                sendError(
                        exchange,
                        400,
                        "Duplicate clothing item"
                );

                return;
            }
        }

        try {

            boolean added = outfitManager.addOutfit(outfit);

            if (!added) {

                sendError(
                        exchange,
                        409,
                        "Outfit already exists"
                );

                return;
            }

        } catch (IllegalArgumentException e) {

            sendError(exchange, 400, e.getMessage());

            return;
        }

        exchange.getResponseHeaders().set(
                "Location",
                BASE_PATH + "/" + outfit.getId()
        );

        sendJson(exchange, 201, toResponse(outfit));
    }

    /**
     * DELETE /api/outfits/{id}
     */
    private void deleteOutfit(
            HttpExchange exchange,
            UUID id) throws IOException {

        boolean removed =
                outfitManager.removeOutfit(id);

        if (!removed) {

            sendError(
                    exchange,
                    404,
                    "Outfit not found"
            );

            return;
        }

        sendJson(
                exchange,
                200,
                Map.of(
                        "message",
                        "Outfit deleted successfully",
                        "id",
                        id
                )
        );
    }

    /**
     * GET /api/outfits/favorites
     */
    private void getFavorites(
            HttpExchange exchange) throws IOException {

        List<Map<String, Object>> favorites =
                outfitManager.getFavorites()
                        .stream()
                        .map(this::toResponse)
                        .toList();

        sendJson(exchange, 200, favorites);
    }

    /**
     * POST /api/outfits/{id}/favorite
     */
    private void toggleFavorite(
            HttpExchange exchange,
            UUID id) throws IOException {

        if (!isJsonRequest(exchange)) {

            sendError(
                    exchange,
                    415,
                    "Content-Type must be application/json"
            );

            return;
        }

        boolean changed =
                outfitManager.toggleFavorite(id);

        if (!changed) {

            sendError(
                    exchange,
                    404,
                    "Outfit not found"
            );

            return;
        }

        Outfit outfit = outfitManager.findById(id)
                .orElseThrow();

        sendJson(
                exchange,
                200,
                Map.of(
                        "id", outfit.getId(),
                        "favorite", outfit.isFavorite()
                )
        );
    }

    /**
     * GET /api/outfits/occasions
     */
    private void getOccasions(
            HttpExchange exchange) throws IOException {

        List<Map<String, String>> occasions =
                Arrays.stream(Occasion.values())
                        .map(occasion -> Map.of(
                                "value", occasion.name(),
                                "label", occasion.getLabel()
                        ))
                        .toList();

        sendJson(exchange, 200, occasions);
    }

    /**
     * Converts an outfit into a JSON-friendly response.
     */
    private Map<String, Object> toResponse(Outfit outfit) {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("id", outfit.getId());

        response.put("name", outfit.getName());

        response.put("occasion", outfit.getOccasion());

        response.put(
                "occasionLabel",
                outfit.getOccasion().getLabel()
        );

        response.put("favorite", outfit.isFavorite());

        response.put(
                "createdAt",
                outfit.getCreatedAt().toString()
        );

        response.put("totalPrice", outfit.getTotalPrice());

        response.put("itemCount", outfit.size());

        response.put("items", outfit.getItems());

        return response;
    }

    private boolean isJsonRequest(HttpExchange exchange) {

        String contentType = exchange.getRequestHeaders()
                .getFirst("Content-Type");

        return contentType != null
                && contentType.split(";")[0]
                .trim()
                .equalsIgnoreCase("application/json");
    }

    private void methodNotAllowed(
            HttpExchange exchange,
            String allowed) throws IOException {

        exchange.getResponseHeaders()
                .set("Allow", allowed);

        sendError(
                exchange,
                405,
                "Method not allowed"
        );
    }

    private void sendError(
            HttpExchange exchange,
            int status,
            String message) throws IOException {

        sendJson(
                exchange,
                status,
                Map.of("error", message)
        );
    }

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

    /**
     * Represents an outfit creation request.
     */
    private record OutfitRequest(
            String name,
            Occasion occasion,
            List<UUID> itemIds
    ) {
    }
}