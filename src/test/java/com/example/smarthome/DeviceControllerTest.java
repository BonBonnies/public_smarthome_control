package com.example.smarthome;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = SmartHomeApplication.class)
@AutoConfigureMockMvc
class DeviceControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void create_list_get_delete_flow() throws Exception {
        // create
        String json = """
            {"id":"api-light","name":"API Light","type":"LIGHT","room":"Lab"}
            """;

        mvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("api-light"))
                .andExpect(jsonPath("$.type").value("LIGHT"));

        // list should contain it
        mvc.perform(get("/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem("api-light")));

        // get one
        mvc.perform(get("/api/devices/api-light"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("API Light"));

        // delete
        mvc.perform(delete("/api/devices/api-light"))
                .andExpect(status().isNoContent());

        // now 404
        mvc.perform(get("/api/devices/api-light"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creating_device_with_existing_id_returns_409() throws Exception {
        String json = """
            {"id":"dup-1","name":"First","type":"LIGHT"}
            """;

        // first time ok
        mvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        // second time -> 409
        mvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void creating_device_missing_type_is_400() throws Exception {
        mvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"id":"bad-1","name":"No type"}
                            """))
                .andExpect(status().isBadRequest());
    }
}