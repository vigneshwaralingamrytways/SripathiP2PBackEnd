package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DoDetail;

@Repository
public interface DoDetailRepo extends JpaRepository<DoDetail, Long> {

    List<DoDetail> findByDoHdr_DoHdrId(Long doHdrId);
}