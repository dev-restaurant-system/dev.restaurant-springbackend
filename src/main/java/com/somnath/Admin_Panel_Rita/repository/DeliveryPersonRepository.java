package com.somnath.Admin_Panel_Rita.repository;

import com.somnath.Admin_Panel_Rita.model.DeliveryPerson;
import com.somnath.Admin_Panel_Rita.model.DeliveryPersonStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DeliveryPersonRepository extends JpaRepository<DeliveryPerson, Long> {
    Optional<DeliveryPerson> findByPhone(String phone);
    List<DeliveryPerson> findByStatusAndIsAvailable(DeliveryPersonStatus status, boolean isAvailable);
}