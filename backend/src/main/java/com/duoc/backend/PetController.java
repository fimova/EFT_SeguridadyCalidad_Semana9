package com.duoc.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class PetController {

    @Autowired
    private PetRepository petRepository;

    @PostMapping("/pets")
    public ResponseEntity<?> createPet(@RequestBody PetDTO dto) {
        try {
            Pet pet = PetMapper.toEntity(dto);
            Pet saved = petRepository.save(pet);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(PetMapper.toDTO(saved));
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error al registrar mascota: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/pets")
    public ResponseEntity<List<PetDTO>> getAllPets() {
        try {
            List<PetDTO> pets = ((List<Pet>) petRepository.findAll())
                    .stream()
                    .map(PetMapper::toDTO)
                    .toList();

            return ResponseEntity.ok(pets);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/pets/available")
    public ResponseEntity<List<PetDTO>> getAvailablePets() {
        try {
            List<PetDTO> pets = petRepository.findByStatus("available")
                    .stream()
                    .map(PetMapper::toDTO)
                    .toList();

            return ResponseEntity.ok(pets);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/pets/{id}")
    public ResponseEntity<PetDTO> getPetById(@PathVariable Integer id) {
        try {
            Optional<Pet> pet = petRepository.findById(id);

            return pet.map(value -> ResponseEntity.ok(PetMapper.toDTO(value)))
                    .orElseGet(() -> ResponseEntity.notFound().build());

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/pets/{id}")
    public ResponseEntity<?> updatePet(@PathVariable Integer id, @RequestBody PetDTO dto) {
        try {
            Optional<Pet> petOpt = petRepository.findById(id);

            if (petOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Pet existingPet = petOpt.get();

            if (dto.getName() != null) existingPet.setName(dto.getName());
            if (dto.getSpecies() != null) existingPet.setSpecies(dto.getSpecies());
            if (dto.getBreed() != null) existingPet.setBreed(dto.getBreed());
            if (dto.getAge() != null) existingPet.setAge(dto.getAge());
            if (dto.getGender() != null) existingPet.setGender(dto.getGender());
            if (dto.getLocation() != null) existingPet.setLocation(dto.getLocation());
            if (dto.getPhotos() != null) existingPet.setPhotos(dto.getPhotos());
            if (dto.getStatus() != null) existingPet.setStatus(dto.getStatus());

            Pet updated = petRepository.save(existingPet);

            return ResponseEntity.ok(PetMapper.toDTO(updated));

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error al actualizar mascota: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/pets/{id}")
    public ResponseEntity<?> deletePet(@PathVariable Integer id) {
        try {
            Optional<Pet> pet = petRepository.findById(id);

            if (pet.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            petRepository.deleteById(id);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Mascota eliminada exitosamente");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error al eliminar mascota: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/pets/search")
    public ResponseEntity<List<PetDTO>> searchPets(
            @RequestParam(required = false) String species,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer age,
            @RequestParam(defaultValue = "available") String status) {
        try {
            List<Pet> pets;

            // Caso 1: Todos los criterios
            if (species != null && gender != null && location != null && age != null) {
                pets = petRepository.findBySpeciesAndGenderAndLocationAndAgeAndStatus(species, gender, location, age, status);
            }
            // Caso 2: Especie, Género, Ubicación
            else if (species != null && gender != null && location != null) {
                pets = petRepository.findBySpeciesAndGenderAndLocationAndStatus(species, gender, location, status);
            }
            // Caso 3: Especie, Género, Edad
            else if (species != null && gender != null && age != null) {
                pets = petRepository.findBySpeciesAndGenderAndAgeAndStatus(species, gender, age, status);
            }
            // Caso 4: Especie, Ubicación, Edad
            else if (species != null && location != null && age != null) {
                pets = petRepository.findBySpeciesAndLocationAndAgeAndStatus(species, location, age, status);
            }
            // Caso 5: Género, Ubicación, Edad
            else if (gender != null && location != null && age != null) {
                pets = petRepository.findByGenderAndLocationAndAgeAndStatus(gender, location, age, status);
            }
            // Caso 6: Especie, Género
            else if (species != null && gender != null) {
                pets = petRepository.findBySpeciesAndGenderAndStatus(species, gender, status);
            }
            // Caso 7: Especie, Ubicación
            else if (species != null && location != null) {
                pets = petRepository.findBySpeciesAndLocationAndStatus(species, location, status);
            }
            // Caso 8: Especie, Edad
            else if (species != null && age != null) {
                pets = petRepository.findBySpeciesAndAgeAndStatus(species, age, status);
            }
            // Caso 9: Género, Ubicación
            else if (gender != null && location != null) {
                pets = petRepository.findByGenderAndLocationAndStatus(gender, location, status);
            }
            // Caso 10: Género, Edad
            else if (gender != null && age != null) {
                pets = petRepository.findByGenderAndAgeAndStatus(gender, age, status);
            }
            // Caso 11: Ubicación, Edad
            else if (location != null && age != null) {
                pets = petRepository.findByLocationAndAgeAndStatus(location, age, status);
            }
            // Caso 12: Solo Especie
            else if (species != null) {
                pets = petRepository.findBySpeciesAndStatus(species, status);
            }
            // Caso 13: Solo Género
            else if (gender != null) {
                pets = petRepository.findByGenderAndStatus(gender, status);
            }
            // Caso 14: Solo Ubicación
            else if (location != null) {
                pets = petRepository.findByLocationAndStatus(location, status);
            }
            // Caso 15: Solo Edad
            else if (age != null) {
                pets = petRepository.findByAgeAndStatus(age, status);
            }
            // Caso 16: Solo Status (disponibles)
            else {
                pets = petRepository.findByStatus(status);
            }

            return ResponseEntity.ok(
                pets.stream().map(PetMapper::toDTO).toList()
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
