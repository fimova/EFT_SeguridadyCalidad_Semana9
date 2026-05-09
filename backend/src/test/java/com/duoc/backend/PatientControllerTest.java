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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientControllerTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientController patientController;

    private Patient patient;
    private PatientDTO patientDTO;

    @BeforeEach
    void setUp() {
        patient = new Patient("Luna", "Dog", "Labrador", 4, "Ana");
        patient.setId(1);

        patientDTO = new PatientDTO(1, "Luna", "Dog", "Labrador", 4, "Ana");
    }

    // ── createPatient ─────────────────────────────────────────

    @Test
    void createPatientShouldReturnCreatedWhenSaveSucceeds() {
        when(patientRepository.save(any())).thenReturn(patient);

        ResponseEntity<?> response = patientController.createPatient(patientDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        PatientDTO responseDTO = (PatientDTO) response.getBody();
        assertNotNull(responseDTO);
        assertEquals("Luna", responseDTO.getName());

        verify(patientRepository).save(any());
    }

    @Test
    void createPatientShouldReturnBadRequestWhenSaveFails() {
        when(patientRepository.save(any())).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<?> response = patientController.createPatient(patientDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> error = (Map<String, String>) response.getBody();

        assertEquals("Error al registrar: DB down", error.get("message"));
    }

    // ── getAllPatients ───────────────────────────────────────

    @Test
    void getAllPatientsShouldReturnOkWithPatients() {
        List<Patient> patients = List.of(
                new Patient("Luna", "Dog", "Labrador", 4, "Ana"),
                new Patient("Milo", "Cat", "Siamese", 2, "Pedro")
        );

        when(patientRepository.findAll()).thenReturn(patients);

        ResponseEntity<List<PatientDTO>> response = patientController.getAllPatients();

        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<PatientDTO> body = response.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());
    }

    @Test
    void getAllPatientsShouldReturnInternalServerErrorWhenFails() {
        when(patientRepository.findAll()).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<List<PatientDTO>> response = patientController.getAllPatients();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    // ── getPatientById ───────────────────────────────────────

    @Test
    void getPatientByIdShouldReturnOkWhenExists() {
        when(patientRepository.findById(1)).thenReturn(Optional.of(patient));

        ResponseEntity<PatientDTO> response = patientController.getPatientById(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        PatientDTO dto = response.getBody();
        assertNotNull(dto);
        assertEquals("Luna", dto.getName());
    }

    @Test
    void getPatientByIdShouldReturnNotFoundWhenMissing() {
        when(patientRepository.findById(99)).thenReturn(Optional.empty());

        ResponseEntity<PatientDTO> response = patientController.getPatientById(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void getPatientByIdShouldReturnInternalServerErrorWhenFails() {
        when(patientRepository.findById(1)).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<PatientDTO> response = patientController.getPatientById(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }
}
