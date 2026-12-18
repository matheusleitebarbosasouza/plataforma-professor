
package plataforma.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class CsvService {

    private static final String SEPARADOR = ";";

    public StringBuilder criarArquivo() {

        
        return new StringBuilder("\uFEFF");
    }

    public void adicionarLinha(
            StringBuilder arquivo,
            Object... valores) {

        for (int i = 0; i < valores.length; i++) {

            if (i > 0) {
                arquivo.append(SEPARADOR);
            }

            arquivo.append(escapar(valores[i]));
        }

        arquivo.append("\r\n");
    }

    private String escapar(Object valor) {

        String texto = valor == null
            ? ""
            : valor.toString();

        
        String inicio = texto.stripLeading();

        if (!inicio.isEmpty() &&
            "=+-@\t\r\n".indexOf(inicio.charAt(0)) >= 0) {

            texto = "'" + texto;
        }

        
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    public byte[] gerarArquivo(StringBuilder arquivo) {

        return arquivo.toString()
            .getBytes(StandardCharsets.UTF_8);
    }
}
