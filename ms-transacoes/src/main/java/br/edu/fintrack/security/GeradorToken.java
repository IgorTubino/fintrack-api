package br.edu.fintrack.security;

import io.smallrye.jwt.build.Jwt;
import java.util.Set;
import java.nio.file.Path;
import java.nio.file.Files;

public class GeradorToken {

    public static void main(String[] args) {

        String usuarioId = args.length > 0
                ? args[0]
                : "usuario-01";

        String chavePrivada = System.getenv(
                "JWT_PRIVATE_KEY_PATH"
        );

        if (chavePrivada == null || chavePrivada.isBlank()) {

            chavePrivada = Path.of(
                    System.getProperty("user.home"),
                    ".fintrack",
                    "keys",
                    "privateKey.pem"
            ).toString();
        }

        if (!Files.isRegularFile(Path.of(chavePrivada))
                || !Files.isReadable(Path.of(chavePrivada))) {

            System.err.println(
                    "ERRO: Chave privada RSA inexistente ou inacessivel."
            );

            System.exit(1);
        }

        String token = Jwt.issuer("https://fintrack.local")
                .subject(usuarioId)
                .upn(usuarioId)
                .groups(Set.of("usuario"))
                .expiresIn(3600)
                .sign(chavePrivada);

        System.out.println(token);
    }
}