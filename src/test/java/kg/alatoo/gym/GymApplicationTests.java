package kg.alatoo.gym;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class GymApplicationTests {
    @Autowired
    MockMvc mvc;

    @Test
    void homePageLoads() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void seedMembersAreReturnedByApi() throws Exception {
        mvc.perform(get("/api/members")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(7));
    }

    @Test
    void unknownMemberIsNotFound() throws Exception {
        mvc.perform(get("/api/members/M999")).andExpect(status().isNotFound());
    }

    @Test
    void adminPanelRequiresLogin() throws Exception {
        mvc.perform(get("/admin/members")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }
}
