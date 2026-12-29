package com.alan.binu.web;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

import com.alan.binu.domain.Owner;
import com.alan.binu.domain.OwnerRepository;
import com.alan.binu.domain.User;
import com.alan.binu.domain.UserRepository;

@RestController
@RequestMapping("/api/owners")
@Transactional
public class OwnerController {

  private final OwnerRepository ownerRepository;
  private final UserRepository userRepository;

  public OwnerController(OwnerRepository ownerRepository, UserRepository userRepository) {
    this.ownerRepository = ownerRepository;
    this.userRepository = userRepository;
  }

  @GetMapping
  @Transactional(readOnly = true)
  public Map<String, Object> getOwners() {
    boolean admin = isAdmin();
    Owner ownOwner = admin ? null : getCurrentUserOwner();
    List<Map<String, Object>> owners = new ArrayList<>();
    if (admin) {
      for (Owner owner : ownerRepository.findAll()) {
        owners.add(ownerResource(owner));
      }
    } else if (ownOwner != null) {
      owners.add(ownerResource(ownOwner));
    }
    return collection(owners);
  }

  @GetMapping("/{id}")
  @Transactional(readOnly = true)
  public Map<String, Object> getOwner(@PathVariable Long id) {
    Owner owner = ownerRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
    if (!isAdmin() && !isOwnOwner(owner, getCurrentUserOwner())) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to access this owner");
    }
    return ownerResource(owner);
  }

  @PostMapping
  public ResponseEntity<Map<String, Object>> createOwner(@RequestBody Owner owner) {
    owner.setOwnerid(0L);
    Owner saved = ownerRepository.save(owner);
    return ResponseEntity.status(HttpStatus.CREATED).body(ownerResource(saved));
  }

  @PutMapping("/{id}")
  public Map<String, Object> replaceOwner(@PathVariable Long id, @RequestBody Owner owner) {
    if (!ownerRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found");
    }
    owner.setOwnerid(id);
    return ownerResource(ownerRepository.save(owner));
  }

  @PatchMapping("/{id}")
  public Map<String, Object> updateOwner(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
    Owner owner = ownerRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
    for (Map.Entry<String, Object> update : updates.entrySet()) {
      if (!(update.getValue() instanceof String)) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, update.getKey() + " must be a string");
      }
      if ("firstname".equals(update.getKey())) {
        owner.setFirstname((String) update.getValue());
      } else if ("lastname".equals(update.getKey())) {
        owner.setLastname((String) update.getValue());
      } else {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported owner field: " + update.getKey());
      }
    }
    return ownerResource(ownerRepository.save(owner));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteOwner(@PathVariable Long id) {
    if (!ownerRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found");
    }
    ownerRepository.deleteById(id);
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

  private boolean isOwnOwner(Owner requested, Owner current) {
    return current != null && requested.getOwnerid() == current.getOwnerid();
  }

  private Map<String, Object> ownerResource(Owner owner) {
    Map<String, Object> resource = new LinkedHashMap<>();
    resource.put("ownerid", owner.getOwnerid());
    resource.put("firstname", owner.getFirstname());
    resource.put("lastname", owner.getLastname());
    Map<String, Object> links = new LinkedHashMap<>();
    links.put("self", link("/api/owners/" + owner.getOwnerid()));
    resource.put("_links", links);
    return resource;
  }

  private Map<String, Object> collection(List<Map<String, Object>> owners) {
    Map<String, Object> embedded = new LinkedHashMap<>();
    embedded.put("owners", owners);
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
