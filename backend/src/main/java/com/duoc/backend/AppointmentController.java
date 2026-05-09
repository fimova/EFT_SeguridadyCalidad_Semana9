package com.duoc.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @PostMapping
    public ResponseEntity<?> createAppointment(@RequestBody AppointmentDTO dto) {
        try {
            if (dto.getPatientId() == null || !patientRepository.existsById(dto.getPatientId())) {
            return ResponseEntity.badRequest()
                    .body("Patient not found for patientId: " + dto.getPatientId());
            }
            Appointment appointment = AppointmentMapper.toEntity(dto);
            appointmentRepository.save(appointment);
            AppointmentDTO response = AppointmentMapper.toDTO(appointment);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

            //return ResponseEntity.ok("Appointment scheduled successfully");
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error al registrar: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
            //return ResponseEntity.badRequest().body("Error scheduling appointment: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<AppointmentDTO>> getAllAppointments() {
        try {
            List<Appointment> appointments = (List<Appointment>) appointmentRepository.findAll();

            List<AppointmentDTO> dtoList = appointments.stream()
                    .map(AppointmentMapper::toDTO)
                    .toList();

            return ResponseEntity.ok(dtoList);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentDTO> getAppointmentById(@PathVariable Integer id) {
        try {
            Optional<Appointment> appointment = appointmentRepository.findById(id);
            return appointment
                .map(AppointmentMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentDTO>> getAppointmentsForPatient(@PathVariable Integer patientId) {
        try {
            if (!patientRepository.existsById(patientId)) {
                return ResponseEntity.notFound().build();
            }
            List<Appointment> appointments = appointmentRepository.findByPatientId(patientId);

            List<AppointmentDTO> dtoList = appointments.stream()
                    .map(AppointmentMapper::toDTO)
                    .toList();
            return ResponseEntity.ok(dtoList);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAppointment(@PathVariable Integer id, @RequestBody AppointmentDTO dto) {
        try {
            if (!appointmentRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            if (dto.getPatientId() == null || !patientRepository.existsById(dto.getPatientId())) {
                return ResponseEntity.badRequest()
                        .body("Patient not found for patientId: " + dto.getPatientId());
            }
            Appointment appointment = AppointmentMapper.toEntity(dto);
            appointment.setId(id);
            appointmentRepository.save(appointment);
            return ResponseEntity.ok(AppointmentMapper.toDTO(appointment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating appointment: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAppointment(@PathVariable Integer id) {
        try {
            if (!appointmentRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            appointmentRepository.deleteById(id);
            return ResponseEntity.ok("Appointment deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error deleting appointment: " + e.getMessage());
        }
    }
}
