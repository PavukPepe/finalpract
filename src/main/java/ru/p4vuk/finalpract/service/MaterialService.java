package ru.p4vuk.finalpract.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.p4vuk.finalpract.dto.MaterialDto;
import ru.p4vuk.finalpract.entity.Material;
import ru.p4vuk.finalpract.exception.BadRequestException;
import ru.p4vuk.finalpract.exception.ResourceNotFoundException;
import ru.p4vuk.finalpract.repository.MaterialRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;

    public List<MaterialDto> getAllMaterials() {
        return materialRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public MaterialDto getMaterialById(Long id) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material", id));
        return convertToDto(material);
    }

    @Transactional
    public MaterialDto createMaterial(MaterialDto materialDto) {
        if (materialRepository.existsByName(materialDto.getName())) {
            throw new BadRequestException("Material with name '" + materialDto.getName() + "' already exists");
        }

        Material material = Material.builder()
                .name(materialDto.getName())
                .description(materialDto.getDescription())
                .build();

        Material saved = materialRepository.save(material);
        return convertToDto(saved);
    }

    @Transactional
    public MaterialDto updateMaterial(Long id, MaterialDto materialDto) {
        Material existing = materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material", id));

        if (!existing.getName().equals(materialDto.getName()) &&
                materialRepository.existsByName(materialDto.getName())) {
            throw new BadRequestException("Material with name '" + materialDto.getName() + "' already exists");
        }

        existing.setName(materialDto.getName());
        existing.setDescription(materialDto.getDescription());

        Material updated = materialRepository.save(existing);
        return convertToDto(updated);
    }

    @Transactional
    public void deleteMaterial(Long id) {
        if (!materialRepository.existsById(id)) {
            throw new ResourceNotFoundException("Material", id);
        }
        materialRepository.deleteById(id);
    }

    private MaterialDto convertToDto(Material material) {
        return MaterialDto.builder()
                .id(material.getId())
                .name(material.getName())
                .description(material.getDescription())
                .build();
    }
}
