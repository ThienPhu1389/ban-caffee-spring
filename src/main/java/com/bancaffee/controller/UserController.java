package com.bancaffee.controller;

import com.bancaffee.dto.ChangePasswordForm;
import com.bancaffee.dto.EditProfileForm;
import com.bancaffee.dto.RegisterForm;
import com.bancaffee.model.Customer;
import com.bancaffee.model.CustomerDetail;
import com.bancaffee.repository.CustomerDetailRepository;
import com.bancaffee.repository.CustomerRepository;
import com.bancaffee.service.UserService;
import com.bancaffee.util.SessionHelper;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final CustomerRepository customerRepository;
    private final CustomerDetailRepository detailRepository;
    private final PasswordEncoder encoder;

    public UserController(UserService userService, CustomerRepository customerRepository, CustomerDetailRepository detailRepository, PasswordEncoder encoder) {
        this.userService = userService;
        this.customerRepository = customerRepository;
        this.detailRepository = detailRepository;
        this.encoder = encoder;
    }

    @GetMapping("/login")
    public String login() { return "user/login"; }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam("userName") String userName,
                              @RequestParam("password") String password,
                              @RequestParam(value = "rememberMe", required = false) String rememberMe,
                              HttpSession session,
                              Model model) {
        Customer customer = userService.login(userName, password);
        if (customer != null) {
            SessionHelper.login(session, customer);
            if (rememberMe != null) {
                session.setMaxInactiveInterval(60 * 60 * 24 * 7);
            }
            return "redirect:/";
        }
        model.addAttribute("error", "Tên đăng nhập hoặc mật khẩu không chính xác");
        return "user/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) { session.invalidate(); return "redirect:/"; }

    @GetMapping("/register")
    public String register(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "user/register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("registerForm") RegisterForm registerForm,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (result.hasErrors()) {
            return "user/register";
        }

        try {
            String id = userService.register(registerForm);
            redirectAttributes.addFlashAttribute("registerSuccess", "Đăng ký thành công! ID của bạn là: " + id);
            return "redirect:/user/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "user/register";
        } catch (Exception ex) {
            Throwable root = ex;
            while (root.getCause() != null) {
                root = root.getCause();
            }
            model.addAttribute("error", "Không thể đăng ký: " + root.getMessage());
            return "user/register";
        }
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        String userId = SessionHelper.getCustomerId(session);
        if (userId == null) return "redirect:/user/login";
        CustomerDetail detail = detailRepository.findByEmailOrCustomerId(userId, userId).orElse(null);
        if (detail == null) return "redirect:/user/login";
        model.addAttribute("user", detail);
        return "user/profile";
    }

    @GetMapping("/edit-profile")
    public String editProfile(HttpSession session, Model model) {
        String userId = SessionHelper.getCustomerId(session);
        if (userId == null) return "redirect:/user/login";
        CustomerDetail detail = detailRepository.findById(userId).orElse(null);
        if (detail == null) return "error/404";
        EditProfileForm form = new EditProfileForm();
        form.setFullName(detail.getFullName());
        form.setAddress(detail.getAddr());
        form.setPhone(detail.getPhoneNum());
        form.setEmail(detail.getEmail());
        form.setIdNumber(detail.getIdNumber());
        form.setGender(detail.getGender());
        model.addAttribute("editProfileForm", form);
        return "user/edit-profile";
    }

    @PostMapping("/edit-profile")
    public String editProfileSubmit(@Valid @ModelAttribute("editProfileForm") EditProfileForm editProfileForm,
                                    BindingResult result,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        if (result.hasErrors()) {
            return "user/edit-profile";
        }

        String userId = SessionHelper.getCustomerId(session);
        if (userId == null) return "redirect:/user/login";

        try {
            userService.updateProfile(userId, editProfileForm);
            customerRepository.findById(userId).ifPresent(customer -> SessionHelper.login(session, customer));
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hồ sơ thành công!");
            return "redirect:/user/profile";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "user/edit-profile";
        }
    }

    @GetMapping("/change-password")
    public String changePassword(Model model, HttpSession session) {
        if (!SessionHelper.isLoggedIn(session)) return "redirect:/user/login";
        model.addAttribute("changePasswordForm", new ChangePasswordForm());
        return "user/change-password";
    }

    @PostMapping("/change-password")
    public String changePasswordSubmit(@Valid @ModelAttribute ChangePasswordForm changePasswordForm, BindingResult result, HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) return "user/change-password";
        if (!changePasswordForm.getNewPassword().equals(changePasswordForm.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "notMatch", "Mật khẩu xác nhận không khớp.");
            return "user/change-password";
        }
        String userId = SessionHelper.getCustomerId(session);
        if (userId == null) return "redirect:/user/login";
        Customer customer = customerRepository.findById(userId).orElse(null);
        if (customer == null) return "redirect:/user/login";
        if (!userService.passwordMatches(changePasswordForm.getOldPassword(), customer.getPassword())) {
            result.rejectValue("oldPassword", "wrong", "Mật khẩu hiện tại không chính xác.");
            return "user/change-password";
        }
        customer.setPassword(encoder.encode(changePasswordForm.getNewPassword()));
        customerRepository.save(customer);
        redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công!");
        return "redirect:/user/profile";
    }
}
