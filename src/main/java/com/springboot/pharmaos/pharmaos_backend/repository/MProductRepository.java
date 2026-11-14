package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.MProductDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MProductRepository extends JpaRepository<MProductDetails, String> {
    List<MProductDetails> findByManufacturer_Userid(Integer manufacturerId);
    List<MProductDetails> findByCasnumber(String casnumber);
}
