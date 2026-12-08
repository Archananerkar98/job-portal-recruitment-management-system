
package com.JobPortal.Controller;

import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.JobPortal.DTO.AdminUserDTO;
import com.JobPortal.Service.AdminUserService;

@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    // Get All Users
    @GetMapping
    public List<AdminUserDTO> getAllUsers() {
        return adminUserService.getAllUsers();
    }

    // Get User By ID
    @GetMapping("/{id}")
    public AdminUserDTO getUserById(@PathVariable Long id) {
        return adminUserService.getUserById(id);
    }
    

 // Delete User
 @DeleteMapping("/{id}")
 public String deleteUser(@PathVariable Long id) {

     adminUserService.deleteUser(id);

     return "User deleted successfully";
 }

}
