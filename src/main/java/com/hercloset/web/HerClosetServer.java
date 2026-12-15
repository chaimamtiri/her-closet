package com.hercloset.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hercloset.model.Closet;
import com.hercloset.repository.ClosetRepository;
import com.hercloset.repository.JsonClosetRepository;
import com.hercloset.service.ClosetStatistics;
import com.hercloset.service.OutfitManager;
import com.hercloset.service.OutfitStatistics;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main HTTP server for Her Closet.
 */
public class HerClosetServer {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8080;

    private final HttpServer server;
    private final ClosetRepository repository;
    private final Closet closet;
    private final OutfitManager outfitManager;
    private final ClosetStatistics closetStatistics;
    private final OutfitStatistics outfitStatistics;
    private final Gson gson;
    private final ClosetController closetController;
    private final OutfitController outfitController;

    public HerClosetServer() throws IOException {

        this.repository = new JsonClosetRepository(
                Path.of("data", "closet.json")
        );

        this.closet = repository.load();

        this.outfitManager = new OutfitManager();

        this.closetStatistics =
                new ClosetStatistics(closet);

        this.outfitStatistics =
                new OutfitStatistics(outfitManager);

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        this.server = HttpServer.create(
                new InetSocketAddress(HOST, PORT),
                0
        );

        this.closetController = new ClosetController(
                closet,
                repository
        );

        this.outfitController = new OutfitController(
                outfitManager,
                closet
        );

        configureRoutes();
    }

    /**
     * Registers the available HTTP endpoints.
     */
    private void configureRoutes() {

        server.createContext("/", this::handleRequest);
    }

    private void handleRequest(
            HttpExchange exchange) throws IOException {

        try (exchange) {

            String host = exchange.getRequestHeaders()
                    .getFirst("Host");

            if (!(HOST + ":" + PORT).equals(host)
                    && !("localhost:" + PORT).equals(host)) {

                sendJson(
                        exchange,
                        403,
                        Map.of("error", "Invalid host")
                );

                return;
            }

            String requestPath = exchange.getRequestURI().getPath();

            if (requestPath.equals("/api/outfits")
                    || requestPath.startsWith("/api/outfits/")) {

                outfitController.handle(exchange);

                return;
            }

            if (requestPath.equals("/api/closet")
                    || requestPath.startsWith("/api/closet/")) {

                closetController.handle(exchange);

                return;
            }

            if (!exchange.getRequestMethod().equals("GET")) {

                exchange.getResponseHeaders()
                        .set("Allow", "GET");

                sendJson(
                        exchange,
                        405,
                        Map.of("error", "Method not allowed")
                );

                return;
            }

            String path = exchange.getRequestURI().getPath();

            switch (path) {

                case "/" -> handleHome(exchange);

                case "/api/health" -> handleHealth(exchange);

                

                case "/api/statistics" ->
                        handleStatistics(exchange);

                default -> sendJson(
                        exchange,
                        404,
                        Map.of("error", "Resource not found")
                );
            }
        }
    }

    /**
     * Returns the server status.
     */
    private void handleHealth(
            HttpExchange exchange) throws IOException {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("application", "Her Closet");
        response.put("status", "UP");
        response.put("version", "1.0.0");

        sendJson(exchange, 200, response);
    }

    

    /**
     * Returns wardrobe statistics.
     */
    private void handleStatistics(
            HttpExchange exchange) throws IOException {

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
                "totalWearCount",
                closetStatistics.getTotalWearCount()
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

        sendJson(exchange, 200, stats);
    }

