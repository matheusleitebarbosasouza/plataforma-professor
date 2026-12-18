
package plataforma.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Service
public class CriptografiaService {

    private final SecretKeySpec chave;
    private final SecureRandom random = new SecureRandom();

    public CriptografiaService(
            @Value("${security.llm.master-key-base64}")
            String chaveBase64) {

        byte[] bytes = Base64.getDecoder()
            .decode(chaveBase64);

        if (bytes.length != 32) {
            throw new IllegalArgumentException(
                "A chave AES deve possuir 32 bytes"
            );
        }

        this.chave = new SecretKeySpec(bytes, "AES");
    }

    public String criptografar(String texto) {

        try {
            byte[] iv = new byte[12];
            random.nextBytes(iv);

            Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

            cipher.init(
                Cipher.ENCRYPT_MODE,
                chave,
                new GCMParameterSpec(128, iv)
            );

            byte[] cifrado = cipher.doFinal(
                texto.getBytes(StandardCharsets.UTF_8)
            );

            byte[] dados = new byte[iv.length + cifrado.length];

            System.arraycopy(iv, 0, dados, 0, iv.length);
            System.arraycopy(
                cifrado, 0, dados, iv.length, cifrado.length
            );

            return Base64.getEncoder()
                .encodeToString(dados);

        } catch (Exception e) {
            throw new IllegalStateException(
                "Erro ao criptografar chave da API", e
            );
        }
    }

    public String descriptografar(String valor) {

        try {
            byte[] dados = Base64.getDecoder().decode(valor);

            if (dados.length <= 28) {
                throw new IllegalArgumentException(
                    "Dados criptografados inválidos"
                );
            }

            byte[] iv = Arrays.copyOfRange(
                dados, 0, 12
            );

            byte[] cifrado = Arrays.copyOfRange(
                dados, 12, dados.length
            );

            Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

            cipher.init(
                Cipher.DECRYPT_MODE,
                chave,
                new GCMParameterSpec(128, iv)
            );

            return new String(
                cipher.doFinal(cifrado),
                StandardCharsets.UTF_8
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                "Erro ao recuperar chave da API", e
            );
        }
    }
}
