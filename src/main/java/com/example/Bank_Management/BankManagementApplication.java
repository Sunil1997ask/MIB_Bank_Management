package com.example.Bank_Management;

import com.example.Bank_Management.Entity.Role;
import com.example.Bank_Management.Repository.RoleRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.util.Arrays;

@SpringBootApplication(scanBasePackages = "com.example.Bank_Management")
public class BankManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankManagementApplication.class, args);
	}
	@Bean
	ApplicationRunner initRoles(RoleRepository roleRepository) {
		return args -> {
			if (roleRepository.count() == 0) {
				Role customerRole = new Role();
				customerRole.setName("ROLE_CUSTOMER");

				Role staffRole = new Role();
				staffRole.setName("ROLE_BANK_STAFF");

				Role managerRole = new Role();
				managerRole.setName("ROLE_BANK_MANAGER");

				roleRepository.saveAll(Arrays.asList(customerRole, staffRole, managerRole));
				System.out.println("Roles added to database");
			}
		};
	}
}