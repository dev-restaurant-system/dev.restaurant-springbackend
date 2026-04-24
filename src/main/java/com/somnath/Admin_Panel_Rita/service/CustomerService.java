package com.somnath.Admin_Panel_Rita.service;



import com.somnath.Admin_Panel_Rita.dto.customer.CustomerProfileUpdateRequest;
import com.somnath.Admin_Panel_Rita.dto.customer.CustomerRegisterRequest;
import com.somnath.Admin_Panel_Rita.model.Customer;
import com.somnath.Admin_Panel_Rita.model.CustomerStatus;
import com.somnath.Admin_Panel_Rita.repository.CustomerRepository;
import com.somnath.Admin_Panel_Rita.dto.CustomerDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<CustomerDto> getCustomerById(Long id) {
        return customerRepository.findById(id).map(this::convertToDto);
    }
    public Optional<CustomerDto> getCustomerByPhone(String phone) {
        return customerRepository.findByPhone(phone).map(this::convertToDto);
    }

    public Optional<CustomerDto> getCustomerByFirebaseUid(String firebaseUid) {
        return customerRepository.findByFirebaseUid(firebaseUid).map(this::convertToDto);
    }

    @Transactional
    public CustomerDto blockCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id " + id)); // Use a specific exception later

        customer.setStatus(CustomerStatus.BLOCKED);
        customerRepository.save(customer);
        return convertToDto(customer);
    }

    @Transactional
    public CustomerDto unblockCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id " + id)); // Use a specific exception later

        customer.setStatus(CustomerStatus.ACTIVE);
        customerRepository.save(customer);
        return convertToDto(customer);
    }

    @Transactional
    public CustomerDto registerCustomer(CustomerRegisterRequest registerRequest) {
        customerRepository.findByPhone(registerRequest.getPhoneNumber()).ifPresent(c -> {
            throw new RuntimeException("Customer with this phone number already exists.");
        });
        customerRepository.findByFirebaseUid(registerRequest.getFirebaseUid()).ifPresent(c -> {
            throw new RuntimeException("Customer with this Firebase UID already exists.");
        });

        Customer customer = new Customer();
        customer.setPhone(registerRequest.getPhoneNumber());
        customer.setFirebaseUid(registerRequest.getFirebaseUid());
        customer.setName(registerRequest.getName());
        customer.setAddress(registerRequest.getAddress());
        customer.setEmail(registerRequest.getEmail());
        customer.setStatus(CustomerStatus.ACTIVE);
        customer.setRole("CUSTOMER");
        customer.setLatitude(registerRequest.getLatitude() != null ? registerRequest.getLatitude() : 0.0);
        customer.setLongitude(registerRequest.getLongitude() != null ? registerRequest.getLongitude() : 0.0);

        Customer savedCustomer = customerRepository.save(customer);
        return convertToDto(savedCustomer);
    }
    @Transactional
    public Optional<CustomerDto> updateCustomerProfile(Long customerId, CustomerProfileUpdateRequest updateRequest) {
        return customerRepository.findById(customerId)
                .map(customer -> {
                    if (updateRequest.getAddress() != null) {
                        customer.setAddress(updateRequest.getAddress());
                    }
                    // Handle empty string for backupPhoneNumber by setting it to null
                    if (updateRequest.getBackupPhoneNumber() != null && !updateRequest.getBackupPhoneNumber().isEmpty()) {
                        customer.setBackupPhoneNumber(updateRequest.getBackupPhoneNumber());
                    } else if (updateRequest.getBackupPhoneNumber() != null && updateRequest.getBackupPhoneNumber().isEmpty()) {
                        customer.setBackupPhoneNumber(null); // Clear if explicitly sent as empty
                    }

                    if (updateRequest.getLatitude() != null) {
                        customer.setLatitude(updateRequest.getLatitude());
                    }
                    if (updateRequest.getLongitude() != null) {
                        customer.setLongitude(updateRequest.getLongitude());
                    }

                    Customer updatedCustomer = customerRepository.save(customer);
                    return convertToDto(updatedCustomer);
                });
    }



    private CustomerDto convertToDto(Customer customer) {
        CustomerDto dto = new CustomerDto();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setAddress(customer.getAddress());
        dto.setStatus(customer.getStatus());
        dto.setBackupPhoneNumber(customer.getBackupPhoneNumber());
        dto.setLatitude(customer.getLatitude());
        dto.setLongitude(customer.getLongitude());
        return dto;
    }

}