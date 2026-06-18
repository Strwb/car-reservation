package com.strwb.carreservation.app;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cars")
public record FleetProperties(int sedans, int suvs, int vans) {
}
