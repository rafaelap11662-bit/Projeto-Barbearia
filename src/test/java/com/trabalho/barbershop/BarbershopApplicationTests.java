// Define o pacote onde essa classe de teste está localizada
package com.trabalho.barbershop;


// Importa a anotação que cria um teste do JUnit
import org.junit.jupiter.api.Test;

// Pula o teste quando a variável de ambiente CI=true (GitHub Actions)
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;

// Importa a anotação que sobe todo o contexto do Spring
import org.springframework.boot.test.context.SpringBootTest;


// Este teste sobe a aplicação inteira e precisa do banco MySQL.
// No GitHub Actions (CI=true) não existe MySQL, então ele é pulado lá.
// No computador local continua rodando normalmente com "mvn test".
@SpringBootTest
@DisabledIfEnvironmentVariable(named = "CI", matches = "true",
        disabledReason = "Precisa do MySQL, que não existe na esteira do GitHub.")
class BarbershopApplicationTests {

    // Indica que esse método é um teste.
    @Test
    void contextLoads() {

    }

}
