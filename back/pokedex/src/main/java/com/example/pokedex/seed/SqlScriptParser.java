package com.example.pokedex.seed;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lê os comandos {@code INSERT INTO Tabela (colunas) VALUES (...), (...);} de um script SQL
 * e devolve as linhas de cada tabela como mapas "coluna -> valor".
 * <p>
 * Não é um parser SQL completo: entende apenas o necessário para o Script_Pokedex.sql
 * (números inteiros e textos entre aspas simples, com '' como aspa escapada, ex.: 'Farfetch''d').
 * Os demais comandos (CREATE TABLE, SELECT...) são ignorados.
 */
public final class SqlScriptParser {

    private static final Pattern INSERT = Pattern.compile(
            "INSERT\\s+INTO\\s+`?(\\w+)`?\\s*\\(([^)]*)\\)\\s*VALUES\\s*",
            Pattern.CASE_INSENSITIVE);

    private SqlScriptParser() {
    }

    public static Map<String, List<Map<String, Object>>> parse(String sql) {
        Map<String, List<Map<String, Object>>> tables = new LinkedHashMap<>();
        Matcher matcher = INSERT.matcher(sql);
        int position = 0;

        while (matcher.find(position)) {
            String table = matcher.group(1);
            List<String> columns = Arrays.stream(matcher.group(2).split(","))
                    .map(column -> column.replace("`", "").trim())
                    .toList();

            List<Map<String, Object>> rows = tables.computeIfAbsent(table, key -> new ArrayList<>());
            position = readValues(sql, matcher.end(), table, columns, rows);
        }
        return tables;
    }

    /** Lê as tuplas "(...), (...)" até o ";" e devolve a posição logo após ele. */
    private static int readValues(String sql, int start, String table, List<String> columns,
            List<Map<String, Object>> rows) {
        int i = start;
        while (i < sql.length()) {
            char c = sql.charAt(i);
            if (c == ';') {
                return i + 1;
            }
            if (c == '(') {
                List<Object> values = new ArrayList<>();
                i = readTuple(sql, i + 1, values);
                if (values.size() != columns.size()) {
                    throw new IllegalArgumentException("Linha com " + values.size() + " valores em " + table
                            + ", esperado " + columns.size() + ": " + values);
                }
                Map<String, Object> row = new LinkedHashMap<>();
                for (int col = 0; col < columns.size(); col++) {
                    row.put(columns.get(col), values.get(col));
                }
                rows.add(row);
                continue;
            }
            i++; // espaços, quebras de linha e vírgulas entre as tuplas
        }
        return i;
    }

    /** Lê os valores de uma tupla (a partir do caractere após o "(") e devolve a posição após o ")". */
    private static int readTuple(String sql, int start, List<Object> values) {
        int i = start;
        StringBuilder token = new StringBuilder();
        boolean quoted = false;

        while (i < sql.length()) {
            char c = sql.charAt(i);
            if (c == '\'') {
                // Texto entre aspas simples; '' dentro do texto vira uma aspa
                StringBuilder text = new StringBuilder();
                i++;
                while (i < sql.length()) {
                    char t = sql.charAt(i);
                    if (t == '\'') {
                        if (i + 1 < sql.length() && sql.charAt(i + 1) == '\'') {
                            text.append('\'');
                            i += 2;
                            continue;
                        }
                        break;
                    }
                    text.append(t);
                    i++;
                }
                token.setLength(0);
                token.append(text);
                quoted = true;
                i++; // pula a aspa de fechamento
                continue;
            }
            if (c == ',' || c == ')') {
                values.add(toValue(token.toString(), quoted));
                token.setLength(0);
                quoted = false;
                i++;
                if (c == ')') {
                    return i;
                }
                continue;
            }
            if (!quoted && !Character.isWhitespace(c)) {
                token.append(c);
            }
            i++;
        }
        throw new IllegalArgumentException("Tupla sem \")\" de fechamento no script SQL");
    }

    private static Object toValue(String token, boolean quoted) {
        if (quoted) {
            return token;
        }
        if (token.equalsIgnoreCase("NULL")) {
            return null;
        }
        return Integer.valueOf(token);
    }
}
