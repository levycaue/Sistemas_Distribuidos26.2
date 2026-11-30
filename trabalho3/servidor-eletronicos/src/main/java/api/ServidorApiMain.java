package api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import model.*;
import service.*;

public class ServidorApiMain {
    private static final Gson gson = new Gson();

    public static void main(String[] args) throws Exception {
        ServicoCatalogo servicoCatalogo = new ServicoCatalogo();
        ServicoVendedores servicoVendedores = new ServicoVendedores();
        ServicoVendas servicoVendas = new ServicoVendas(servicoCatalogo);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/catalogo", exchange -> {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                enviarJson(exchange, 200, gson.toJson(servicoCatalogo.listarTodos()));
            } else {
                enviarJson(exchange, 405, "{\"erro\":\"Metodo nao permitido\"}");
            }
        });

        server.createContext("/api/vendedores", exchange -> {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                enviarJson(exchange, 200, gson.toJson(servicoVendedores.listarVendedores()));
            } else if ("POST".equalsIgnoreCase(method)) {
                JsonObject body = gson.fromJson(lerCorpo(exchange), JsonObject.class);
                int id = body.get("id").getAsInt();
                String nome = body.get("nome").getAsString();
                Vendedor v = servicoVendedores.registrarOuBuscar(id, nome);
                enviarJson(exchange, 201, gson.toJson(v));
            } else {
                enviarJson(exchange, 405, "{\"erro\":\"Metodo nao permitido\"}");
            }
        });

        server.createContext("/api/vendas", exchange -> {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                enviarJson(exchange, 200, gson.toJson(servicoVendas.listarPedidos()));
            } else if ("POST".equalsIgnoreCase(method)) {
                JsonObject body = gson.fromJson(lerCorpo(exchange), JsonObject.class);
                int idVendedor = body.get("idVendedor").getAsInt();
                String nomeVendedor = body.get("nomeVendedor").getAsString();
                int idProduto = body.get("idProduto").getAsInt();
                int quantidade = body.get("quantidade").getAsInt();

                Vendedor vendedor = servicoVendedores.registrarOuBuscar(idVendedor, nomeVendedor);
                Pedido pedido = servicoVendas.processarVenda(vendedor, idProduto, quantidade);

                if (pedido == null) {
                    enviarJson(exchange, 400, "{\"erro\":\"Produto inexistente ou quantidade invalida\"}");
                } else {
                    enviarJson(exchange, 201, gson.toJson(pedido));
                }
            } else {
                enviarJson(exchange, 405, "{\"erro\":\"Metodo nao permitido\"}");
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("=== API DE VENDA DE ELETRONICOS RODANDO EM http://localhost:8080 ===");
        System.out.println("Objetos distribuidos ativos: ServicoCatalogo, ServicoVendedores, ServicoVendas");
    }

    private static String lerCorpo(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void enviarJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