    /**
     * Temporary landing page.
     */
    private void handleHome(
            HttpExchange exchange) throws IOException {

        String html = """
                <!DOCTYPE html>
                <html lang="fr">

                <head>
                    <meta charset="UTF-8">

                    <meta name="viewport"
                          content="width=device-width, initial-scale=1.0">

                    <title>Her Closet</title>

                    <style>

                        * {
                            box-sizing: border-box;
                        }

                        body {
                            margin: 0;
                            background: #fff8ee;
                            color: #54392d;
                            font-family: Georgia, serif;
                        }

                        main {
                            width: min(1050px, 92%);
                            margin: 50px auto;
                            text-align: center;
                        }

                        header {
                            padding: 45px 15px;
                            border-top: 4px double #b89b62;
                            border-bottom: 4px double #b89b62;
                        }

                        .edition {
                            text-transform: uppercase;
                            letter-spacing: 5px;
                            font-size: 11px;
                            color: #858561;
                        }

                        h1 {
                            font-size: clamp(55px, 10vw, 110px);
                            font-style: italic;
                            font-weight: normal;
                            color: #722f37;
                            margin: 25px 0;
                        }

                        .subtitle {
                            font-style: italic;
                            font-size: 20px;
                        }

                        .dashboard {
                            display: grid;
                            grid-template-columns:
                                repeat(auto-fit, minmax(190px, 1fr));
                            gap: 20px;
                            margin-top: 45px;
                        }

                        .card {
                            padding: 32px 16px;
                            background: #fffdf8;
                            border: 1px solid #dfcfbb;
                            box-shadow: 3px 5px 10px #54392d15;
                        }

                        .card:nth-child(2) {
                            background: #f2dada;
                        }

                        .card:nth-child(3) {
                            background: #e5e5d4;
                        }

                        .number {
                            display: block;
                            font-size: 32px;
                            color: #722f37;
                            margin-bottom: 12px;
                            overflow-wrap: anywhere;
                        }

                        .label {
                            font-size: 12px;
                            letter-spacing: 2px;
                            text-transform: uppercase;
                        }

                        .links {
                            display: flex;
                            justify-content: center;
                            flex-wrap: wrap;
                            gap: 14px;
                            margin: 40px 0;
                        }

                        a {
                            color: #fff8ee;
                            background: #722f37;
                            padding: 14px 22px;
                            text-decoration: none;
                            border-radius: 4px;
                        }

                        a:hover {
                            background: #54392d;
                        }

                        footer {
                            font-size: 13px;
                            letter-spacing: 3px;
                            color: #858561;
                            padding: 25px;
                        }

                    </style>
                </head>

                <body>

                    <main>

                        <header>
                            <div class="edition">
                                Maison Chaïma — Collection N°01
                            </div>

                            <h1>Her Closet</h1>

                            <div class="subtitle">
                                Your wardrobe, your little world.
                            </div>
                        </header>

                        <section class="dashboard">

                            <article class="card">
                                <span class="number">{{items}}</span>
                                <span class="label">Vêtements</span>
                            </article>

                            <article class="card">
                                <span class="number">{{outfits}}</span>
                                <span class="label">Tenues</span>
                            </article>

                            <article class="card">
                                <span class="number">{{favorites}}</span>
                                <span class="label">Favoris</span>
                            </article>

                            <article class="card">
                                <span class="number">{{value}} €</span>
                                <span class="label">Valeur du dressing</span>
                            </article>

                        </section>

                        <nav class="links">
                            <a href="/api/closet">
                                Données du dressing
                            </a>

                            <a href="/api/statistics">
                                Statistiques JSON
                            </a>

                            <a href="/api/health">
                                État du serveur
                            </a>
                        </nav>

                        <footer>
                            HER CLOSET — PERSONAL WARDROBE
                        </footer>

                    </main>

                </body>
                </html>
                """;

        html = html.replace(
                "{{items}}",
                String.valueOf(closetStatistics.getTotalItems())
        );

        html = html.replace(
                "{{outfits}}",
                String.valueOf(outfitStatistics.getTotalOutfits())
        );

        html = html.replace(
                "{{favorites}}",
                String.valueOf(outfitStatistics.getFavoriteCount())
        );

        html = html.replace(
                "{{value}}",
                closetStatistics.getTotalValue().toPlainString()
        );

        sendResponse(
                exchange,
                200,
                "text/html; charset=UTF-8",
                html
        );
    }

    /**
     * Sends a JSON response.
     */
    private void sendJson(
            HttpExchange exchange,
            int status,
            Object data) throws IOException {

        sendResponse(
                exchange,
                status,
                "application/json; charset=UTF-8",
                gson.toJson(data)
        );
    }

    /**
     * Sends an HTTP response.
     */
    private void sendResponse(
            HttpExchange exchange,
            int status,
            String contentType,
            String content) throws IOException {

        byte[] bytes = content.getBytes(
                StandardCharsets.UTF_8
        );

        exchange.getResponseHeaders()
                .set("Content-Type", contentType);

        exchange.getResponseHeaders()
                .set("Cache-Control", "no-store");

        exchange.getResponseHeaders()
                .set("X-Content-Type-Options", "nosniff");

        exchange.sendResponseHeaders(
                status,
                bytes.length
        );

        try (OutputStream output =
                     exchange.getResponseBody()) {

            output.write(bytes);
        }
    }

    public void start() {

        server.start();

        System.out.println("================================");
        System.out.println("HER CLOSET SERVER STARTED");
        System.out.println("================================");
        System.out.println("http://" + HOST + ":" + PORT);
        System.out.println("Press CTRL+C to stop the server");
    }

    public void stop() {

        server.stop(0);
    }

    public static void main(String[] args) throws IOException {

        HerClosetServer application =
                new HerClosetServer();

        Runtime.getRuntime().addShutdownHook(
                new Thread(application::stop)
        );

        application.start();
    }
}