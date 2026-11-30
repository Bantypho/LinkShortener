
package org.example;

import core.Link;
import core.LinkService;
import infra.LinkRepository;

import java.awt.Desktop;
import java.io.InputStream;
import java.net.URI;
import java.time.Duration;
import java.util.Properties;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static LinkService service;
    private static String userId;
    private static String baseUrl;
    private static int defaultLimit;

    public static void main(String[] args) {
        loadConfig();
        userId = loadUserId();

        service = new LinkService(
                new LinkRepository(),
                Duration.ofHours(getTtlHours())
        );

        while (true) {
            service.cleanExpiredLinks();
            showMenu();

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> createLink();
                case "2" -> showLinks();
                case "3" -> openLink();
                case "4" -> editLimit();
                case "5" -> deleteLink();
                case "0" -> {
                    System.out.println("До свидания!");
                    return;
                }
                default -> System.out.println("Неизвестная команда.");
            }
        }
    }

    private static void loadConfig() {
        Properties properties = new Properties();

        try (InputStream input = Main.class.getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input != null) {
                properties.load(input);
            }
        } catch (Exception e) {
            System.out.println("Ошибка загрузки конфигурации.");
        }

        baseUrl = properties.getProperty(
                "link.base.url", "http://localhost:8080/");

        defaultLimit = Integer.parseInt(properties.getProperty(
                "link.default.max.clicks", "10"));
    }

    private static int getTtlHours() {
        Properties properties = new Properties();

        try (InputStream input = Main.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception ignored) {
        }

        return Integer.parseInt(
                properties.getProperty("link.ttl.hours", "24"));
    }

    private static String loadUserId() {
        try {
            java.nio.file.Path path =
                    java.nio.file.Path.of("user.uuid");

            if (java.nio.file.Files.exists(path)) {
                return java.nio.file.Files.readString(path).trim();
            }

            String id = UUID.randomUUID().toString();
            java.nio.file.Files.writeString(path, id);
            return id;
        } catch (Exception e) {
            return UUID.randomUUID().toString();
        }
    }

    private static void showMenu() {
        System.out.println("\n===== LINK SHORTENER =====");
        System.out.println("Пользователь: " + userId);
        System.out.println("1. Создать короткую ссылку");
        System.out.println("2. Мои ссылки");
        System.out.println("3. Перейти по короткому коду");
        System.out.println("4. Изменить лимит переходов");
        System.out.println("5. Удалить ссылку");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private static void createLink() {
        System.out.print("Введите URL: ");
        String url = scanner.nextLine().trim();

        try {
            URI uri = URI.create(url);
            if (!("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null) {
                System.out.println("Введите корректный URL (http/https).");
                return;
            }
        } catch (Exception e) {
            System.out.println("Некорректный URL.");
            return;
        }

        System.out.print("Лимит переходов (Enter = "
                + defaultLimit + "): ");
        String input = scanner.nextLine().trim();

        int limit;
        try {
            limit = input.isEmpty() ? defaultLimit : Integer.parseInt(input);
            if (limit < 1) {
                System.out.println("Лимит должен быть больше 0.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Введите целое число.");
            return;
        }

        Link link = service.createLink(url, userId, limit);

        System.out.println("Ссылка создана!");
        System.out.println("Короткая ссылка: " + baseUrl + link.getShortCode());
        System.out.println("Код: " + link.getShortCode());
        System.out.println("Лимит: " + link.getMaxClicks());
        System.out.println("Действует до: " + link.getExpiresAt());
    }

    private static void showLinks() {
        var links = service.getLinksByOwner(userId);

        if (links.isEmpty()) {
            System.out.println("У вас пока нет ссылок.");
            return;
        }

        for (Link link : links) {
            System.out.println("-------------------------");
            System.out.println("Код: " + link.getShortCode());
            System.out.println("URL: " + link.getOriginalUrl());
            System.out.println("Переходы: " + link.getClicks()
                    + "/" + link.getMaxClicks());
            System.out.println("Истекает: " + link.getExpiresAt());
        }
    }

    private static void openLink() {
        System.out.print("Введите короткий код: ");
        String code = scanner.nextLine().trim();

        Link link = service.getLinkForClick(code);


        if (link == null) {
            System.out.println("Ссылка недоступна, истекла "
                    + "или лимит переходов исчерпан.");
            return;
        }


        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(link.getOriginalUrl()));
                System.out.println("Ссылка открыта в браузере.");
                System.out.println("Переходы: " + link.getClicks()
                        + "/" + link.getMaxClicks());
            } else {
                System.out.println("Открытие браузера не поддерживается.");
                System.out.println("URL: " + link.getOriginalUrl());
            }
        } catch (Exception e) {
            System.out.println("Не удалось открыть ссылку.");
        }
    }

    private static void editLimit() {
        System.out.print("Введите код ссылки: ");
        String code = scanner.nextLine().trim();

        System.out.print("Новый лимит: ");
        try {
            int limit = Integer.parseInt(scanner.nextLine().trim());

            if (service.editLimit(code, userId, limit)) {
                System.out.println("Лимит успешно изменён.");
            } else {
                System.out.println("Не удалось изменить лимит. "
                        + "Проверьте код, права и значение лимита.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Введите корректное число.");
        }
    }

    private static void deleteLink() {
        System.out.print("Введите код ссылки: ");
        String code = scanner.nextLine().trim();

        if (service.deleteLink(code, userId)) {
            System.out.println("Ссылка удалена.");
        } else {
            System.out.println("Ссылка не найдена или вы не её владелец.");
        }
    }
}
