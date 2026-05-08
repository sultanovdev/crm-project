package com.company.crm.dto;

import java.util.Map;

public record ErrorResponse(int status, String error, Map<String, String> fields) {
}
