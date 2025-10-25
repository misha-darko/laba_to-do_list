import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.io.Serializable;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int nextId = 1;

    private int id;
    private String title;
    private String desc;
    private LocalDate due;
    private Priority prio;
    private Status stat;
    private Category cat;
    private LocalDate created;
    private LocalDate completed;

    public enum Priority {
        LOW("Низкий"), MEDIUM("Средний"), HIGH("Высокий"), URGENT("СРОЧНО!");

        private final String name;

        Priority(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    public enum Status {
        PENDING("Ожидает"), IN_PROGRESS("В процессе"),
        COMPLETED("Выполнена"), OVERDUE("ПРОСРОЧЕНА");

        private final String name;

        Status(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    public enum Category {
        WORK("Работа", "\u001B[34m"),
        STUDY("Учеба", "\u001B[36m"),
        PERSONAL("Личное", "\u001B[32m"),
        HEALTH("Здоровье", "\u001B[31m"),
        OTHER("Прочее", "\u001B[35m");

        private final String name;
        private final String color;

        Category(String name, String color) {
            this.name = name;
            this.color = color;
        }

        public String getName() {
            return name;
        }

        public String getColor() {//разукрашиваю для наглядности,
            return color;//одним текстом невозможно все это тестировать
        }
    }

    public Task(String title, String desc, LocalDate due,
                Priority prio, Category cat) {
        this.id = nextId++;
        this.title = title;
        this.desc = desc;
        this.due = due;
        this.prio = prio;
        this.cat = cat;
        this.stat = Status.PENDING;
        this.created = LocalDate.now();
    }


    public Task(int id, String title, String desc, LocalDate due,
                Priority prio, Category cat, Status stat,
                LocalDate created, LocalDate completed) {
        this.id = id;
        this.title = title;
        this.desc = desc;
        this.due = due;
        this.prio = prio;
        this.cat = cat;
        this.stat = stat;
        this.created = created;
        this.completed = completed;
        // Обновляем nextId если нужно, для избежания повтора id
        if (id >= nextId) {
            nextId = id + 1;
        }
    }

    public static int getNextId() {
        return nextId;
    }

    public static void setNextId(int id) {
        nextId = id;
    }

    // метод для апдейта некст ID
    public static void updateNextId(java.util.List<Task> tasks) {
        int maxId = tasks.stream()
                .mapToInt(Task::getId)
                .max()
                .orElse(0);
        nextId = maxId + 1;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yy");
        String days = getDaysLeft();
        String status = getCurrentStatus().getName();

        return String.format(
                "%s=============================================\n" +
                        "ID: %d | %s\n" +
                        "Категория: %s | Приоритет: %s | Статус: %s\n" +
                        "Дедлайн: %s | %s\n" +
                        "Описание: %s\n" +
                        "Создана: %s %s\n" +
                        "=============================================\u001B[0m",
                cat.getColor(),
                id, title,
                cat.getName(), prio.getName(), status,
                due.format(fmt), days,
                desc,
                created.format(fmt),
                (completed != null ? "| Выполнена: " + completed.format(fmt) : "")
        );
    }

    public boolean isOverdue() {
        return LocalDate.now().isAfter(due) && stat != Status.COMPLETED;
    }

    public Status getCurrentStatus() {
        if (isOverdue()) {
            return Status.OVERDUE;
        }
        return stat;
    }

    public String getDaysLeft() {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), due);
        if (days < 0) {
            return "Просрочено на " + Math.abs(days) + " дн.";
        } else if (days == 0) {
            return "СЕГОДНЯ!";
        } else if (days == 1) {
            return "Завтра!";
        } else {
            return "Осталось " + days + " дн.";
        }
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }
    public LocalDate getDue() { return due; }
    public void setDue(LocalDate due) { this.due = due; }
    public Priority getPrio() { return prio; }
    public void setPrio(Priority prio) { this.prio = prio; }
    public Status getStat() { return stat; }
    public void setStat(Status stat) {
        this.stat = stat;
        if (stat == Status.COMPLETED) {
            this.completed = LocalDate.now();
        }
    }
    public Category getCat() { return cat; }
    public void setCat(Category cat) { this.cat = cat; }
    public LocalDate getCreated() { return created; }
    public LocalDate getCompleted() { return completed; }
}