package com.tourism.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tourism.model.EnquiryModel;

@Repository
public interface EnquiryRepository  extends JpaRepository<EnquiryModel, Long>{

}
