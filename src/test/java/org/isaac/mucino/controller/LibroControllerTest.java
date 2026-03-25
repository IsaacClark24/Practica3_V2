package org.isaac.mucino.controller;

import org.isaac.mucino.repository.LibroRepositorio;
import org.isaac.mucino.service.LibroService;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LibroController.class)
@AutoConfigureMockMvc
public class LibroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LibroService libroService;

    // TESTS NORMALES (@Test)
    @Test
    void testObtenerTodosLosLibros() throws Exception {
        mockMvc.perform(get("/biblioteca/libros"))
                .andExpect(status().isOk());
    }

    @Test
    void testGuardarLibroValido() throws Exception {
        String json = """
                {
                  "titulo": "Clean Code",
                  "autor": "Robert Martin",
                  "edicion": 1,
                  "editorial": "Prentice Hall",
                  "anio": 2008
                }
                """;

        mockMvc.perform(post("/biblioteca/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void testGuardarLibroSinTitulo() throws Exception {
        String json = """
                {
                  "titulo": "",
                  "autor": "Autor Test",
                  "edicion": 2,
                  "editorial": "Editorial Test",
                  "anio": 2020
                }
                """;

        mockMvc.perform(post("/biblioteca/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGuardarLibroEdicionInvalida() throws Exception {
        String json = """
                {
                  "titulo": "Libro Test",
                  "autor": "Autor Test",
                  "edicion": 30,
                  "editorial": "Editorial Test",
                  "anio": 2020
                }
                """;

        mockMvc.perform(post("/biblioteca/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testObtenerLibroPorTitulo() throws Exception {
        mockMvc.perform(get("/biblioteca/libros/titulo/{titulo}", "Clean Code"))
                .andExpect(status().isOk());
    }

    @Test
    void testObtenerLibroPorAutor() throws Exception {
        mockMvc.perform(get("/biblioteca/libros/autor/Robert Martin"))
                .andExpect(status().isOk());
    }

    @Test
    void testObtenerLibroPorIdInvalido() throws Exception {

        when(libroService.obtenerLibroPorId("123456"))
                .thenThrow(new IllegalArgumentException("El Id no existe"));

        mockMvc.perform(get("/biblioteca/libros/123456"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGuardarLibroEditorialInvalida() throws Exception {
        String json = """
                {
                  "titulo": "Libro Test",
                  "autor": "Autor Test",
                  "edicion": 2,
                  "editorial": "123@@@",
                  "anio": 2020
                }
                """;

        mockMvc.perform(post("/biblioteca/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    // REPEATED TEST
    @RepeatedTest(2)
    void testGuardarLibroMultipleVeces() throws Exception {
        String json = """
                {
                  "titulo": "Libro Repetido",
                  "autor": "Autor X",
                  "edicion": 1,
                  "editorial": "Editorial X",
                  "anio": 2021
                }
                """;

        mockMvc.perform(post("/biblioteca/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @RepeatedTest(2)
    void testGetLibrosRepetido() throws Exception {
        mockMvc.perform(get("/biblioteca/libros"))
                .andExpect(status().isOk());
    }

    // PARAMETERIZED TEST
    @ParameterizedTest
    @ValueSource(strings = {"Libro A", "Libro B", "Libro C"})
    void testBuscarPorTituloConParametros(String titulo) throws Exception {
        mockMvc.perform(get("/biblioteca/libros/titulo/" + titulo))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Autor A", "Autor B", "Autor C"})
    void testBuscarPorAutorConParametros(String autor) throws Exception {
        mockMvc.perform(get("/biblioteca/libros/autor/" + autor))
                .andExpect(status().isOk());
    }
}