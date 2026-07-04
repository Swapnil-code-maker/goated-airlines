package com.goatedairlines.v2.service.impl;

import com.goatedairlines.v2.dto.response.SeatResponse;
import com.goatedairlines.v2.exception.ResourceNotFoundException;
import com.goatedairlines.v2.mapper.SeatMapper;
import com.goatedairlines.v2.repository.FlightRepository;
import com.goatedairlines.v2.repository.SeatRepository;
import com.goatedairlines.v2.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final SeatRepository seatRepository;
    private final FlightRepository flightRepository;
    private final SeatMapper seatMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByFlight(Long flightId) {
        if (!flightRepository.existsById(flightId)) {
            throw new ResourceNotFoundException("Flight not found.");
        }
        return seatRepository.findByFlightId(flightId).stream()
                .map(seatMapper::toResponse)
                .toList();
    }

}
