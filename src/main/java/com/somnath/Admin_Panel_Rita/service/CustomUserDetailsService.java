package com.somnath.Admin_Panel_Rita.service;

import com.somnath.Admin_Panel_Rita.model.AdminUser;
import com.somnath.Admin_Panel_Rita.model.Customer;
import com.somnath.Admin_Panel_Rita.model.DeliveryPerson;
import com.somnath.Admin_Panel_Rita.repository.AdminUserRepository;
import com.somnath.Admin_Panel_Rita.repository.CustomerRepository;
import com.somnath.Admin_Panel_Rita.repository.DeliveryPersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    private AdminUserRepository adminUserRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private DeliveryPersonRepository deliveryPersonRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.debug("Attempting to load user by username or phone: {}", username);

        Optional<AdminUser> adminUser = adminUserRepository.findByUsername(username);
        if (adminUser.isPresent()) {
            logger.info("Found user '{}' in AdminUserRepository.", username);
            return adminUser.get();
        }


        Optional<Customer> customer = customerRepository.findByPhone(username);
        if (customer.isPresent()) {
            logger.info("Found user '{}' in CustomerRepository.", username);
            return customer.get();
        }
        Optional<DeliveryPerson> deliveryPerson = deliveryPersonRepository.findByPhone(username);
        if (deliveryPerson.isPresent()) {
            logger.info("Found user '{}' in DeliveryPersonRepository.", username);
            return deliveryPerson.get();
        }

        logger.warn("User not found in any repository for username/phone: {}", username);
        throw new UsernameNotFoundException("User not found with username/phone: " + username);
    }
}