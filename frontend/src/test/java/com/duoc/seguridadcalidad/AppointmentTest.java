package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentTest {

    @Test
    void shouldSetAndGetValues() {
        Appointment appt = new Appointment();

        appt.setId(1L);
        appt.setPatientId(2L);
        appt.setDate(LocalDate.now());
        appt.setTime(LocalTime.NOON);
        appt.setReason("Control");
        appt.setVeterinarian("Dr. Smith");

        assertEquals(1L, appt.getId());
        assertEquals(2L, appt.getPatientId());
        assertEquals("Control", appt.getReason());
        assertEquals("Dr. Smith", appt.getVeterinarian());
    }

    @Test
    void constructor_shouldAssignValues() {
        Appointment appt = new Appointment(
                1L, 2L, LocalDate.now(), LocalTime.NOON,
                "Vacuna", "Dr. House"
        );

        assertEquals(1L, appt.getId());
        assertEquals("Vacuna", appt.getReason());
    }
}
