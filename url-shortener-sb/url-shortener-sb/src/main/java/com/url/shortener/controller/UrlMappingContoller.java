package com.url.shortener.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.url.shortener.dto.ClickEventDTO;
import com.url.shortener.dto.UrlMappingDTO;
import com.url.shortener.models.User;
import com.url.shortener.service.UrlMappingService;
import com.url.shortener.service.UserService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/urls")
@AllArgsConstructor
public class UrlMappingContoller {

	private UrlMappingService urlMappingService;

	private UserService userService;

//{"originaUrl":"https://"}
	@PostMapping("/shorten")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<UrlMappingDTO> createShortUrl(@RequestBody Map<String, String> request, Principal principal) {

		String originalUrl = request.get("originalUrl");
		User user = userService.findByUsername(principal.getName());
		UrlMappingDTO urlMappingDTO = urlMappingService.createShortUrl(originalUrl, user);
		return ResponseEntity.ok(urlMappingDTO);
	}

	@GetMapping("/myurls")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<List<UrlMappingDTO>> getUrls(Principal principal) {

		User user = userService.findByUsername(principal.getName());
		List<UrlMappingDTO> urls = urlMappingService.getUrlsByUser(user);
		return ResponseEntity.ok(urls);
	}

	@GetMapping("/analytics/{shortUrl}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<List<ClickEventDTO>> getUrlAnalytics(@PathVariable String shortUrl,
			@RequestParam("startDate") String StartDate, @RequestParam("endDate") String endDate) {

		DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
		LocalDateTime start = LocalDateTime.parse(StartDate, formatter);
		LocalDateTime end = LocalDateTime.parse(endDate, formatter);
		List<ClickEventDTO> clickEventDTO = urlMappingService.getClickEventsByDate(shortUrl, start, end);
		return ResponseEntity.ok(clickEventDTO);
	}

	@GetMapping("/totalClicks")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<Map<LocalDate, Long>> getTotalCicksByDate(Principal principal, @PathVariable String shortUrl,
			@RequestParam("startDate") String StartDate, @RequestParam("endDate") String endDate) {

		DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
		User user = userService.findByUsername(principal.getName());
		LocalDate start = LocalDate.parse(StartDate, formatter);
		LocalDate end = LocalDate.parse(endDate, formatter);
		Map<LocalDate, Long> totalClicks = urlMappingService.getTotalClicksByUserandDate(user, start, end);
		return ResponseEntity.ok(totalClicks);
	}
}
