package com.bashworks.ugs.jobmanager.service;

import com.bashworks.ugs.jobmanager.PluginInfo;
import com.bashworks.ugs.jobmanager.machine.JobManagerGateway;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.openide.util.lookup.Lookups;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;

import static com.bashworks.ugs.jobmanager.service.LanReceiverService.escapeJson;

/** Dashboard reads never register a job sender or change machine state. */
final class DashboardHandler implements HttpHandler {
    private final JobManagerGateway gateway;
    private final Supplier<byte[]> frames;
    private final byte[] page;

    DashboardHandler(JobManagerGateway gateway) throws IOException {
        this(gateway, DashboardHandler::cameraFrame);
    }

    DashboardHandler(JobManagerGateway gateway, Supplier<byte[]> frames) throws IOException {
        this.gateway = gateway;
        this.frames = frames;
        try (var stream = DashboardHandler.class.getResourceAsStream("/dashboard.html")) {
            if (stream == null) throw new IOException("Missing dashboard.html");
            page = stream.readAllBytes();
        }
    }

    private static byte[] cameraFrame() {
        var source = Lookups.forPath("G-BASHWARE/CamerAim/Jpeg").lookup(Supplier.class);
        return source != null && source.get() instanceof byte[] bytes ? bytes : null;
    }

    @Override public void handle(HttpExchange request) throws IOException {
        try (request) {
            var headers = request.getResponseHeaders();
            headers.set("Cache-Control", "no-store");
            headers.set("Cross-Origin-Resource-Policy", "same-origin");
            headers.set("X-Content-Type-Options", "nosniff");
            headers.set("Content-Security-Policy", "default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src blob: data:; connect-src 'self'; frame-ancestors 'none'");
            if (!request.getRequestMethod().equals("GET")) {
                headers.set("Allow", "GET");
                request.sendResponseHeaders(405, -1);
                return;
            }
            try {
                switch (request.getRequestURI().getPath()) {
                    case "/" -> send(request, "text/html; charset=utf-8", page);
                    case "/monitor.json" -> send(request, "application/json; charset=utf-8", status());
                    case "/camera.jpg" -> {
                        byte[] frame = frames.get();
                        if (frame == null) request.sendResponseHeaders(204, -1);
                        else send(request, "image/jpeg", frame);
                    }
                    default -> request.sendResponseHeaders(404, -1);
                }
            } catch (RuntimeException unavailable) {
                request.sendResponseHeaders(503, -1);
            }
        }
    }

    private byte[] status() {
        boolean connected = gateway.isConnected();
        var file = gateway.getActiveGcodeFile();
        StringBuilder json = new StringBuilder("{\"version\":\"").append(PluginInfo.VERSION)
                .append("\",\"machineConnected\":").append(connected)
                .append(",\"machineState\":\"").append(connected ? escapeJson(gateway.getControllerStateName()) : "DISCONNECTED")
                .append("\",\"isSending\":").append(connected && gateway.isSendingFile())
                .append(",\"isPaused\":").append(connected && gateway.isPaused())
                .append(",\"activeJob\":\"").append(file == null ? "" : escapeJson(file.getName())).append('"');
        if (connected) gateway.monitorReadings().forEach((name, value) ->
                json.append(",\"").append(name).append("\":\"").append(escapeJson(value)).append('"'));
        return json.append('}').toString().getBytes(StandardCharsets.UTF_8);
    }

    private static void send(HttpExchange request, String type, byte[] bytes) throws IOException {
        request.getResponseHeaders().set("Content-Type", type);
        request.sendResponseHeaders(200, bytes.length);
        request.getResponseBody().write(bytes);
    }
}
