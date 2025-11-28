package com.example.demo.repositories;

import com.example.demo.entities.DeviceUserMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceUserMappingRepository extends JpaRepository<DeviceUserMapping, UUID> {
    List<DeviceUserMapping> findByUserId(UUID userId);
    Optional<DeviceUserMapping> findByDeviceIdAndUserId(UUID deviceId, UUID userId);
    void deleteByUserId(UUID userId);
    void deleteByDeviceId(UUID deviceId);
}
