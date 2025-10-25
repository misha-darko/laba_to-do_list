import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.io.*;

public class Mgr {
    private List<Task> tasks;
    private Scanner scan;
    private static final String FILE = "tasks_data.txt";

    public Mgr() {
        tasks = new ArrayList<>();
        scan = new Scanner(System.in);
        load();
    }

    public void start() {
        System.out.println("TO-DO LIST - МЕНЕДЖЕР ЗАДАЧ");
        checkDeadlines();

        while (true) {
            showMenu();
            int c = getInt("Выберите действие: ");

            switch (c) {
                case 1 -> create();
                case 2 -> view();
                case 3 -> edit();
                case 4 -> delete();
                case 5 -> stats();
                case 6 -> urgent();
                case 0 -> {
                    save();
                    return;
                }
                default -> System.out.println("Неверный выбор");
            }
        }
    }

    private void showMenu() {
        String pink = "\u001B[95m";
        String reset = "\u001B[0m";

        System.out.println(pink);
        System.out.println("=".repeat(40));
        System.out.println("ГЛАВНОЕ МЕНЮ");
        System.out.println("=".repeat(40));
        System.out.println("1. Создать задачу");
        System.out.println("2. Просмотреть задачи");
        System.out.println("3. Редактировать задачу");
        System.out.println("4. Удалить задачу");
        System.out.println("5. Статистика");
        System.out.println("6. Срочные задачи");
        System.out.println("0. Выход");
        System.out.println("=".repeat(40));
        System.out.println(reset);
    }

    private void create() {
        System.out.println("\nСОЗДАНИЕ ЗАДАЧИ");

        System.out.print("Введите название: ");
        String title = scan.nextLine();

        System.out.print("Введите описание: ");
        String desc = scan.nextLine();

        LocalDate due = getDate("Дедлайн (дд.мм.гг): ");

        System.out.println("\nВыберите категорию:");
        for (int i = 0; i < Task.Category.values().length; i++) {
            System.out.printf("%d. %s\n", i + 1, Task.Category.values()[i].getName());
        }
        int catC = getInt("Ваш выбор: ") - 1;
        Task.Category cat = (catC >= 0 && catC < Task.Category.values().length)
                ? Task.Category.values()[catC] : Task.Category.OTHER;

        System.out.println("\nВыберите приоритет:");
        for (int i = 0; i < Task.Priority.values().length; i++) {
            System.out.printf("%d. %s\n", i + 1, Task.Priority.values()[i].getName());
        }
        int prioC = getInt("Ваш выбор: ") - 1;
        Task.Priority prio = (prioC >= 0 && prioC < Task.Priority.values().length)
                ? Task.Priority.values()[prioC] : Task.Priority.MEDIUM;

        Task t = new Task(title, desc, due, prio, cat);
        tasks.add(t);
        System.out.println("Задача создана! ID: " + t.getId());
    }

    private void view() {
        System.out.println("\nПРОСМОТР ЗАДАЧ");
        System.out.println("1. Все задачи");
        System.out.println("2. Только активные");
        System.out.println("3. Только выполненные");
        System.out.println("4. Только просроченные");
        System.out.println("5. По категориям");
        System.out.println("6. Сортировка по приоритету");

        int c = getInt("Выберите вариант: ");

        List<Task> filtered = new ArrayList<>(tasks);

        switch (c) {
            case 2 -> filtered = tasks.stream()
                    .filter(t -> t.getStat() != Task.Status.COMPLETED)
                    .collect(Collectors.toList());
            case 3 -> filtered = tasks.stream()
                    .filter(t -> t.getStat() == Task.Status.COMPLETED)
                    .collect(Collectors.toList());
            case 4 -> filtered = tasks.stream()
                    .filter(Task::isOverdue)
                    .collect(Collectors.toList());
            case 5 -> {
                System.out.println("Выберите категорию:");
                for (int i = 0; i < Task.Category.values().length; i++) {
                    System.out.printf("%d. %s\n", i + 1, Task.Category.values()[i].getName());
                }
                int catC = getInt("Ваш выбор: ") - 1;
                if (catC >= 0 && catC < Task.Category.values().length) {
                    Task.Category selCat = Task.Category.values()[catC];
                    filtered = tasks.stream()
                            .filter(t -> t.getCat() == selCat)
                            .collect(Collectors.toList());
                }
            }
            case 6 -> {
                filtered.sort(Comparator
                        .comparing(Task::isOverdue).reversed()
                        .thenComparing(Task::getPrio).reversed()
                        .thenComparing(Task::getDue)
                );
            }
        }

        if (filtered.isEmpty()) {
            System.out.println("Задачи не найдены");
        } else {
            System.out.println("\nНАЙДЕННЫЕ ЗАДАЧИ:");
            filtered.forEach(System.out::println);
        }
    }

