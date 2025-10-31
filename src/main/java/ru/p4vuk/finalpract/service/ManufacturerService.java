package ru.p4vuk.finalpract.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.p4vuk.finalpract.dto.ManufacturerDto;
import ru.p4vuk.finalpract.entity.Manufacturer;
import ru.p4vuk.finalpract.exception.BadRequestException;
import ru.p4vuk.finalpract.exception.ResourceNotFoundException;
import ru.p4vuk.finalpract.repository.ManufacturerRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;

    public List<ManufacturerDto> getAllManufacturers() {
        return manufacturerRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ManufacturerDto getManufacturerById(Long id) {
        Manufacturer manufacturer = manufacturerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Manufacturer", id));
        return convertToDto(manufacturer);
    }

    @Transactional
    public ManufacturerDto createManufacturer(ManufacturerDto manufacturerDto) {
        if (manufacturerRepository.existsByName(manufacturerDto.getName())) {
            throw new BadRequestException("Manufacturer with name '" + manufacturerDto.getName() + "' already exists");
        }

        Manufacturer manufacturer = Manufacturer.builder()
                .name(manufacturerDto.getName())
                .country(manufacturerDto.getCountry())
                .description(manufacturerDto.getDescription())
                .build();

        Manufacturer saved = manufacturerRepository.save(manufacturer);
        return convertToDto(saved);
    }

    @Transactional
    public ManufacturerDto updateManufacturer(Long id, ManufacturerDto manufacturerDto) {
        Manufacturer existing = manufacturerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Manufacturer", id));

        if (!existing.getName().equals(manufacturerDto.getName()) &&
                manufacturerRepository.existsByName(manufacturerDto.getName())) {
            throw new BadRequestException("Manufacturer with name '" + manufacturerDto.getName() + "' already exists");
        }

        existing.setName(manufacturerDto.getName());
        existing.setCountry(manufacturerDto.getCountry());
        existing.setDescription(manufacturerDto.getDescription());

        Manufacturer updated = manufacturerRepository.save(existing);
        return convertToDto(updated);
    }

    @Transactional
    public void deleteManufacturer(Long id) {
        if (!manufacturerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Manufacturer", id);
        }
        manufacturerRepository.deleteById(id);
    }

    private ManufacturerDto convertToDto(Manufacturer manufacturer) {
        return ManufacturerDto.builder()
                .id(manufacturer.getId())
                .name(manufacturer.getName())
                .country(manufacturer.getCountry())
                .description(manufacturer.getDescription())
                .build();
    }
}
