package com.parking.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class ParkingManagementApplication {

	// LocalDateTime.now() and "today" follow the JVM time zone, and the frontend reads the
	// times as the lot's local time, so pin it to the lot's zone (app.time-zone).
	static final String DEFAULT_TIME_ZONE = "Asia/Manila";

	public static void main(String[] args) {
		String zone = System.getenv().getOrDefault("APP_TIME_ZONE", DEFAULT_TIME_ZONE);
		TimeZone.setDefault(TimeZone.getTimeZone(zone));
		SpringApplication.run(ParkingManagementApplication.class, args);
	}

}
