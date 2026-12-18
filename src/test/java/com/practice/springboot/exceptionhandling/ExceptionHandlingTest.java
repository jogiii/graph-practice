package com.practice.springboot.exceptionhandling;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ExceptionHandlingTest {

    @Autowired
    MockMvc mvc;

    @Test
    void happyPath_returns200() throws Exception {
        mvc.perform(get("/api/products/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mouse"));
    }

    @Test
    void customException_globalHandler_returns404ProblemDetail() throws Exception {
        mvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Product not found"))
                .andExpect(jsonPath("$.errorCode").value("PRODUCT_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Product with id 99 does not exist"));
    }

    @Test
    void typeMismatch_builtInHandler_returns400() throws Exception {
        mvc.perform(get("/api/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void invalidBody_returns400WithAllFieldErrors() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"price\":-1,\"stock\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors", hasSize(3)));
    }

    @Test
    void malformedJson_builtInHandler_returns400() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicate_returns409() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"laptop\",\"price\":10,\"stock\":1}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_PRODUCT"));
    }

    @Test
    void businessRule_returns409WithExtraFields() throws Exception {
        mvc.perform(post("/api/products/1/purchase").param("quantity", "1000"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("INSUFFICIENT_STOCK"))
                .andExpect(jsonPath("$.requested").value(1000));
    }

    @Test
    void localExceptionHandler_winsOverGlobal() throws Exception {
        mvc.perform(post("/api/products/1/purchase").param("quantity", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.handledBy").value("ProductController (local)"));
    }

    @Test
    void missingRequestParam_returns400() throws Exception {
        mvc.perform(post("/api/products/1/purchase"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void methodValidation_returns400() throws Exception {
        mvc.perform(get("/api/products/1/discount").param("percent", "150"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("percent"));
    }

    @Test
    void responseStatusException_returns403() throws Exception {
        mvc.perform(delete("/api/products/1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Deleting products is not allowed"));
    }

    @Test
    void responseStatusAnnotation_notSwallowedByCatchAll() throws Exception {
        mvc.perform(get("/api/products/legacy"))
                .andExpect(status().isIAmATeapot());
    }

    @Test
    void unexpectedError_returns500WithoutLeakingMessage() throws Exception {
        mvc.perform(get("/api/products/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("INTERNAL_ERROR"))
                .andExpect(content().string(not(containsString("hunter2"))));
    }

    @Test
    void unknownUrl_returns404() throws Exception {
        mvc.perform(get("/api/nothing-here"))
                .andExpect(status().isNotFound());
    }
}
