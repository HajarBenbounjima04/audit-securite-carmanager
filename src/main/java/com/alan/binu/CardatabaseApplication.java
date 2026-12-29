package com.alan.binu;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.alan.binu.domain.Car;
import com.alan.binu.domain.CarRepository;
import com.alan.binu.domain.Owner;
import com.alan.binu.domain.OwnerRepository;
import com.alan.binu.domain.User;
import com.alan.binu.domain.UserRepository;

@SpringBootApplication
public class CardatabaseApplication {
	@Autowired	
	private CarRepository repository;

	@Autowired	
	private OwnerRepository orepository;

	@Autowired	
	private UserRepository urepository;	
	
	public static void main(String[] args) {
		SpringApplication.run(CardatabaseApplication.class, args);
	}
	
	@Bean
	CommandLineRunner runner() {
		return args -> {
			Owner owner1 = new Owner("John" , "Johnson");
			Owner owner2 = new Owner("Mary" , "Robinson");
			orepository.save(owner1);
			orepository.save(owner2);
			
			repository.save(new Car("Ford", "Mustang", "Red", "ADF-1121", 2017, 59000, owner1));
			repository.save(new Car("Nissan", "Leaf", "White", "SSJ-3002", 2014, 29000, owner2));
			repository.save(new Car("Toyota", "Prius", "Silver", "KKO-0212", 2018, 39000, owner2));

			// Mots de passe forts (politique : majuscule, minuscule, chiffre, symbole, 14+ caractères)
			// Hash générés avec BCryptPasswordEncoder(12) — coût renforcé par rapport à l'original (coût 4)
			urepository.save(new User("user", "$2a$12$XDzy6CiTAywOI70hEfZxweoCA1mkrQ5usgDMSMELSC79WysCzwTJ6", "USER", owner1));
			urepository.save(new User("user2", new BCryptPasswordEncoder(12).encode("user2Pass!"), "USER", owner2));
			urepository.save(new User("admin", "$2a$12$uKh57lQIB8iIH6sH/uXr1ugVR3YpI9iZOQ3OQ5AetgogNp6eGB.py", "ADMIN"));
		};
	}	
}
