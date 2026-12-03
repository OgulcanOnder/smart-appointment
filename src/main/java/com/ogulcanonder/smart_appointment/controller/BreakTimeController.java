package com.ogulcanonder.smart_appointment.controller;

import com.ogulcanonder.smart_appointment.dto.request.BreakTimeRequestDTO;
import com.ogulcanonder.smart_appointment.dto.response.BreakTimeResponseDTO;
import com.ogulcanonder.smart_appointment.service.BreakTimeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/break-times")
public class BreakTimeController {
    private final BreakTimeService breakTimeService;

    public BreakTimeController(BreakTimeService breakTimeService) {
        this.breakTimeService = breakTimeService;
    }

    @PostMapping
    public ResponseEntity<BreakTimeResponseDTO> addBreakTime(
            @Valid @RequestBody BreakTimeRequestDTO breakTimeRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(breakTimeService.add(breakTimeRequestDTO));
    }

    @GetMapping
    public ResponseEntity<BreakTimeResponseDTO> getAllBreakTime() {
        return ResponseEntity.status(HttpStatus.OK).body(breakTimeService.getAllByEmployeeId());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateBreakTime(@PathVariable Long id,
                                       @Valid @RequestBody BreakTimeRequestDTO breakTimeRequestDTO) {
        breakTimeService.updateById(id, breakTimeRequestDTO);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/{id}")
    public  ResponseEntity<Void> deleteBreakTime(@PathVariable Long id) {
        breakTimeService.deleteById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
