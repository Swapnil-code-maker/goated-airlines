package com.goatedairlines.v2.service.impl;

import com.goatedairlines.v2.dto.response.AirportResponse;
import com.goatedairlines.v2.entity.Airport;
import com.goatedairlines.v2.mapper.AirportMapper;
import com.goatedairlines.v2.repository.AirportRepository;
import com.goatedairlines.v2.service.AirportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AirportServiceImpl implements AirportService {

    private final AirportRepository airportRepository;
    private final AirportMapper airportMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AirportResponse> getAllAirports() {
        return airportRepository.findAll().stream()
                .sorted(Comparator.comparing(Airport::getAirportCode))
                .map(airportMapper::toResponse)
                .toList();
    }

}
