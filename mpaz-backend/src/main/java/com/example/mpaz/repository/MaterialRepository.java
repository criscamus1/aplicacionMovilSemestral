package com.example.mpaz.repository;

import com.example.mpaz.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    // SELECT * FROM materiales WHERE estado = ?
    List<Material> findByEstado(String estado);
}
