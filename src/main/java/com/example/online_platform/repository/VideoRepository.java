package com.example.online_platform.repository;

import com.example.online_platform.entity.VideoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<VideoEntity, Long> {
    List<VideoEntity> findByModuleIdOrderByOrderIndexAsc(Long moduleId);
}
