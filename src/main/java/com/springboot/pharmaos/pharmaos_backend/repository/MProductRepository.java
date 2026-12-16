package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.MProductDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.MProductDetailsId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MProductRepository extends JpaRepository<MProductDetails, MProductDetailsId> {
//    List<MProductDetails> findByManufacturer_Userid(String manufacturerId);
//    List<MProductDetails> findByCasnumber(String casnumber);

    List<MProductDetails> findByIdManufacturerid(String manufacturerId);
    List<MProductDetails> findByCasnumber(String casnumber);

}
