package com.duoc.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetControllerTest {

    @Mock
    private PetRepository petRepository;

    @InjectMocks
    private PetController petController;

    private Pet pet;
    private PetDTO petDTO;

    @BeforeEach
    void setUp() {
        pet = new Pet("Fido", "Dog", "Labrador", 3, "Male", "Santiago", List.of());
        pet.setId(1);

        petDTO = new PetDTO(1, "Fido", "Dog", "Labrador", 3, "Male", "Santiago", List.of(), "available");
    }

    // ── createPet ─────────────────────────────────────────────

    @Test
    void createPetShouldReturnCreatedWhenSaveSucceeds() {
        when(petRepository.save(any())).thenReturn(pet);

        ResponseEntity<?> response = petController.createPet(petDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        PetDTO body = (PetDTO) response.getBody();
        assertNotNull(body);
        assertEquals("Fido", body.getName());

        verify(petRepository).save(any());
    }

    @Test
    void createPetShouldReturnBadRequestWhenSaveFails() {
        when(petRepository.save(any())).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<?> response = petController.createPet(petDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> error = (Map<String, String>) response.getBody();

        assertEquals("Error al registrar mascota: DB down", error.get("message"));
    }

    // ── getAllPets ─────────────────────────────────────────────

    @Test
    void getAllPetsShouldReturnOkWithPets() {
        when(petRepository.findAll()).thenReturn(List.of(pet));

        ResponseEntity<List<PetDTO>> response = petController.getAllPets();

        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<PetDTO> body = response.getBody();
        assertNotNull(body);
        assertEquals(1, body.size());
    }

    @Test
    void getAllPetsShouldReturnInternalServerErrorWhenFails() {
        when(petRepository.findAll()).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<List<PetDTO>> response = petController.getAllPets();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    // ── getAvailablePets ───────────────────────────────────────

    @Test
    void getAvailablePetsShouldReturnOkWithPets() {
        when(petRepository.findByStatus("available")).thenReturn(List.of(pet));

        ResponseEntity<List<PetDTO>> response = petController.getAvailablePets();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getAvailablePetsShouldReturnInternalServerErrorWhenFails() {
        when(petRepository.findByStatus("available")).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<List<PetDTO>> response = petController.getAvailablePets();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    // ── getPetById ────────────────────────────────────────────

    @Test
    void getPetByIdShouldReturnOkWhenExists() {
        when(petRepository.findById(1)).thenReturn(Optional.of(pet));

        ResponseEntity<PetDTO> response = petController.getPetById(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Fido", response.getBody().getName());
    }

    @Test
    void getPetByIdShouldReturnNotFoundWhenMissing() {
        when(petRepository.findById(99)).thenReturn(Optional.empty());

        ResponseEntity<PetDTO> response = petController.getPetById(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void getPetByIdShouldReturnInternalServerErrorWhenFails() {
        when(petRepository.findById(1)).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<PetDTO> response = petController.getPetById(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    // ── updatePet ─────────────────────────────────────────────

    @Test
    void updatePetShouldReturnOkWhenExists() {
        when(petRepository.findById(1)).thenReturn(Optional.of(pet));
        when(petRepository.save(any())).thenReturn(pet);

        PetDTO details = new PetDTO();
        details.setName("Rex");

        ResponseEntity<?> response = petController.updatePet(1, details);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        PetDTO updated = (PetDTO) response.getBody();
        assertNotNull(updated);
        assertEquals("Rex", updated.getName());
    }

    @Test
    void updatePetShouldReturnNotFoundWhenMissing() {
        when(petRepository.findById(99)).thenReturn(Optional.empty());

        ResponseEntity<?> response = petController.updatePet(99, new PetDTO());

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(petRepository, never()).save(any());
    }

    @Test
    void updatePetShouldReturnBadRequestWhenFails() {
        when(petRepository.findById(1)).thenReturn(Optional.of(pet));
        when(petRepository.save(any())).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<?> response = petController.updatePet(1, new PetDTO());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // ── deletePet ─────────────────────────────────────────────

    @Test
    void deletePetShouldReturnOkWhenExists() {
        when(petRepository.findById(1)).thenReturn(Optional.of(pet));

        ResponseEntity<?> response = petController.deletePet(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(petRepository).deleteById(1);
    }

    @Test
    void deletePetShouldReturnNotFoundWhenMissing() {
        when(petRepository.findById(99)).thenReturn(Optional.empty());

        ResponseEntity<?> response = petController.deletePet(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // ── searchPets ────────────────────────────────────────────

    @Test
    void searchPetsShouldReturnOk() {
        when(petRepository.findByStatus("available")).thenReturn(List.of(pet));

        ResponseEntity<List<PetDTO>> response =
                petController.searchPets(null, null, null, null, "available");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void searchPetsShouldReturnInternalServerErrorWhenFails() {
        when(petRepository.findByStatus("available")).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<List<PetDTO>> response =
                petController.searchPets(null, null, null, null, "available");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }
}
