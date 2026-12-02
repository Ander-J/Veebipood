package org.example.askend;

import org.example.askend.entity.Order;
import org.example.askend.entity.OrderStatus;
import org.example.askend.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
class OrderApiIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();

        var paid = new Order("ORD-IT-1", OrderStatus.PAID);
        paid.addProduct("Hiir", 2, new BigDecimal("7.50"));
        paid.addProduct("Klaviatuur", 1, new BigDecimal("89.00"));

        var shipped = new Order("ORD-IT-2", OrderStatus.SHIPPED);
        shipped.addProduct("Kaabel", 3, new BigDecimal("9.90"));

        orderRepository.save(paid);
        orderRepository.save(shipped);
    }

    @Test
    void returnsOrdersWithProductsFromDatabase() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void filtersByStatusAndCalculatesTotals() throws Exception {
        mockMvc.perform(get("/api/orders").param("status", "PAID"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].orderNumber").value("ORD-IT-1"))
                .andExpect(jsonPath("$.content[0].products", hasSize(2)))
                .andExpect(jsonPath("$.content[0].total").value(104.00));
    }

    @Test
    void pagesResults() throws Exception {
        mockMvc.perform(get("/api/orders").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void returnsSingleOrderByNumber() throws Exception {
        mockMvc.perform(get("/api/orders/ORD-IT-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber").value("ORD-IT-1"))
                .andExpect(jsonPath("$.products", hasSize(2)));
    }

    @Test
    void unknownOrderNumberReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/orders/ORD-404"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Order ORD-404 not found"));
    }

    @Test
    void invalidStatusReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/orders").param("status", "FOO"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "test-admin")
    void createsOrderWithGeneratedNumber() throws Exception {
        String body = """
                {
                  "products": [
                    { "name": "Hiir", "quantity": 2, "unitPrice": 7.50 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber").value(matchesPattern("ORD-\\d{6,}")))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.total").value(15.00))
                .andExpect(header().string("Location", startsWith("/api/orders/ORD-")));

        assertThat(orderRepository.count()).isEqualTo(3);
    }

    @Test
    void createRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"products\": []}"))
                .andExpect(status().isUnauthorized());

        assertThat(orderRepository.count()).isEqualTo(2);
    }

    @Test
    @WithMockUser
    void createWithoutProductsReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"products\": []}"))
                .andExpect(status().isBadRequest());

        assertThat(orderRepository.count()).isEqualTo(2);
    }
}
