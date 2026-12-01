package exchange.easy.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class EasyExchangeApiTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper mapper;

    @Test
    void demoPathWorks() throws Exception {
        mvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.product").value("EasyExchange"));

        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"owner@easyexchange.demo\",\"password\":\"EasyPass123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requiresOtp").value(true));

        MvcResult session = mvc.perform(post("/api/v1/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"owner@easyexchange.demo\",\"otp\":\"246810\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isString())
                .andReturn();
        String token = mapper.readTree(session.getResponse().getContentAsString()).path("accessToken").asText();

        mvc.perform(get("/api/v1/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.backing.status").value("OK"));

        MvcResult customers = mvc.perform(get("/api/v1/customers").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode list = mapper.readTree(customers.getResponse().getContentAsString());
        long adaId = 0;
        for (JsonNode n : list) {
            if ("ee-demo-ada".equals(n.path("qxUid").asText())) {
                adaId = n.path("id").asLong();
            }
        }

        MvcResult created = mvc.perform(post("/api/v1/collect/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":" + adaId + ",\"amountMinor\":250000,\"merchantName\":\"Demo Cafe\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AWAITING_OTP"))
                .andReturn();
        String ref = mapper.readTree(created.getResponse().getContentAsString()).path("paymentRef").asText();

        mvc.perform(post("/api/v1/collect/payments/" + ref + "/verify-otp")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"otp\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"));

        mvc.perform(post("/api/v1/collect/payments/" + ref + "/confirm")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCEEDED"))
                .andExpect(jsonPath("$.settlementStatus").value("PAID"));
    }
}
