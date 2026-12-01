package cn.iocoder.yudao.framework.algorithm.core;

import cn.iocoder.yudao.framework.algorithm.config.AlgorithmEndpointProperties;
import cn.iocoder.yudao.framework.algorithm.config.AlgorithmEndpointRegistry;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 算法 HTTP 客户端：带 Body 的请求不得携带 h2c Upgrade（uvicorn 会把 Body 当下一条请求，返回 400）。
 */
class AlgorithmHttpClientTest {

    private HttpServer server;
    private AlgorithmHttpClient client;
    private final AtomicReference<String> upgrade = new AtomicReference<>();
    private final AtomicReference<String> connection = new AtomicReference<>();
    private final AtomicReference<String> body = new AtomicReference<>();

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            upgrade.set(exchange.getRequestHeaders().getFirst("Upgrade"));
            connection.set(exchange.getRequestHeaders().getFirst("Connection"));
            body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] resp = "{}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, resp.length);
            exchange.getResponseBody().write(resp);
            exchange.close();
        });
        server.start();

        AlgorithmEndpointProperties properties = new AlgorithmEndpointProperties();
        AlgorithmEndpointProperties.Endpoint endpoint = new AlgorithmEndpointProperties.Endpoint();
        endpoint.setBaseUrl("http://127.0.0.1:" + server.getAddress().getPort());
        properties.getEndpoints().put(AlgorithmEndpointRegistry.MONITOR, endpoint);
        client = new AlgorithmHttpClient(new AlgorithmEndpointRegistry(properties));
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void patchWithBody_noH2cUpgrade() {
        client.patch(AlgorithmEndpointRegistry.MONITOR, "/api/projects/p1", Map.of("status", "archived"));

        assertNull(upgrade.get());
        assertEquals("{\"status\":\"archived\"}", body.get());
        // 默认 HTTP/2 客户端会发 "Connection: Upgrade, HTTP2-Settings"
        assertFalse(connection.get() != null && connection.get().contains("Upgrade"));
    }

    @Test
    void postWithBody_noH2cUpgrade() {
        client.post(AlgorithmEndpointRegistry.MONITOR, "/api/projects", Map.of("a", 1));

        assertNull(upgrade.get());
    }

}
