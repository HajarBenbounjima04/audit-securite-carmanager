package com.alan.binu;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@RunWith(SpringRunner.class)
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:carvalidation;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=sa"
})
@AutoConfigureMockMvc
public class CarValidationApiRetest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  public void rejectsCarWithInvalidYearAndPrice() throws Exception {
    String token = login("admin", "Adm1n2026!Secure");
    MvcResult response = mockMvc.perform(post("/api/cars")
        .header("Authorization", token)
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"brand\":\"Test\",\"model\":\"X\",\"color\":\"Red\",\"registerNumber\":\"VAL-RETEST\",\"year\":-500,\"price\":-100}"))
        .andExpect(status().isBadRequest())
        .andReturn();

    String body = response.getResponse().getContentAsString();
    assertTrue(body.contains("year"));
    assertTrue(body.contains("price"));
    System.out.println("VALIDATION_HTTP_STATUS=" + response.getResponse().getStatus());
    System.out.println("VALIDATION_BODY=" + body);
  }

  @Test
  public void usersOnlySeeTheirOwnCarsAndOwners() throws Exception {
    String userToken = login("user", "U$er2026!Secure");
    String user2Token = login("user2", "user2Pass!");
    String adminToken = login("admin", "Adm1n2026!Secure");

    String userCars = mockMvc.perform(get("/api/cars").header("Authorization", userToken))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    String user2Cars = mockMvc.perform(get("/api/cars").header("Authorization", user2Token))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    String adminCars = mockMvc.perform(get("/api/cars").header("Authorization", adminToken))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

    assertTrue(userCars.contains("Ford"));
    assertFalse(userCars.contains("Nissan"));
    assertTrue(user2Cars.contains("Nissan"));
    assertFalse(user2Cars.contains("Ford"));
    assertTrue(adminCars.contains("Ford"));
    assertTrue(adminCars.contains("Nissan"));

    String userOwners = mockMvc.perform(get("/api/owners").header("Authorization", userToken))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    String user2Owners = mockMvc.perform(get("/api/owners").header("Authorization", user2Token))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    assertTrue(userOwners.contains("John"));
    assertFalse(userOwners.contains("Mary"));
    assertTrue(user2Owners.contains("Mary"));
    assertFalse(user2Owners.contains("John"));

    JsonNode cars = objectMapper.readTree(adminCars).path("_embedded").path("cars");
    String johnCarId = null;
    String maryCarId = null;
    for (JsonNode car : cars) {
      String ownerHref = car.path("_links").path("owner").path("href").asText();
      String carId = car.path("_links").path("self").path("href").asText().replaceAll(".*/", "");
      if (ownerHref.endsWith("/owners/1")) johnCarId = carId;
      if (ownerHref.endsWith("/owners/2")) maryCarId = carId;
    }
    assertTrue(johnCarId != null);
    assertTrue(maryCarId != null);
    mockMvc.perform(get("/api/cars/" + johnCarId).header("Authorization", user2Token))
        .andExpect(status().isForbidden());
    mockMvc.perform(get("/api/cars/" + maryCarId).header("Authorization", userToken))
        .andExpect(status().isForbidden());
    mockMvc.perform(get("/api/owners/2").header("Authorization", userToken))
        .andExpect(status().isForbidden());
  }

  private String login(String username, String password) throws Exception {
    MvcResult result = mockMvc.perform(post("/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
        .andExpect(status().isOk())
        .andReturn();
    return result.getResponse().getHeader("Authorization");
  }
}
