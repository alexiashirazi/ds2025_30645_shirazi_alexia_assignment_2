package com.example.demo.repositories;

import com.example.demo.entities.HourlyConsumption;
import com.example.demo.entities.HourlyConsumptionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumption, HourlyConsumptionId> {

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO hourly_consumption (device_id, hour_start, value_kwh)
        VALUES (:deviceId, :hourStart, :delta)
        ON CONFLICT (device_id, hour_start)
        DO UPDATE SET value_kwh = hourly_consumption.value_kwh + EXCLUDED.value_kwh
        """, nativeQuery = true)
    void upsertAdd(@Param("deviceId") UUID deviceId,
                   @Param("hourStart") Instant hourStart,
                   @Param("delta") double delta);

    @Query("""
        select h from HourlyConsumption h
        where h.deviceId = :deviceId
          and h.hourStart >= :from
          and h.hourStart < :to
        order by h.hourStart asc
        """)
    List<HourlyConsumption> findForRange(@Param("deviceId") UUID deviceId,
                                         @Param("from") Instant from,
                                         @Param("to") Instant to);

    @Query("""
        select h from HourlyConsumption h
        where h.deviceId in :deviceIds
          and h.hourStart >= :from
          and h.hourStart < :to
        """)
    List<HourlyConsumption> findForDevicesRange(@Param("deviceIds") List<UUID> deviceIds,
                                                @Param("from") Instant from,
                                                @Param("to") Instant to);
}
