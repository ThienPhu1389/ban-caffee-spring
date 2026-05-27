package com.bancaffee.service;

import com.bancaffee.dto.EditProfileForm;
import com.bancaffee.dto.RegisterForm;
import com.bancaffee.model.Customer;
import com.bancaffee.model.CustomerDetail;
import com.bancaffee.repository.CustomerDetailRepository;
import com.bancaffee.repository.CustomerRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class UserService {
    private static final String ACTIVE_STATUS = "Hoạt động";
    private static final String DEFAULT_AVATAR = "/img/avatar-fb.jpg";

    private final CustomerRepository customerRepository;
    private final CustomerDetailRepository detailRepository;
    private final PasswordEncoder encoder;

    @PersistenceContext
    private EntityManager entityManager;

    public UserService(CustomerRepository customerRepository, CustomerDetailRepository detailRepository, PasswordEncoder encoder) {
        this.customerRepository = customerRepository;
        this.detailRepository = detailRepository;
        this.encoder = encoder;
    }

    public Customer login(String username, String rawPassword) {
        String normalizedUsername = normalize(username);
        if (normalizedUsername == null || rawPassword == null) {
            return null;
        }

        return customerRepository.findByUserName(normalizedUsername)
                .filter(c -> ACTIVE_STATUS.equalsIgnoreCase(normalize(c.getStatus())))
                .filter(c -> passwordMatches(rawPassword, c.getPassword()))
                .orElse(null);
    }

    public boolean passwordMatches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }

        // Hỗ trợ cả mật khẩu đã mã hóa BCrypt và mật khẩu plain text trong dữ liệu cũ.
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            return encoder.matches(rawPassword, storedPassword);
        }

        return storedPassword.equals(rawPassword);
    }

    @Transactional
    public String register(RegisterForm form) {
        String email = normalizeLower(form.getEmail());
        String password = normalize(form.getPassword());
        String fullname = normalize(form.getFullname());
        String address = normalize(form.getAddress());
        String phone = onlyDigits(form.getPhone());
        String idNumber = onlyDigits(form.getCccd());
        String gender = normalize(form.getGender());

        validateRegisterData(email, password, fullname, phone, idNumber, gender);

        String newId = generateUniqueCustomerId();

        // Dùng native SQL cho luồng đăng ký để khớp tuyệt đối với database StoreManageMent.bacpac.
        // Cách này tránh lỗi mapping @MapsId/CHAR khi insert Customer và CustomerDetail cùng lúc.
        entityManager.createNativeQuery("""
                        INSERT INTO customers.Customer(CustomerId, UserName, [Password], Status)
                        VALUES (:customerId, :userName, :password, :status)
                        """)
                .setParameter("customerId", newId)
                .setParameter("userName", email)
                .setParameter("password", encoder.encode(password))
                .setParameter("status", ACTIVE_STATUS)
                .executeUpdate();

        entityManager.createNativeQuery("""
                        INSERT INTO customers.CustomerDetail(CustomerId, FullName, IdNumber, Gender, PhoneNum, Email, Avatar, Addr)
                        VALUES (:customerId, :fullName, :idNumber, :gender, :phoneNum, :email, :avatar, :addr)
                        """)
                .setParameter("customerId", newId)
                .setParameter("fullName", fullname)
                .setParameter("idNumber", idNumber)
                .setParameter("gender", gender)
                .setParameter("phoneNum", phone)
                .setParameter("email", email)
                .setParameter("avatar", DEFAULT_AVATAR)
                .setParameter("addr", address)
                .executeUpdate();

        entityManager.flush();
        return newId;
    }

    /**
     * Giữ lại hàm cũ để các chỗ gọi cũ vẫn chạy.
     */
    @Transactional
    public String register(String email, String password, String fullname, String address, String phone, String cccd) {
        RegisterForm form = new RegisterForm();
        form.setEmail(email);
        form.setPassword(password);
        form.setFullname(fullname);
        form.setAddress(address);
        form.setPhone(phone);
        form.setCccd(cccd);
        return register(form);
    }

    @Transactional
    public CustomerDetail updateProfile(String customerId, EditProfileForm form) {
        String id = normalize(customerId);
        if (id == null) {
            throw new IllegalArgumentException("Phiên đăng nhập không hợp lệ.");
        }

        CustomerDetail detail = detailRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin khách hàng."));

        String email = normalizeLower(form.getEmail());
        String fullName = normalize(form.getFullName());
        String phone = onlyDigits(form.getPhone());
        String address = normalize(form.getAddress());
        String idNumber = onlyDigits(form.getIdNumber());
        String gender = normalize(form.getGender());

        validateProfileData(id, email, fullName, phone, idNumber, gender);

        detail.setFullName(fullName);
        detail.setPhoneNum(phone);
        detail.setAddr(address);
        detail.setEmail(email);
        detail.setIdNumber(idNumber);
        detail.setGender(gender);
        detailRepository.save(detail);

        // Database có trigger đồng bộ UserName khi Email đổi, nhưng cập nhật thêm trong JPA để session/logic nhất quán.
        Customer customer = detail.getCustomer();
        if (customer != null && email != null && !email.equalsIgnoreCase(customer.getUserName())) {
            customer.setUserName(email);
            customerRepository.save(customer);
        }

        return detail;
    }

    private void validateRegisterData(String email, String password, String fullname, String phone, String idNumber, String gender) {
        if (email == null || password == null || fullname == null || phone == null) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ email, mật khẩu, họ tên và số điện thoại.");
        }
        validateCommonCustomerData(email, fullname, phone, idNumber, gender);
        if (password.length() < 6 || password.length() > 50) {
            throw new IllegalArgumentException("Mật khẩu phải từ 6 đến 50 ký tự.");
        }
        if (customerRepository.existsByUserName(email) || detailRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email này đã được đăng ký.");
        }
        if (detailRepository.existsByPhoneNum(phone)) {
            throw new IllegalArgumentException("Số điện thoại này đã được sử dụng.");
        }
        if (idNumber != null && detailRepository.existsByIdNumber(idNumber)) {
            throw new IllegalArgumentException("CMND/CCCD này đã được sử dụng.");
        }
    }

    private void validateProfileData(String customerId, String email, String fullName, String phone, String idNumber, String gender) {
        if (email == null || fullName == null || phone == null) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ email, họ tên và số điện thoại.");
        }
        validateCommonCustomerData(email, fullName, phone, idNumber, gender);
        if (detailRepository.existsByEmailAndCustomerIdNot(email, customerId) || customerRepository.existsByUserName(email)) {
            Customer current = customerRepository.findById(customerId).orElse(null);
            if (current == null || !email.equalsIgnoreCase(current.getUserName())) {
                throw new IllegalArgumentException("Email này đã được khách hàng khác sử dụng.");
            }
        }
        if (detailRepository.existsByPhoneNumAndCustomerIdNot(phone, customerId)) {
            throw new IllegalArgumentException("Số điện thoại này đã được khách hàng khác sử dụng.");
        }
        if (idNumber != null && detailRepository.existsByIdNumberAndCustomerIdNot(idNumber, customerId)) {
            throw new IllegalArgumentException("CMND/CCCD này đã được khách hàng khác sử dụng.");
        }
    }

    private void validateCommonCustomerData(String email, String fullName, String phone, String idNumber, String gender) {
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Email không đúng định dạng.");
        }
        if (email.length() > 50) {
            throw new IllegalArgumentException("Email không được quá 50 ký tự.");
        }
        if (fullName.length() > 50) {
            throw new IllegalArgumentException("Họ tên không được quá 50 ký tự.");
        }
        if (!phone.matches("0[0-9]{9}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm 10 số và bắt đầu bằng 0.");
        }
        if (idNumber != null && !idNumber.matches("[0-9]{9,11}")) {
            throw new IllegalArgumentException("CMND/CCCD phải gồm 9 đến 11 số theo cấu trúc database.");
        }
        if (gender != null && !gender.matches("Nam|Nữ|Khác")) {
            throw new IllegalArgumentException("Giới tính không hợp lệ.");
        }
    }

    private String generateUniqueCustomerId() {
        // CustomerId trong database là CHAR(10). Dữ liệu mẫu dùng dạng US + 8 chữ số.
        for (int i = 0; i < 200; i++) {
            String candidate = "US" + String.format("%08d", ThreadLocalRandom.current().nextInt(0, 100_000_000));
            if (!customerRepository.existsById(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Không tạo được mã khách hàng, vui lòng thử lại.");
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeLower(String value) {
        String normalized = normalize(value);
        return normalized == null ? null : normalized.toLowerCase();
    }

    private String onlyDigits(String value) {
        String normalized = normalize(value);
        return normalized == null ? null : normalized.replaceAll("\\D", "");
    }
}
