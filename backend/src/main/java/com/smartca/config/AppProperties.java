package com.smartca.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Storage storage = new Storage();
    private Business business = new Business();
    private Bootstrap bootstrap = new Bootstrap();
    private Ocr ocr = new Ocr();
    private Ai ai = new Ai();

    @Data
    public static class Storage {
        private String basePath;
    }

    @Data
    public static class Business {
        private int maxFirmsPerClient = 3;
    }

    @Data
    public static class Bootstrap {
        private SuperAdmin superAdmin = new SuperAdmin();

        @Data
        public static class SuperAdmin {
            private String email;
            private String password;
            private String name;
        }
    }

    @Data
    public static class Ocr {
        private Tesseract tesseract = new Tesseract();

        @Data
        public static class Tesseract {
            private String datapath;
            private String language = "eng";
            private boolean enabled = true;
        }
    }

    @Data
    public static class Ai {
        private Groq groq = new Groq();

        @Data
        public static class Groq {
            private String apiKey;
            private String baseUrl = "https://api.groq.com/openai/v1";
            private String model = "llama-3.3-70b-versatile";
            private int timeoutMs = 20_000;
            private int maxTokens = 512;
            private double temperature = 0.3;
        }
    }
}
