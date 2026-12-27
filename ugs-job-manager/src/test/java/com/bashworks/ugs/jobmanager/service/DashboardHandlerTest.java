package com.bashworks.ugs.jobmanager.service;

import com.bashworks.ugs.jobmanager.machine.SimulatedJobManagerGateway;
import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import static org.junit.Assert.*;

public class DashboardHandlerTest {
    @Test public void servesMonitorAndDropsStoppedCamera() throws Exception {
        var gateway = new SimulatedJobManagerGateway();
        gateway.loadJobIntoUgs(new File("a & b.nc"));
        var frame = new AtomicReference<byte[]>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", new DashboardHandler(gateway, frame::get));
        server.start();
        try {
            var client = HttpClient.newHttpClient();
            URI base = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
            var html = client.send(HttpRequest.newBuilder(base).build(), HttpResponse.BodyHandlers.ofString());
            assertTrue(html.body().contains("CNC monitor"));
            var data = HttpRequest.newBuilder(base.resolve("/monitor.json"));
            var status = client.send(data.build(), HttpResponse.BodyHandlers.ofString());
            assertTrue(status.body().contains("\"activeJob\":\"a & b.nc\""));
            assertEquals(405, client.send(data.DELETE().build(), HttpResponse.BodyHandlers.discarding()).statusCode());
            var camera = HttpRequest.newBuilder(base.resolve("/camera.jpg")).build();
            frame.set(new byte[]{1,2,3});
            var live = client.send(camera, HttpResponse.BodyHandlers.ofByteArray());
            assertArrayEquals(frame.get(), live.body());
            assertEquals("image/jpeg", live.headers().firstValue("Content-Type").orElse(""));
            frame.set(null);
            assertEquals(204, client.send(camera, HttpResponse.BodyHandlers.discarding()).statusCode());
        } finally {
            server.stop(0);
        }
    }
}
