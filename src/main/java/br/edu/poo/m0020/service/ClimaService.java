package br.edu.poo.m0020.service;

import br.edu.poo.m0020.config.Env;
import br.edu.poo.m0020.exception.ApiException;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

/**
 * Consome a API pública Open-Meteo (sem chave de acesso):
 *  - Geocoding: converte o nome de uma cidade em latitude/longitude/altitude;
 *  - Forecast: devolve nuvens, temperatura, umidade e vento atuais de um ponto.
 */
public class ClimaService {

    /** Resultado da busca de cidade. */
    public record Localizacao(String nome, String regiao, String pais,
                              double latitude, double longitude, Double elevacao) {
    }

    /** Condições atuais do céu. */
    public record Clima(double temperatura, int umidade, int nuvens, double vento, String horario) {

        public String qualidadeCeu() {
            if (nuvens <= 20) {
                return "Céu limpo - ótimo para observar";
            } else if (nuvens <= 50) {
                return "Parcialmente nublado - dá para observar com paciência";
            } else if (nuvens <= 80) {
                return "Muito nublado - observação difícil";
            }
            return "Encoberto - melhor ficar em casa";
        }
    }

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final String urlGeocoding =
            Env.obter("API_GEOCODING_URL", "https://geocoding-api.open-meteo.com/v1/search");
    private final String urlClima =
            Env.obter("API_WEATHER_URL", "https://api.open-meteo.com/v1/forecast");

    public Localizacao buscarCidade(String cidade) {
        String url = urlGeocoding + "?name=" + URLEncoder.encode(cidade, StandardCharsets.UTF_8)
                + "&count=1&language=pt&format=json";
        try {
            JsonObject raiz = JsonParser.parseString(get(url)).getAsJsonObject();
            JsonArray resultados = raiz.has("results") ? raiz.getAsJsonArray("results") : null;
            if (resultados == null || resultados.isEmpty()) {
                throw new ApiException("Nenhuma cidade encontrada para '" + cidade + "'.");
            }
            JsonObject r = resultados.get(0).getAsJsonObject();
            return new Localizacao(
                    texto(r, "name"),
                    texto(r, "admin1"),
                    texto(r, "country"),
                    r.get("latitude").getAsDouble(),
                    r.get("longitude").getAsDouble(),
                    r.has("elevation") && !r.get("elevation").isJsonNull() ? r.get("elevation").getAsDouble() : null);
        } catch (ApiException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new ApiException("A API retornou uma resposta inesperada.", e);
        }
    }

    public Clima condicaoAtual(double latitude, double longitude) {
        String url = urlClima + String.format(Locale.US, "?latitude=%.4f&longitude=%.4f", latitude, longitude)
                + "&current=temperature_2m,relative_humidity_2m,cloud_cover,wind_speed_10m&timezone=auto";
        try {
            JsonObject atual = JsonParser.parseString(get(url)).getAsJsonObject().getAsJsonObject("current");
            return new Clima(
                    atual.get("temperature_2m").getAsDouble(),
                    (int) Math.round(atual.get("relative_humidity_2m").getAsDouble()),
                    (int) Math.round(atual.get("cloud_cover").getAsDouble()),
                    atual.get("wind_speed_10m").getAsDouble(),
                    texto(atual, "time"));
        } catch (RuntimeException e) {
            if (e instanceof ApiException) {
                throw e;
            }
            throw new ApiException("A API retornou uma resposta inesperada.", e);
        }
    }

    private String get(String url) {
        try {
            HttpRequest requisicao = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> resposta =
                    http.send(requisicao, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resposta.statusCode() != 200) {
                throw new ApiException("A API respondeu com status HTTP " + resposta.statusCode() + ".");
            }
            return resposta.body();
        } catch (IOException e) {
            throw new ApiException("Não foi possível acessar a API. Verifique sua conexão com a internet.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("A consulta à API foi interrompida.", e);
        } catch (IllegalArgumentException e) {
            throw new ApiException("URL da API inválida. Confira o arquivo .env.", e);
        }
    }

    private static String texto(JsonObject objeto, String chave) {
        JsonElement valor = objeto.get(chave);
        return valor == null || valor.isJsonNull() ? "" : valor.getAsString();
    }
}
