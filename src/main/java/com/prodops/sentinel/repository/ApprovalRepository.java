package com.prodops.sentinel.repository;

import com.prodops.sentinel.entity.ApprovalEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalRepository extends JpaRepository<ApprovalEntity, String> {}
