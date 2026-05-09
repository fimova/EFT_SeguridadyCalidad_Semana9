package com.duoc.backend;

public class PetMapper {

    public static PetDTO toDTO(Pet pet) {
        if (pet == null) return null;

        return new PetDTO(
                pet.getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getAge(),
                pet.getGender(),
                pet.getLocation(),
                pet.getPhotos(),
                pet.getStatus()
        );
    }

    public static Pet toEntity(PetDTO dto) {
        if (dto == null) return null;

        Pet pet = new Pet();
        pet.setId(dto.getId());
        pet.setName(dto.getName());
        pet.setSpecies(dto.getSpecies());
        pet.setBreed(dto.getBreed());
        pet.setAge(dto.getAge());
        pet.setGender(dto.getGender());
        pet.setLocation(dto.getLocation());
        pet.setPhotos(dto.getPhotos());
        pet.setStatus(dto.getStatus());

        return pet;
    }
}
