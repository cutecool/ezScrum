package com.ezscrum.sprint.adapter.out.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ezscrum.sprint.adapter.out.persistence.entity.SprintEntity;

public interface SprintPoRepository extends JpaRepository<SprintEntity, Long> {

    List<SprintEntity> findByProjectIdOrderByIdAsc(long projectId);

    @Query("SELECT s FROM SprintEntity s WHERE s.projectId = :projectId "
            + "AND s.startDate >= :startDate AND s.endDate <= :endDate ORDER BY s.id ASC")
    List<SprintEntity> findDurationSprints(@Param("projectId") long projectId,
                                           @Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    Optional<SprintEntity> findFirstByProjectIdOrderByStartDateDescIdDesc(long projectId);

    @Query("SELECT s FROM SprintEntity s WHERE s.projectId = :projectId "
            + "AND s.startDate <= :endOfDay AND s.endDate >= :startOfDay "
            + "ORDER BY s.startDate DESC, s.id DESC")
    List<SprintEntity> findCurrentSprints(@Param("projectId") long projectId,
                                          @Param("startOfDay") LocalDateTime startOfDay,
                                          @Param("endOfDay") LocalDateTime endOfDay);
}
