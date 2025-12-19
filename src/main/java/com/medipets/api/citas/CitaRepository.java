package com.medipets.api.citas;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByMascotaClienteId(Long clienteId);
    List<Cita> findByVeterinarioId(Long veterinarioId);
}
