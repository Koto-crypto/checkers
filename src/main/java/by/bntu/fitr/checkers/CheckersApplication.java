package by.bntu.fitr.checkers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Запускает веб-сервер и загружает компоненты приложения из текущего пакета и его подпакетов. */
@SpringBootApplication
public class CheckersApplication {

    /** Передаёт параметры командной строки Spring Boot и запускает приложение. */
    public static void main(String[] args) {
        SpringApplication.run(CheckersApplication.class, args);
    }
}
