package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.StatisticsResponseDTO;
import com.stackminds.odc_connect.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Réservé à l'administrateur (voir {@code SecurityConfig}). */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

	private final StatisticsService statisticsService;

	@GetMapping
	public StatisticsResponseDTO get() {
		return statisticsService.get();
	}
}
