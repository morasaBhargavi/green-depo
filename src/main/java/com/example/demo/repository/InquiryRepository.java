package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Consumer;
import com.example.demo.model.Farmer;
import com.example.demo.model.Inquiry;

@Repository
public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    List<Inquiry> findByFarmerOrderByCreatedAtDesc(Farmer farmer);

    List<Inquiry> findByConsumerOrderByCreatedAtDesc(Consumer consumer);

    long countByFarmerAndReadByFarmerFalse(Farmer farmer);
}
