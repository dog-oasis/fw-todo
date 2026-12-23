package com.example.todoapp;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CalendarController {

    @GetMapping("/calendar")
    public String calendar(@RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month, Model model) {
        YearMonth currentMonth = YearMonth.now();
        YearMonth shownMonth = YearMonth.of(
                year == null ? currentMonth.getYear() : year,
                month == null ? currentMonth.getMonthValue() : month);
        LocalDate firstDay = shownMonth.atDay(1);
        LocalDate lastDay = shownMonth.atEndOfMonth();

        List<List<LocalDate>> weeks = new ArrayList<>();
        List<LocalDate> week = new ArrayList<>(7);
        for (int i = 0; i < firstDay.getDayOfWeek().getValue() % 7; i++) {
            week.add(null);
        }
        for (int day = 1; day <= shownMonth.lengthOfMonth(); day++) {
            week.add(shownMonth.atDay(day));
            if (week.size() == 7) {
                weeks.add(week);
                week = new ArrayList<>(7);
            }
        }
        if (!week.isEmpty()) {
            while (week.size() < 7) {
                week.add(null);
            }
            weeks.add(week);
        }

        YearMonth previousMonth = shownMonth.minusMonths(1);
        YearMonth nextMonth = shownMonth.plusMonths(1);
        model.addAttribute("year", shownMonth.getYear());
        model.addAttribute("month", shownMonth.getMonthValue());
        model.addAttribute("firstDay", firstDay);
        model.addAttribute("lastDay", lastDay);
        model.addAttribute("weeks", weeks);
        model.addAttribute("previousYear", previousMonth.getYear());
        model.addAttribute("previousMonth", previousMonth.getMonthValue());
        model.addAttribute("nextYear", nextMonth.getYear());
        model.addAttribute("nextMonth", nextMonth.getMonthValue());
        return "calendar";
    }
}
