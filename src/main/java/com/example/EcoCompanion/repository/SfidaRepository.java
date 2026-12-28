package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.Sfida;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SfidaRepository extends JpaRepository<Sfida, Long> {

  List<Sfida> findAllByOrderByCreataIlDesc();
}
