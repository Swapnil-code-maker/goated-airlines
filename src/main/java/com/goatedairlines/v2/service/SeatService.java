package com.goatedairlines.v2.service;

import com.goatedairlines.v2.dto.response.SeatResponse;

import java.util.List;

public interface SeatService {

    List<SeatResponse> getSeatsByFlight(Long flightId);

}
