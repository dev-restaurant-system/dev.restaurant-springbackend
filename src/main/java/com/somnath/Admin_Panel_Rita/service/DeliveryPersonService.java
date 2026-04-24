package com.somnath.Admin_Panel_Rita.service;

import com.somnath.Admin_Panel_Rita.dto.delivery.DeliveryPersonDto;
import com.somnath.Admin_Panel_Rita.dto.delivery.DeliveryPersonRegistrationRequest;
import com.somnath.Admin_Panel_Rita.model.DeliveryPerson;
import com.somnath.Admin_Panel_Rita.model.DeliveryPersonStatus;
import com.somnath.Admin_Panel_Rita.repository.DeliveryPersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeliveryPersonService {

    @Autowired
    private DeliveryPersonRepository deliveryPersonRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public DeliveryPersonDto register(DeliveryPersonRegistrationRequest request) {
        deliveryPersonRepository.findByPhone(request.getPhone()).ifPresent(dp -> {
            throw new RuntimeException("Phone number is already registered.");
        });

        DeliveryPerson person = new DeliveryPerson();
        person.setName(request.getName());
        person.setPhone(request.getPhone());
        person.setPassword(passwordEncoder.encode(request.getPassword()));
        person.setStatus(DeliveryPersonStatus.PENDING_APPROVAL);
        person.setAvailable(false);
        person.setRole("DELIVERY");

        DeliveryPerson savedPerson = deliveryPersonRepository.save(person);
        return convertToDto(savedPerson);
    }

    @Transactional
    public DeliveryPersonDto approveDeliveryPerson(Long personId) {
        DeliveryPerson person = deliveryPersonRepository.findById(personId)
                .orElseThrow(() -> new RuntimeException("Delivery person not found with ID: " + personId));
        person.setStatus(DeliveryPersonStatus.APPROVED);
        DeliveryPerson savedPerson = deliveryPersonRepository.save(person);
        return convertToDto(savedPerson);
    }
    @Transactional
    public void deleteDeliveryPerson(Long personId) {
        if (!deliveryPersonRepository.existsById(personId)) {
            throw new RuntimeException("Delivery person not found with ID: " + personId);
        }
        deliveryPersonRepository.deleteById(personId);
    }

    public List<DeliveryPersonDto> getAllDeliveryPeople() {
        return deliveryPersonRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<DeliveryPersonDto> getAvailableDeliveryPeople() {
        return deliveryPersonRepository.findByStatusAndIsAvailable(DeliveryPersonStatus.APPROVED, true)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public DeliveryPersonDto getAuthenticatedDeliveryPersonProfile() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof DeliveryPerson) {
            DeliveryPerson deliveryPerson = (DeliveryPerson) principal;
            return convertToDto(deliveryPerson);
        }
        throw new RuntimeException("Authenticated user cannot be cast to DeliveryPerson");
    }


    @Transactional
    public DeliveryPersonDto updateAvailability(boolean isAvailable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        DeliveryPerson person = deliveryPersonRepository.findByPhone(username)
                .orElseThrow(() -> new UsernameNotFoundException("Delivery person not found: " + username));

        person.setAvailable(isAvailable);

        DeliveryPerson updatedPerson = deliveryPersonRepository.save(person);
        return convertToDto(updatedPerson);
    }

    public DeliveryPersonDto convertToDto(DeliveryPerson person) {
        DeliveryPersonDto dto = new DeliveryPersonDto();
        dto.setId(person.getId());
        dto.setName(person.getName());
        dto.setPhone(person.getPhone());
        dto.setStatus(person.getStatus());
        dto.setAvailable(person.isAvailable());
        dto.setRole(person.getRole());

        return dto;
    }
}