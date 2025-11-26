package com.example.demo.services;

import com.example.demo.dtos.DeviceDTO;
import com.example.demo.dtos.DeviceDetailsDTO;
import com.example.demo.dtos.builders.DeviceBuilder;
import com.example.demo.entities.Device;
import com.example.demo.entities.DeviceUserMapping;
import com.example.demo.entities.User;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.repositories.DeviceRepository;
import com.example.demo.repositories.DeviceUserMappingRepository;
import com.example.demo.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ReflectionUtils;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;
    private final DeviceUserMappingRepository deviceUserMappingRepository;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository, UserRepository userRepository, DeviceUserMappingRepository deviceUserMappingRepository) {
        this.deviceRepository = deviceRepository;
        this.userRepository = userRepository;
        this.deviceUserMappingRepository = deviceUserMappingRepository;
    }

    public List<DeviceDTO> findDevices() {
        List<Device> userList = deviceRepository.findAll();
        return userList.stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    public DeviceDetailsDTO findDeviceById(UUID id) {
        Optional<Device> userOptional = deviceRepository.findById(id);
        if (!userOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }
        return DeviceBuilder.toDeviceDetailsDTO(userOptional.get());
    }

    public UUID insert(DeviceDetailsDTO deviceDTO) {
        Device device = DeviceBuilder.toEntity(deviceDTO);
        device = deviceRepository.save(device);
        LOGGER.debug("User with id {} was inserted in db", device.getId());
        return device.getId();
    }

    public DeviceDetailsDTO update(UUID id, DeviceDetailsDTO deviceDTO) {
        Optional<Device> deviceOptional = deviceRepository.findById(id);
        if (!deviceOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }
        Device device = deviceOptional.get();
        device.setName(deviceDTO.getName());
        device.setMax_value(deviceDTO.getMax_value());
        device.setDescription(deviceDTO.getDescription());
        deviceRepository.save(device);
        return deviceDTO;
    }

    public DeviceDetailsDTO patch(UUID id, Map<String, Object> updates) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id));

        updates.forEach((key, value) -> {
            Field field = ReflectionUtils.findField(Device.class, key);
            if (field != null) {
                field.setAccessible(true);
                ReflectionUtils.setField(field, device, value);
            }
        });

        deviceRepository.save(device);
        return DeviceBuilder.toDeviceDetailsDTO(device);
    }

    public void delete(UUID id) {
        Device user = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id));
        deviceRepository.delete(user);
    }

    public void mapDeviceToUser(UUID deviceId, UUID userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device with id: " + deviceId + " not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with id: " + userId + " not found"));
        if( deviceUserMappingRepository.findByDeviceAndUser(device, user).isPresent()) {
            LOGGER.error("Mapping between device {} and user {} already exists", deviceId, userId);
            throw new IllegalArgumentException("Mapping between device " + deviceId + " and user " + userId + " already exists.");
        }
        DeviceUserMapping mapping = new DeviceUserMapping(device, user);
        deviceUserMappingRepository.save(mapping);
        LOGGER.debug("Mapped device {} to user {}", deviceId, userId);
    }

    public List<User> getUsersForDevice(UUID deviceId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device with id: " + deviceId + " not found"));

        return deviceUserMappingRepository.findByDevice(device)
                .stream()
                .map(DeviceUserMapping::getUser)
                .collect(Collectors.toList());
    }

    public List<Device> getDevicesForUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with id: " + userId + " not found"));

        return deviceUserMappingRepository.findByUser(user)
                .stream()
                .map(DeviceUserMapping::getDevice)
                .collect(Collectors.toList());
    }

    public void unmapDeviceFromUser(UUID deviceId, UUID userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device with id: " + deviceId + " not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with id: " + userId + " not found"));

        DeviceUserMapping mapping = deviceUserMappingRepository.findByDeviceAndUser(device, user)
                .orElseThrow(() -> new ResourceNotFoundException("Mapping between device and user not found"));

        deviceUserMappingRepository.delete(mapping);
        LOGGER.debug("Unmapped device {} from user {}", deviceId, userId);
    }
}
