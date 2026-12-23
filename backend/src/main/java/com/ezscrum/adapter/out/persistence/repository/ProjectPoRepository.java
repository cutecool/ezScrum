package com.ezscrum.adapter.out.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.adapter.out.persistence.entity.ProjectEntity;

public interface ProjectPoRepository extends JpaRepository<ProjectEntity, Long> {

    Optional<ProjectEntity> findByName(String name);
}
