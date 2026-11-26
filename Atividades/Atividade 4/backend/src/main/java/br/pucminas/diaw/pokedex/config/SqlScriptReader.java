package br.pucminas.diaw.pokedex.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lê os comandos INSERT INTO do Script_Pokedex.sql e devolve as linhas de cada tabela.
 * Assim o script SQL é usado diretamente como fonte de dados, sem precisar de MySQL.
 */
public final class SqlScriptReader {

    private static final Pattern INSERT = Pattern.compile(
            "INSERT\\s+INTO\\s+`?(\\w+)`?\\s*\\(([^)]*)\\)\\s*VALUES\\s*(.*?);",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private SqlScriptReader() {
    }

    /** Retorna: nome da tabela -> lista de linhas (cada linha é um mapa coluna -> valor). */
    public static Map<String, List<Map<String, String>>> lerInserts(String script) {
        Map<String, List<Map<String, String>>> tabelas = new HashMap<>();
        Matcher matcher = INSERT.matcher(script);

        while (matcher.find()) {
            String tabela = matcher.group(1);
            List<String> colunas = new ArrayList<>();
            for (String coluna : matcher.group(2).split(",")) {
                colunas.add(coluna.replace("`", "").trim());
            }

            List<Map<String, String>> linhas = tabelas.computeIfAbsent(tabela, t -> new ArrayList<>());
            for (List<String> valores : lerTuplas(matcher.group(3))) {
                Map<String, String> linha = new HashMap<>();
                for (int i = 0; i < colunas.size() && i < valores.size(); i++) {
                    linha.put(colunas.get(i), valores.get(i));
                }
                linhas.add(linha);
            }
        }
        return tabelas;
    }

    /** Separa "(1, 'Ash', 9), (2, 'Farfetch''d', 1)" em listas de valores, respeitando aspas. */
    private static List<List<String>> lerTuplas(String trecho) {
        List<List<String>> tuplas = new ArrayList<>();
        List<String> atual = null;
        StringBuilder valor = new StringBuilder();
        boolean emTexto = false;

        for (int i = 0; i < trecho.length(); i++) {
            char c = trecho.charAt(i);

            if (emTexto) {
                if (c == '\'') {
                    if (i + 1 < trecho.length() && trecho.charAt(i + 1) == '\'') {
                        valor.append('\''); // aspas escapadas: ''
                        i++;
                    } else {
                        emTexto = false;
                    }
                } else {
                    valor.append(c);
                }
                continue;
            }

            switch (c) {
                case '\'' -> emTexto = true;
                case '(' -> {
                    atual = new ArrayList<>();
                    valor.setLength(0);
                }
                case ',' -> {
                    if (atual != null) {
                        atual.add(valor.toString().trim());
                        valor.setLength(0);
                    }
                }
                case ')' -> {
                    if (atual != null) {
                        atual.add(valor.toString().trim());
                        tuplas.add(atual);
                        atual = null;
                        valor.setLength(0);
                    }
                }
                default -> {
                    if (atual != null) {
                        valor.append(c);
                    }
                }
            }
        }
        return tuplas;
    }
}
