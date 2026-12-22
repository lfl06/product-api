package io.github.lfl06.productapi.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductApiTest {

    private static final String URL = "/api/v1/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void emptyTable() {
        productRepository.deleteAll();
    }

    @Test
    void createsProductWithAllFields() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Keyboard","price":49.99,"stock":5,"category":"Hardware"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.price").value(49.99))
                .andExpect(jsonPath("$.stock").value(5))
                .andExpect(jsonPath("$.category").value("Hardware"));
    }

    @Test
    void createsProductWithNameOnly() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"First product"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stock").value(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"name\":\"  \"}"})
    void rejectsMissingOrBlankName(String body) throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("name")));
        assertEquals(0, productRepository.count());
    }

    @Test
    void reportsEveryInvalidField() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Keyboard","price":-1,"stock":-1}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "price: must be greater than or equal to 0.00; stock: must be greater than or equal to 0"));
    }

    @Test
    void findsProductById() throws Exception {
        Long id = save("Mouse");

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mouse"));
    }

    @Test
    void returns404ForUnknownProduct() throws Exception {
        mockMvc.perform(get(URL + "/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product with 999999 not found"));
    }

    @Test
    void updatesProduct() throws Exception {
        Long id = save("Old name");

        mockMvc.perform(put(URL + "/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"New name","price":10.50,"stock":3}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New name"))
                .andExpect(jsonPath("$.stock").value(3));
    }

    @Test
    void rejectsUpdateWhenIdsDiffer() throws Exception {
        Long id = save("Mouse");

        mockMvc.perform(put(URL + "/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + (id + 1) + ",\"name\":\"Other\"}"))
                .andExpect(status().isBadRequest());
        assertEquals("Mouse", productRepository.findById(id).orElseThrow().getName());
    }

    @Test
    void deletesProduct() throws Exception {
        Long id = save("Mouse");

        mockMvc.perform(delete(URL + "/{id}", id)).andExpect(status().isNoContent());
        assertFalse(productRepository.existsById(id));
    }

    @Test
    void returnsOnePageAndTotalCount() throws Exception {
        save("A");
        save("B");
        save("C");

        mockMvc.perform(get(URL).param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "3"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("C"));
    }

    @Test
    void searchesByNameIgnoringCase() throws Exception {
        save("Gaming Keyboard");
        save("Mouse");

        mockMvc.perform(get(URL).param("name", "keyb"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Gaming Keyboard"));
    }

    @Test
    void filtersByCategoryIgnoringCase() throws Exception {
        save("Keyboard", "Hardware");
        save("Novel", "Books");
        save("Uncategorised");

        mockMvc.perform(get(URL).param("category", "hardware"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "1"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Keyboard"));
    }

    @Test
    void combinesNameAndCategory() throws Exception {
        save("Gaming Keyboard", "Hardware");
        save("Mouse", "Hardware");
        save("Keyboard Shortcuts", "Books");

        mockMvc.perform(get(URL).param("name", "keyb").param("category", "Hardware"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Gaming Keyboard"));
    }

    @Test
    void listsProductsWithAndWithoutCategoryByDefault() throws Exception {
        save("Keyboard", "Hardware");
        save("Uncategorised");

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void rejectsInvalidPaging() throws Exception {
        mockMvc.perform(get(URL).param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("size must be 100 or less"));
        mockMvc.perform(get(URL).param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    private Long save(String name) {
        return save(name, null);
    }

    private Long save(String name, String category) {
        Product product = new Product(name);
        product.setCategory(category);
        return productRepository.save(product).getId();
    }
}
