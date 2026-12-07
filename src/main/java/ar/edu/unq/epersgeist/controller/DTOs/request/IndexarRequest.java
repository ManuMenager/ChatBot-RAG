package ar.edu.unq.epersgeist.controller.DTOs.request;

import java.util.Map;

public record IndexarRequest(String texto, Map<String, Object> metadata) {
}
