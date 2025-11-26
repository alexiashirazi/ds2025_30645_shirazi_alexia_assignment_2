package com.example.demo.repositories;

import com.example.demo.entities.Device;
import com.example.demo.entities.DeviceUserMapping;
import com.example.demo.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceUserMappingRepository extends JpaRepository<DeviceUserMapping, UUID> {

    List<DeviceUserMapping> findByDevice(Device device);

    List<DeviceUserMapping> findByUser(User user);

    Optional<DeviceUserMapping> findByDeviceAndUser(Device device, User user);

    @Transactional
    @Modifying
    @Query("DELETE FROM DeviceUserMapping d WHERE d.user.id = :userId")
    void deleteByUserId(@Param("userId") UUID userId);

}
