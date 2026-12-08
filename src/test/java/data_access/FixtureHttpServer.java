package data_access;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentLinkedQueue;

final class FixtureHttpServer implements AutoCloseable {
    private final HttpServer server;
    private final ConcurrentLinkedQueue<URI> requests = new ConcurrentLinkedQueue<>();

    FixtureHttpServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
    }

    String url(String path) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + path;
    }

    URI nextRequest() {
        return requests.remove();
    }

    void respond(String path, int status, String body) {
        respond(path, status, body.getBytes(StandardCharsets.UTF_8));
    }

    void respond(String path, int status, byte[] body) {
        server.createContext(path, exchange -> {
            try {
                requests.add(exchange.getRequestURI());
                exchange.sendResponseHeaders(status, body.length);
                exchange.getResponseBody().write(body);
            } finally {
                exchange.close();
            }
        });
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
