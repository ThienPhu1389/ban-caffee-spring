package com.bancaffee.repository;

import com.bancaffee.model.CustomerDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerDetailRepository extends JpaRepository<CustomerDetail, String> {
    Optional<CustomerDetail> findByEmailOrCustomerId(String email, String customerId);
    Optional<CustomerDetail> findByEmail(String email);

    boolean existsByEmail(String email);
    boolean existsByPhoneNum(String phoneNum);
    boolean existsByIdNumber(String idNumber);

    boolean existsByEmailAndCustomerIdNot(String email, String customerId);
    boolean existsByPhoneNumAndCustomerIdNot(String phoneNum, String customerId);
    boolean existsByIdNumberAndCustomerIdNot(String idNumber, String customerId);
}
