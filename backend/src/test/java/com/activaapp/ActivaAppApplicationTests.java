package com.activaapp;

import com.activaapp.contenido.repository.CategoriaRepository;
import com.activaapp.contenido.repository.MicrocontenidoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ActivaAppApplicationTests {

    @MockBean
    private MicrocontenidoRepository microcontenidoRepository;

    @MockBean
    private CategoriaRepository categoriaRepository;

    @Test
    void contextLoads() {
    }
}
