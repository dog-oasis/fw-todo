package com.example.todoapp.api;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

@RestController
public class HolidayApiController {

    private final HolidayClient holidayClient;

    public HolidayApiController(HolidayClient holidayClient) {
        this.holidayClient = holidayClient;
    }

    @GetMapping("/api/holidays")
    public ResponseEntity<Map<String, String>> holidays(@RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        HolidayClient.HolidayResult result = holidayClient.getHolidays();
        Map<String, String> filtered = result.holidays().entrySet().stream()
                .filter(entry -> from == null || !LocalDate.parse(entry.getKey()).isBefore(LocalDate.parse(from)))
                .filter(entry -> to == null || !LocalDate.parse(entry.getKey()).isAfter(LocalDate.parse(to)))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (first, second) -> first, java.util.LinkedHashMap::new));
        if (result.unavailable()) {
            return ResponseEntity.ok().header("X-Holidays-Unavailable", "true").body(filtered);
        }
        return ResponseEntity.ok(filtered);
    }
}
