package ru.p4vuk.finalpract.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.p4vuk.finalpract.dto.ManufacturerDto;
import ru.p4vuk.finalpract.service.ManufacturerService;

import java.util.List;

@RestController
@RequestMapping("/api/manufacturers")
@RequiredArgsConstructor
@Tag(name = "Manufacturers", description = "Manufacturer management API")
public class ManufacturerApiController {

    private final ManufacturerService manufacturerService;

    @GetMapping
    @Operation(summary = "Get all manufacturers")
    public ResponseEntity<List<ManufacturerDto>> getAllManufacturers() {
        return ResponseEntity.ok(manufacturerService.getAllManufacturers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get manufacturer by ID")
    public ResponseEntity<ManufacturerDto> getManufacturerById(@PathVariable Long id) {
        return ResponseEntity.ok(manufacturerService.getManufacturerById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new manufacturer")
    public ResponseEntity<ManufacturerDto> createManufacturer(@Valid @RequestBody ManufacturerDto manufacturerDto) {
        ManufacturerDto created = manufacturerService.createManufacturer(manufacturerDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update manufacturer")
    public ResponseEntity<ManufacturerDto> updateManufacturer(@PathVariable Long id, @Valid @RequestBody ManufacturerDto manufacturerDto) {
        return ResponseEntity.ok(manufacturerService.updateManufacturer(id, manufacturerDto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete manufacturer")
    public ResponseEntity<Void> deleteManufacturer(@PathVariable Long id) {
        manufacturerService.deleteManufacturer(id);
        return ResponseEntity.noContent().build();
    }
}
