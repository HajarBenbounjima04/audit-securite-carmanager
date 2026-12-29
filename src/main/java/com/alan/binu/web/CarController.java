package com.alan.binu.web;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Valid;
import javax.validation.Validator;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.alan.binu.domain.Car;
import com.alan.binu.domain.CarRepository;
import com.alan.binu.domain.Owner;
import com.alan.binu.domain.User;
import com.alan.binu.domain.UserRepository;

@RestController
@RequestMapping("/api/cars")
@Transactional
public class CarController {

  private final CarRepository carRepository;
  private final UserRepository userRepository;
  private final Validator validator;

  public CarController(CarRepository carRepository, UserRepository userRepository, Validator validator) {
    this.carRepository = carRepository;
    this.userRepository = userRepository;
    this.validator = validator;
  }

  @GetMapping
  @Transactional(readOnly = true)
  public Map<String, Object> getCars() {
    boolean admin = isAdmin();
    Owner ownOwner = admin ? null : getCurrentUserOwner();
    List<Map<String, Object>> cars = new ArrayList<>();
    for (Car car : carRepository.findAll()) {
      if (admin || belongsTo(car, ownOwner)) {
        cars.add(carResource(car));
      }
    }
    return collection("cars", cars);
  }

  @GetMapping("/{id}")
  @Transactional(readOnly = true)
  public Map<String, Object> getCar(@PathVariable Long id) {
    Car car = carRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found"));
    if (!isAdmin() && !belongsTo(car, getCurrentUserOwner())) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to access this vehicle");
    }
    return carResource(car);
  }

  @PostMapping
  public ResponseEntity<Map<String, Object>> createCar(@Valid @RequestBody Car car) {
    car.setId(0L);
    Car saved = carRepository.save(car);
    return ResponseEntity.status(HttpStatus.CREATED).body(carResource(saved));
  }

  @PutMapping("/{id}")
  public Map<String, Object> replaceCar(@PathVariable Long id, @Valid @RequestBody Car car) {
    if (!carRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found");
    }
    car.setId(id);
    return carResource(carRepository.save(car));
  }

  @PatchMapping("/{id}")
  public Map<String, Object> updateCar(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
    Car car = carRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found"));
    for (Map.Entry<String, Object> update : updates.entrySet()) {
      String value = update.getKey();
      Object field = update.getValue();
      switch (value) {
        case "brand": car.setBrand(asString(value, field)); break;
        case "model": car.setModel(asString(value, field)); break;
        case "color": car.setColor(asString(value, field)); break;
        case "registerNumber": car.setRegisterNumber(asString(value, field)); break;
        case "year": car.setYear(asInteger(value, field)); break;
        case "price": car.setPrice(asInteger(value, field)); break;
        default: throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported vehicle field: " + value);
      }
    }
    Set<ConstraintViolation<Car>> violations = validator.validate(car);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
    return carResource(carRepository.save(car));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCar(@PathVariable Long id) {
    if (!carRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found");
    }
    carRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }

  private Owner getCurrentUserOwner() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    User user = userRepository.findByUsername(authentication.getName());
    if (user == null) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No account is associated with this session");
    }
    return user.getOwner();
  }

  private boolean isAdmin() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    return authentication.getAuthorities().stream()
        .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
  }

  private boolean belongsTo(Car car, Owner owner) {
    return owner != null && car.getOwner() != null && car.getOwner().getOwnerid() == owner.getOwnerid();
  }

  private String asString(String field, Object value) {
    if (value instanceof String) {
      return (String) value;
    }
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must be a string");
  }

  private int asInteger(String field, Object value) {
    try {
      return Integer.parseInt(String.valueOf(value));
    } catch (NumberFormatException exception) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must be an integer");
    }
  }

  private Map<String, Object> carResource(Car car) {
    Map<String, Object> resource = new LinkedHashMap<>();
    resource.put("id", car.getId());
    resource.put("brand", car.getBrand());
    resource.put("model", car.getModel());
    resource.put("color", car.getColor());
    resource.put("registerNumber", car.getRegisterNumber());
    resource.put("year", car.getYear());
    resource.put("price", car.getPrice());

    Map<String, Object> links = new LinkedHashMap<>();
    links.put("self", link("/api/cars/" + car.getId()));
    if (car.getOwner() != null) {
      links.put("owner", link("/api/owners/" + car.getOwner().getOwnerid()));
    }
    resource.put("_links", links);
    return resource;
  }

  private Map<String, Object> collection(String name, List<Map<String, Object>> resources) {
    Map<String, Object> embedded = new LinkedHashMap<>();
    embedded.put(name, resources);
    Map<String, Object> response = new LinkedHashMap<>();
    response.put("_embedded", embedded);
    response.put("_links", new LinkedHashMap<String, Object>());
    return response;
  }

  private Map<String, String> link(String href) {
    Map<String, String> link = new LinkedHashMap<>();
    link.put("href", href);
    return link;
  }
}
