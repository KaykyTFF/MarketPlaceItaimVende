    package com.example.ItaimVende;


    import org.springframework.scheduling.annotation.EnableScheduling;
    import org.springframework.scheduling.annotation.EnableAsync;
    import com.example.ItaimVende.model.Usuario;
    import com.example.ItaimVende.repository.UsuarioRepository;
    import org.springframework.boot.CommandLineRunner;
    import org.springframework.boot.SpringApplication;
    import org.springframework.boot.autoconfigure.SpringBootApplication;
    import org.springframework.context.annotation.Bean;
    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

    @SpringBootApplication
    @EnableAsync
    @EnableScheduling
    public class ItaimVendeApplication {

        public static void main(String[] args) {
            SpringApplication.run(ItaimVendeApplication.class, args);
        }

        @Bean
        public CommandLineRunner demo(UsuarioRepository repository) {
            return (args) -> {
                try {
                    // Verifica se já existe usuário admin
                    if (repository.count() == 0) {
                        Usuario admin = new Usuario();
                        admin.setNome("Admin Itaim");
                        admin.setEmail("ad"); // Email válido
                        admin.setUsername("admin"); // Username único
                        admin.setCpf("00000000000"); // CPF obrigatório

                        // Criptografa a senha
                        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                        admin.setSenha(encoder.encode("123"));

                        admin.setTelefone("89999999999");
                        admin.setCidade("Paulistana");
                        admin.setBairro("Centro"); // Se for obrigatório no BD
                        admin.setAtivo(true);

                        repository.save(admin);
                        System.out.println("✅ Usuário Admin criado com sucesso!");
                        System.out.println("📧 Email: admin@itaimvende.com");
                        System.out.println("🔑 Senha: 123");
                    }
                } catch (Exception e) {
                    System.err.println("❌ Erro ao criar usuário admin: " + e.getMessage());
                    e.printStackTrace();
                }
            };
        }
    }