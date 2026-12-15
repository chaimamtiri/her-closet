package com.hercloset.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

import com.hercloset.exception.StorageException;
import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Closet;
import com.hercloset.model.Color;
import com.hercloset.model.Season;
import com.hercloset.repository.ClosetRepository;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class ClosetController {

    private static final String BASE_PATH = "/api/closet";

    private final Closet closet;
    private final ClosetRepository repository;
    private final Gson gson;

    public ClosetController(
            Closet closet,
            ClosetRepository repository) {

        this.closet = Objects.requireNonNull(closet);

        this.repository = Objects.requireNonNull(repository);

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .setStrictness(Strictness.STRICT)
                .create();
    }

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

                    case "GET" -> getAllItems(exchange);

                    case "POST" -> addItem(exchange);

                    default -> methodNotAllowed(
                            exchange,
                            "GET, POST"
                    );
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
                    && !parts[1].equals("wear"))) {

                sendError(exchange, 404, "Route not found");
                return;
            }

            UUID id = UUID.fromString(parts[0]);

            if (parts.length == 2) {

                if (method.equals("POST")) {
                    wearItem(exchange, id);
                } else {
                    methodNotAllowed(exchange, "POST");
                }

                return;
            }

            switch (method) {

                case "GET" -> getItemById(exchange, id);

                case "DELETE" -> removeItem(exchange, id);

                default -> methodNotAllowed(
                        exchange,
                        "GET, DELETE"
                );
            }

        } catch (JsonParseException
                 | IllegalArgumentException e) {

            sendError(
                    exchange,
                    400,
                    "Invalid clothing data or identifier"
            );

        } catch (StorageException e) {

            sendError(
                    exchange,
                    500,
                    "Unable to save wardrobe"
            );
        }
    }

    /**
     * GET /api/closet
     */
    private void getAllItems(
            HttpExchange exchange) throws IOException {

        sendJson(exchange, 200, closet.getAllItems());
    }

    /**
     * GET /api/closet/{id}
     */
    private void getItemById(
            HttpExchange exchange,
            UUID id) throws IOException {

        ClothingItem item = closet.findById(id)
                .orElse(null);

        if (item == null) {

            sendError(
                    exchange,
                    404,
                    "Clothing item not found"
            );

            return;
        }

        sendJson(exchange, 200, item);
    }

    /**
     * POST /api/closet
     */
    private void addItem(
            HttpExchange exchange) throws IOException {

        String contentType = exchange.getRequestHeaders()
                .getFirst("Content-Type");

        if (contentType == null
                || !contentType.split(";")[0]
                .trim()
                .equalsIgnoreCase("application/json")) {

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

        ClothingRequest request = gson.fromJson(
                body,
                ClothingRequest.class
        );

        if (request == null
                || request.name() == null
                || request.name().isBlank()
                || request.category() == null
                || request.color() == null
                || request.seasons() == null
                || request.seasons().isEmpty()
                || request.seasons().stream()
                        .anyMatch(Objects::isNull)
                || request.price() == null
                || request.price().signum() < 0) {

            sendError(
                    exchange,
                    400,
                    "Missing or invalid clothing fields"
            );

            return;
        }

        ClothingItem item = new ClothingItem(
                request.name(),
                request.category(),
                request.color(),
                request.seasons(),
                Objects.requireNonNullElse(
                        request.brand(), ""
                ),
                request.price(),
                Objects.requireNonNullElse(
                        request.imagePath(), ""
                )
        );

        Closet updated = copyCloset();

        if (!updated.addItem(item)) {
            sendError(exchange, 409, "Duplicate item");
            return;
        }

        repository.save(updated);

        closet.addItem(item);

        exchange.getResponseHeaders().set(
                "Location",
                BASE_PATH + "/" + item.getId()
        );

        sendJson(exchange, 201, item);
    }

    /**
     * DELETE /api/closet/{id}
     */
    private void removeItem(
            HttpExchange exchange,
            UUID id) throws IOException {

        Closet updated = copyCloset();

        if (!updated.removeItem(id)) {

            sendError(
                    exchange,
                    404,
                    "Clothing item not found"
            );

            return;
        }

        repository.save(updated);

        closet.removeItem(id);

        sendJson(
                exchange,
                200,
                Map.of(
                        "message",
                        "Clothing item deleted",
                        "id",
                        id
                )
        );
    }

    /**
     * POST /api/closet/{id}/wear
     */
    private void wearItem(
            HttpExchange exchange,
            UUID id) throws IOException {

        String contentType = exchange.getRequestHeaders()
                .getFirst("Content-Type");

        if (contentType == null
                || !contentType.split(";")[0]
                .trim()
                .equalsIgnoreCase("application/json")) {

            sendError(
                    exchange,
                    415,
                    "Content-Type must be application/json"
            );

            return;
        }

        ClothingItem item = closet.findById(id)
                .orElse(null);

        if (item == null) {

            sendError(
                    exchange,
                    404,
                    "Clothing item not found"
            );

            return;
        }

        ClothingItem updatedItem = new ClothingItem(
                item.getId(),
                item.getName(),
                item.getCategory(),
                item.getColor(),
                item.getSeasons(),
                item.getBrand(),
                item.getPrice(),
                item.getImagePath(),
                item.getWearCount()
        );

        updatedItem.wear();

        Closet updated = new Closet();

        for (ClothingItem current : closet.getAllItems()) {

            if (current.getId().equals(id)) {
                updated.addItem(updatedItem);
            } else {
                updated.addItem(current);
            }
        }

        repository.save(updated);

        item.wear();

        sendJson(exchange, 200, item);
    }

    private Closet copyCloset() {

        Closet copy = new Closet();

        for (ClothingItem item : closet.getAllItems()) {
            copy.addItem(item);
        }

        return copy;
    }

    private void methodNotAllowed(
            HttpExchange exchange,
            String allowed) throws IOException {

        exchange.getResponseHeaders()
                .set("Allow", allowed);

        sendError(exchange, 405, "Method not allowed");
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
     * Describes the request sent by the frontend.
     */
    private record ClothingRequest(
            String name,
            Category category,
            Color color,
            Set<Season> seasons,
            String brand,
            BigDecimal price,
            String imagePath
    ) {
    }
}