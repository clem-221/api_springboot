package com.openclassrooms.api;

import com.openclassrooms.api.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:employee_contract")
@AutoConfigureMockMvc
@Transactional
class EmployeeContractTest {
    @Autowired MockMvc mvc;
    @Autowired EmployeeRepository repository;
    private static final String PROFILE = "{\"firstName\":\"Ada\",\"lastName\":\"Test\",\"email\":\"ada@example.org\"}";
    private static final String CREATE = PROFILE.replace("}", ",\"password\":\"Example-only-123\"}");

    @Test void lifecycle() throws Exception {
        mvc.perform(post("/employees").contentType("application/json").content(CREATE))
            .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotHaveJsonPath());
        var saved = java.util.stream.StreamSupport.stream(repository.findAll().spliterator(), false)
            .filter(e -> "ada@example.org".equals(e.getEmail())).findFirst().orElseThrow();
        var id = saved.getId();
        var hash = saved.getPassword();
        assertNotNull(hash);
        assertNotEquals("Example-only-123", hash);
        assertFalse(saved.toString().contains(hash));
        mvc.perform(get("/employees")).andExpect(status().isOk()).andExpect(jsonPath("$[*].password").doesNotExist());
        mvc.perform(get("/employees/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotHaveJsonPath());
        mvc.perform(put("/employees/{id}", id).contentType("application/json").content(PROFILE.replace("Ada", "Eva")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Eva"))
            .andExpect(jsonPath("$.password").doesNotHaveJsonPath());
        assertEquals(hash, repository.findById(id).orElseThrow().getPassword());
        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isOk());
        mvc.perform(get("/employees/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(put("/employees/{id}", id).contentType("application/json").content(PROFILE)).andExpect(status().isNotFound());
        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNotFound());
    }

    @Test void invalidInput() throws Exception {
        for (String body : new String[]{PROFILE, CREATE.replace("Example-only-123", "short"), CREATE.replace("Ada", " "), CREATE.replace("ada@example.org", "invalid")}) {
            mvc.perform(post("/employees").contentType("application/json").content(body))
                .andExpect(status().isBadRequest()).andExpect(content().string(""));
        }
    }
}
