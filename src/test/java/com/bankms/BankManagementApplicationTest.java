package com.bankms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"debug=false", "logging.level.org.hibernate.SQL=OFF"})
@ActiveProfiles("local")
@AutoConfigureMockMvc
class BankManagementApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void applicationContextStarts() {
    }

    @Test
    void customerCanRegisterCreateAccountAndDeposit() throws Exception {
        String registration = """
                {
                  "fullName":"Test Customer",
                  "dateOfBirth":"1995-05-15",
                  "gender":"Other",
                  "mobileNumber":"9876543210",
                  "username":"testcustomer",
                  "email":"customer@example.com",
                  "password":"Secure@123",
                  "confirmPassword":"Secure@123",
                  "aadhaarNumber":"123456789012",
                  "panNumber":"ABCDE1234F",
                  "address":"42 Test Street",
                  "city":"Pune",
                  "state":"Maharashtra",
                  "pinCode":"411001",
                  "country":"India",
                  "securityQuestion":"First school?",
                  "securityAnswer":"Example"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testcustomer"));

        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"testcustomer\",\"password\":\"Secure@123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(loginResponse).get("accessToken").asText();

        String accountResponse = mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + token)
                        .param("accountType", "SAVINGS")
                        .param("pin", "1234")
                        .param("initialDeposit", "1000.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn().getResponse().getContentAsString();
        JsonNode account = objectMapper.readTree(accountResponse).get("data");

        mockMvc.perform(post("/api/deposit")
                        .header("Authorization", "Bearer " + token)
                        .param("accountNumber", account.get("accountNumber").asText())
                        .param("amount", "250.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.balance").value(1250.0));

        mockMvc.perform(get("/api/summary").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAccounts").value(1))
                .andExpect(jsonPath("$.transactionCount").value(2));
    }
}
