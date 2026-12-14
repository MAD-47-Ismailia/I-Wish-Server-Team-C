/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.response;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Map;

/**
 *
 * @author DAR_MR
 */
public class ResponseUtil {
    
    private static final Gson gson = createGson();

    private static Gson createGson() {
        return new GsonBuilder()
                .registerTypeAdapter(OffsetDateTime.class, new OffsetDateTimeAdapter())
                .create();
    }

    private static class OffsetDateTimeAdapter extends TypeAdapter<OffsetDateTime> {

        @Override
        public void write(JsonWriter out, OffsetDateTime value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }

            out.value(value.toString());
        }

        @Override
        public OffsetDateTime read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }

            return OffsetDateTime.parse(in.nextString());
        }
    }

    public static void sendResponse(
            String response,
            int statusCode,
            HttpExchange exchange
    ) {
        try {
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(statusCode, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();

        } catch (IOException e) {
            System.getLogger(ResponseUtil.class.getName())
                    .log(System.Logger.Level.ERROR, "Failed to send response.", e);
        }
    }

    public static void sendJson(
            Object data,
            int statusCode,
            HttpExchange exchange
    ) {
        sendResponse(gson.toJson(data), statusCode, exchange);
    }

    public static void sendError(
            int statusCode,
            String message,
            HttpExchange exchange
    ) {
        sendJson(Map.of("error", message), statusCode, exchange);
    }

    public static <T> T readBody(
            HttpExchange exchange,
            Class<T> type
    ) throws IOException {
        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        return gson.fromJson(body, type);
    }
}
