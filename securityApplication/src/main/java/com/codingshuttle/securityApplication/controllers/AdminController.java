package com.codingshuttle.securityApplication.controllers;

import com.codingshuttle.securityApplication.dtos.UserInformationDto;
import com.codingshuttle.securityApplication.services.impl.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserInformationDto>> getUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

}
