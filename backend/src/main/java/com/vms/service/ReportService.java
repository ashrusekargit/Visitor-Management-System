package com.vms.service;

import com.vms.dto.VisitorResponseDto;
import com.vms.entity.Visitor;
import com.vms.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final VisitorRepository visitorRepository;
    private final VisitorService visitorService;

    public List<VisitorResponseDto> getDailyVisitorReport(LocalDate date) {
        LocalDate queryDate = date != null ? date : LocalDate.now();
        return visitorRepository.findByVisitDate(queryDate).stream()
                .map(visitorService::mapToDto)
                .collect(Collectors.toList());
    }

    public ByteArrayInputStream exportVisitorsCsv(LocalDate startDate, LocalDate endDate) {
        List<Visitor> visitors = visitorRepository.findAll();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(out);

        writer.println("Visitor Code,Full Name,Mobile,Email,Company,Purpose,Status,Visit Date,Check-in Time,Check-out Time");

        for (Visitor v : visitors) {
            writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                    v.getVisitorCode(),
                    v.getFullName() != null ? v.getFullName() : "",
                    v.getMobile() != null ? v.getMobile() : "",
                    v.getEmail() != null ? v.getEmail() : "",
                    v.getCompanyName() != null ? v.getCompanyName() : "",
                    v.getPurpose() != null ? v.getPurpose() : "",
                    v.getStatus(),
                    v.getVisitDate(),
                    v.getCheckInTime() != null ? v.getCheckInTime().toString() : "",
                    v.getCheckOutTime() != null ? v.getCheckOutTime().toString() : ""
            );
        }
        writer.flush();
        return new ByteArrayInputStream(out.toByteArray());
    }
}
