package com.example.demo.listeners;

import com.example.demo.dtos.SyncEvent;
import com.example.demo.entities.Device;
import com.example.demo.entities.DeviceUserMapping;
import com.example.demo.entities.User;
import com.example.demo.repositories.DeviceRepository;
import com.example.demo.repositories.DeviceUserMappingRepository;
import com.example.demo.repositories.UserRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class SyncConsumer {

    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;
    private final DeviceUserMappingRepository mappingRepository;

    public SyncConsumer(DeviceRepository deviceRepository,
                        UserRepository userRepository,
                        DeviceUserMappingRepository mappingRepository) {
        this.deviceRepository = deviceRepository;
        this.userRepository = userRepository;
        this.mappingRepository = mappingRepository;
    }

    @RabbitListener(queues = "${sync.queue.name}")
    public void handle(SyncEvent event) {
        switch (event.entity()) {
            case "DEVICE" -> handleDevice(event);
            case "USER" -> handleUser(event);
            case "DEVICE_USER_MAPPING" -> handleMapping(event);
            default -> { /* ignore */ }
        }
    }

    private void handleDevice(SyncEvent e) {
        UUID id = e.id();
        switch (e.action()) {
            case "CREATED", "UPDATED" -> {
                String name = str(e.data().get("name"));
                int maxValue = toInt(e.data().get("max_value"));

                Device d = deviceRepository.findById(id).orElseGet(Device::new);
                d.setId(id);
                d.setName(name);
                d.setMaxValue(maxValue);
                deviceRepository.save(d);
            }
            case "DELETED" -> {
                mappingRepository.deleteByDeviceId(id);
                deviceRepository.deleteById(id);
            }
        }
    }

    private void handleUser(SyncEvent e) {
        UUID id = e.id();
        switch (e.action()) {
            case "CREATED", "UPDATED" -> {
                String username = str(e.data().get("username"));

                User u = userRepository.findById(id).orElseGet(User::new);
                u.setId(id);
                u.setUsername(username);
                userRepository.save(u);
            }
            case "DELETED" -> {
                mappingRepository.deleteByUserId(id);
                userRepository.deleteById(id);
            }
        }
    }

    private void handleMapping(SyncEvent e) {
        Map<String, Object> data = e.data();
        UUID deviceId = UUID.fromString(str(data.get("device_id")));
        UUID userId = UUID.fromString(str(data.get("user_id")));

        switch (e.action()) {
            case "MAPPED" -> mappingRepository.findByDeviceIdAndUserId(deviceId, userId)
                    .orElseGet(() -> mappingRepository.save(new DeviceUserMapping(deviceId, userId)));
            case "UNMAPPED" -> mappingRepository.findByDeviceIdAndUserId(deviceId, userId)
                    .ifPresent(mappingRepository::delete);
        }
    }

    private String str(Object v) { return v == null ? "" : v.toString(); }

    private int toInt(Object v) {
        if (v instanceof Number n) return n.intValue();
        if (v == null) return 0;
        return Integer.parseInt(v.toString());
    }
}
