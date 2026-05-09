package com.duoc.backend;

public class PatientMapper {

    public static Patient toEntity(PatientDTO dto) {
        Patient p = new Patient();
        p.setId(dto.getId());
        p.setName(dto.getName());
        p.setSpecies(dto.getSpecies());
        p.setBreed(dto.getBreed());
        p.setAge(dto.getAge());
        p.setOwner(dto.getOwner());
        return p;
    }

    public static PatientDTO toDTO(Patient entity) {
        PatientDTO dto = new PatientDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setSpecies(entity.getSpecies());
        dto.setBreed(entity.getBreed());
        dto.setAge(entity.getAge());
        dto.setOwner(entity.getOwner());
        return dto;
    }
}