    private void edit() {
        if (tasks.isEmpty()) {
            System.out.println("Нет задач для редактирования");
            return;
        }

        view();
        int id = getInt("Введите ID задачи для редактирования: ");

        Task t = findById(id);
        if (t == null) {
            System.out.println("Задача не найдена");
            return;
        }

        System.out.println("\nРЕДАКТИРОВАНИЕ ЗАДАЧИ:");
        System.out.println("1. Название");
        System.out.println("2. Описание");
        System.out.println("3. Срок");
        System.out.println("4. Приоритет");
        System.out.println("5. Категория");
        System.out.println("6. Статус");

        int c = getInt("Выберите что редактировать: ");

        switch (c) {
            case 1 -> {
                System.out.print("Новое название: ");
                t.setTitle(scan.nextLine());
            }
            case 2 -> {
                System.out.print("Новое описание: ");
                t.setDesc(scan.nextLine());
            }
            case 3 -> {
                LocalDate newDate = getDate("Новый дедлайн (дд.мм.гг): ");
                t.setDue(newDate);
            }
            case 4 -> {
                System.out.println("Новый приоритет:");
                for (int i = 0; i < Task.Priority.values().length; i++) {
                    System.out.printf("%d. %s\n", i + 1, Task.Priority.values()[i].getName());
                }
                int prioC = getInt("Ваш выбор: ") - 1;
                if (prioC >= 0 && prioC < Task.Priority.values().length) {
                    t.setPrio(Task.Priority.values()[prioC]);
                }
            }
            case 5 -> {
                System.out.println("Новая категория:");
                for (int i = 0; i < Task.Category.values().length; i++) {
                    System.out.printf("%d. %s\n", i + 1, Task.Category.values()[i].getName());
                }
                int catC = getInt("Ваш выбор: ") - 1;
                if (catC >= 0 && catC < Task.Category.values().length) {
                    t.setCat(Task.Category.values()[catC]);
                }
            }
            case 6 -> {
                System.out.println("Новый статус:");
                System.out.println("1. Ожидает");
                System.out.println("2. В процессе");
                System.out.println("3. Выполнена");
                int statC = getInt("Ваш выбор: ");
                Task.Status newStat = switch (statC) {
                    case 1 -> Task.Status.PENDING;
                    case 2 -> Task.Status.IN_PROGRESS;
                    case 3 -> Task.Status.COMPLETED;
                    default -> t.getStat();
                };
                t.setStat(newStat);
            }
        }
        System.out.println("Задача обновлена!");
    }

    private void delete() {
        if (tasks.isEmpty()) {
            System.out.println("Нет задач для удаления");
            return;
        }

        view();
        int id = getInt("Введите ID задачи для удаления: ");

        Task t = findById(id);
        if (t == null) {
            System.out.println("Задача не найдена");
            return;
        }

        tasks.remove(t);
        System.out.println("Задача удалена!");
    }

    private void stats() {
        System.out.println("\nСТАТИСТИКА");
        System.out.println("=".repeat(30));

        long total = tasks.size();
        long done = tasks.stream().filter(t -> t.getStat() == Task.Status.COMPLETED).count();
        long overdue = tasks.stream().filter(Task::isOverdue).count();
        long inProgress = tasks.stream().filter(t -> t.getStat() == Task.Status.IN_PROGRESS).count();

        System.out.printf("Всего задач: %d\n", total);
        System.out.printf("Выполнено: %d (%.1f%%)\n", done, total > 0 ? (done * 100.0 / total) : 0);
        System.out.printf("В процессе: %d\n", inProgress);
        System.out.printf("Просрочено: %d\n", overdue);

        System.out.println("\nПо категориям:");
        Map<Task.Category, Long> byCat = tasks.stream()
                .collect(Collectors.groupingBy(Task::getCat, Collectors.counting()));

        byCat.forEach((cat, cnt) -> {
            System.out.printf("%s: %d задач\n", cat.getName(), cnt);
        });
    }

    private void urgent() {
        List<Task> urgent = tasks.stream()
                .filter(t -> !t.getStat().equals(Task.Status.COMPLETED))
                .filter(t -> t.getPrio() == Task.Priority.URGENT || t.isOverdue() ||
                        ChronoUnit.DAYS.between(LocalDate.now(), t.getDue()) <= 2)
                .sorted(Comparator.comparing(Task::getDue))
                .collect(Collectors.toList());

        if (urgent.isEmpty()) {
            System.out.println("Нет срочных задач!");
        } else {
            System.out.println("\nСРОЧНЫЕ ЗАДАЧИ:");
            urgent.forEach(System.out::println);
        }
    }

    private void checkDeadlines() {
        List<Task> today = tasks.stream()
                .filter(t -> t.getDue().equals(LocalDate.now()) && t.getStat() != Task.Status.COMPLETED)
                .collect(Collectors.toList());

        if (!today.isEmpty()) {
            System.out.println("\nВНИМАНИЕ! Сегодня дедлайн у задач:");
            today.forEach(t -> System.out.println(" - " + t.getTitle()));
        }
    }

    private void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {
            oos.writeObject(tasks);
            System.out.println("Данные сохранены. До встречи!");
        } catch (IOException e) {
            System.out.println("Не удалось сохранить данные: " + e.getMessage());
        }
    }

    private void load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE))) {
            tasks = (List<Task>) ois.readObject();
            // Обновляем nextId на основе загруженных задач
            Task.updateNextId(tasks);
            System.out.println("Загружено задач: " + tasks.size());
        } catch (FileNotFoundException e) {
            System.out.println("Файл данных не найден, начинаем с чистого листа");
        } catch (Exception e) {
            System.out.println("Ошибка загрузки данных, начинаем с чистого листа");
        }
    }

    private Task findById(int id) {
        return tasks.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);
    }

    private int getInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scan.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число");
            }
        }
    }

    private LocalDate getDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String dateStr = scan.nextLine();
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yy");
                return LocalDate.parse(dateStr, fmt);
            } catch (Exception e) {
                System.out.println("Некорректно. Пишите дд.мм.гг");
            }
        }
    }
}