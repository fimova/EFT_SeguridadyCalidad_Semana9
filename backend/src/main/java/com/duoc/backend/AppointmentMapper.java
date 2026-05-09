package com.duoc.backend;

public class AppointmentMapper {

    public static Appointment toEntity(AppointmentDTO dto) {
        Appointment a = new Appointment();
        a.setId(dto.getId());
        a.setPatientId(dto.getPatientId());
        a.setDate(dto.getDate());
        a.setTime(dto.getTime());
        a.setReason(dto.getReason());
        a.setVeterinarian(dto.getVeterinarian());
        return a;
    }

    public static AppointmentDTO toDTO(Appointment entity) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(entity.getId());
        dto.setPatientId(entity.getPatientId());
        dto.setDate(entity.getDate());
        dto.setTime(entity.getTime());
        dto.setReason(entity.getReason());
        dto.setVeterinarian(entity.getVeterinarian());
        return dto;
    }
}