package com.goatedairlines.v2.service;

import com.goatedairlines.v2.dto.response.AirportResponse;

import java.util.List;

/**
 * Port of v1.0's {@code AirportService}. v1.0 only ever listed all
 * airports (to populate the from/to prompts in the console); that's the
 * only read v2.0 needs too.
 */
public interface AirportService {

    List<AirportResponse> getAllAirports();

}
