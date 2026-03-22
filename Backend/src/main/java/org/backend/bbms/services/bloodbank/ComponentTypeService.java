package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.Config.CacheConfig;
import org.backend.bbms.DTO.bloodbank.ComponentTypeCreateDTO;
import org.backend.bbms.DTO.bloodbank.ComponentTypeDTO;
import org.backend.bbms.entity.ComponentType;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.ComponentTypeRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComponentTypeService {

    private final ComponentTypeRepository componentTypeRepository;

    @Transactional
    @CacheEvict(value = CacheConfig.COMPONENT_TYPES_CACHE, allEntries = true)
    public ComponentTypeDTO createComponentType(ComponentTypeCreateDTO dto) {
        log.info("Creating new component type: {}", dto.getName());

        // Validate name uniqueness
        if (componentTypeRepository.existsByName(dto.getName())) {
            throw new BadRequestException("Component type with name '" + dto.getName() + "' already exists");
        }

        // Validate temperature range
        if (dto.getStorageTempMin().compareTo(dto.getStorageTempMax()) > 0) {
            throw new BadRequestException("Minimum temperature cannot be greater than maximum temperature");
        }

        ComponentType componentType = ComponentType.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .storageTempMin(dto.getStorageTempMin())
                .storageTempMax(dto.getStorageTempMax())
                .defaultExpiryDays(dto.getDefaultExpiryDays())
                .storageRequirements(dto.getStorageRequirements())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();

        ComponentType saved = componentTypeRepository.save(componentType);
        log.info("Component type created successfully with ID: {}", saved.getComponentTypeId());
        return convertToDTO(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.COMPONENT_TYPES_CACHE, key = "#id")
    public ComponentTypeDTO getComponentTypeById(Long id) {
        log.info("Fetching component type with ID: {}", id);
        ComponentType componentType = componentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component type not found with id: " + id));
        return convertToDTO(componentType);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.COMPONENT_TYPES_CACHE, key = "#name")
    public ComponentTypeDTO getComponentTypeByName(String name) {
        log.info("Fetching component type with name: {}", name);
        ComponentType componentType = componentTypeRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Component type not found with name: " + name));
        return convertToDTO(componentType);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.COMPONENT_TYPES_CACHE, key = "'all'")
    public List<ComponentTypeDTO> getAllComponentTypes() {
        log.info("Fetching all component types");
        return componentTypeRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.COMPONENT_TYPES_CACHE, key = "'active'")
    public List<ComponentTypeDTO> getActiveComponentTypes() {
        log.info("Fetching active component types");
        return componentTypeRepository.findAllActive().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = CacheConfig.COMPONENT_TYPES_CACHE, allEntries = true)
    public ComponentTypeDTO updateComponentType(Long id, ComponentTypeCreateDTO dto) {
        log.info("Updating component type with ID: {}", id);

        ComponentType componentType = componentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component type not found with id: " + id));

        // Check name uniqueness if name is being changed
        if (!componentType.getName().equals(dto.getName()) && 
            componentTypeRepository.existsByName(dto.getName())) {
            throw new BadRequestException("Component type with name '" + dto.getName() + "' already exists");
        }

        // Validate temperature range
        if (dto.getStorageTempMin().compareTo(dto.getStorageTempMax()) > 0) {
            throw new BadRequestException("Minimum temperature cannot be greater than maximum temperature");
        }

        componentType.setName(dto.getName());
        componentType.setDescription(dto.getDescription());
        componentType.setStorageTempMin(dto.getStorageTempMin());
        componentType.setStorageTempMax(dto.getStorageTempMax());
        componentType.setDefaultExpiryDays(dto.getDefaultExpiryDays());
        componentType.setStorageRequirements(dto.getStorageRequirements());
        if (dto.getIsActive() != null) {
            componentType.setIsActive(dto.getIsActive());
        }

        ComponentType updated = componentTypeRepository.save(componentType);
        log.info("Component type updated successfully");
        return convertToDTO(updated);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.COMPONENT_TYPES_CACHE, allEntries = true)
    public void deleteComponentType(Long id) {
        log.info("Deleting component type with ID: {}", id);

        ComponentType componentType = componentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component type not found with id: " + id));

        // Soft delete by marking as inactive
        componentType.setIsActive(false);
        componentTypeRepository.save(componentType);
        log.info("Component type marked as inactive");
    }

    private ComponentTypeDTO convertToDTO(ComponentType componentType) {
        return ComponentTypeDTO.builder()
                .componentTypeId(componentType.getComponentTypeId())
                .name(componentType.getName())
                .description(componentType.getDescription())
                .storageTempMin(componentType.getStorageTempMin())
                .storageTempMax(componentType.getStorageTempMax())
                .defaultExpiryDays(componentType.getDefaultExpiryDays())
                .storageRequirements(componentType.getStorageRequirements())
                .isActive(componentType.getIsActive())
                .createdAt(componentType.getCreatedAt())
                .updatedAt(componentType.getUpdatedAt())
                .build();
    }
}
