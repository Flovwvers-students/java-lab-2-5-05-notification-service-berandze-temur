import java.util.List;
import java.util.Set;

abstract class Notification {
    private final String title;

    protected Notification(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public String format() {
        return title + ": " + formatBody();
    }

    protected abstract String formatBody();
}

class ClassroomChangeNotification extends Notification {
    private final String classroom;

    public ClassroomChangeNotification(String title, String classroom) {
        super(title);
        this.classroom = classroom;
    }

    @Override
    protected String formatBody() {
        return "Пара перенесена в аудиторию " + classroom;
    }
}

class DeadlineReminderNotification extends Notification {
    private final String assignmentName;
    private final String deadlineDate;

    public DeadlineReminderNotification(String title, String assignmentName, String deadlineDate) {
        super(title);
        this.assignmentName = assignmentName;
        this.deadlineDate = deadlineDate;
    }

    @Override
    protected String formatBody() {
        return "Срок сдачи работы «" + assignmentName + "» — " + deadlineDate;
    }
}

class User {
    private final String id;
    private final String name;
    private final String email;
    private final String phone;
    private final Set<String> enabledChannels;

    public User(String id, String name, String email, String phone, Set<String> enabledChannels) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.enabledChannels = enabledChannels != null ? Set.copyOf(enabledChannels) : Set.of();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isNotificationEnabled(String channelId) {
        return enabledChannels.contains(channelId);
    }
}

//исключения
class NotificationDeliveryException extends Exception {
    public NotificationDeliveryException(String message) {
        super(message);
    }
}

interface NotificationChannel {
    String id();

    void send(User user, String message) throws NotificationDeliveryException;
}

class EmailChannel implements NotificationChannel {
    public static final String ID = "EMAIL";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public void send(User user, String message) throws NotificationDeliveryException {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new NotificationDeliveryException("отсутствует адрес электронной почты");
        }
        System.out.println("[" + id() + " -> " + user.getEmail() + "] " + message + " — доставлено.");
    }
}

class SmsChannel implements NotificationChannel {
    public static final String ID = "SMS";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public void send(User user, String message) throws NotificationDeliveryException {
        if (user.getPhone() == null || user.getPhone().isBlank()) {
            throw new NotificationDeliveryException("отсутствует номер телефона");
        }
        System.out.println("[" + id() + " -> " + user.getPhone() + "] " + message + " — доставлено.");
    }
}

class PushChannel implements NotificationChannel {
    public static final String ID = "PUSH";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public void send(User user, String message) throws NotificationDeliveryException {
        if (user.getId() == null || user.getId().isBlank()) {
            throw new NotificationDeliveryException("отсутствует идентификатор пользователя");
        }
        System.out.println("[" + id() + " -> userId:" + user.getId() + "] " + message + " — доставлено.");
    }
}

//рассылка
class NotificationService {
    public void broadcast(List<User> users, Notification notification, List<NotificationChannel> channels) {
        String formattedMessage = notification.format();
        System.out.println("Текст рассылки: " + formattedMessage);

        for (User user : users) {
            for (NotificationChannel channel : channels) {
                if (!user.isNotificationEnabled(channel.id())) {
                    System.out.println(user.getName() + ", " + channel.id() + " — Пропущено.");
                    continue;
                }

                try {
                    channel.send(user, formattedMessage);
                } catch (NotificationDeliveryException e) {
                    System.out.println(user.getName() + ", " + channel.id() + " — Ошибка доставки: " + e.getMessage() + ".");
                }
            }
        }
    }
}

//проверка
public class Main {
    public static void main(String[] args) {
        NotificationService service = new NotificationService();

        User anna = new User(
                "u-1",
                "Анна",
                "anna@example.edu",
                null,
                Set.of(EmailChannel.ID, SmsChannel.ID)
        );

        User boris = new User(
                "u-2",
                "Борис",
                "boris@example.edu",
                "+79990001122",
                Set.of(SmsChannel.ID, PushChannel.ID)
        );

        List<User> users = List.of(anna, boris);

        EmailChannel emailChannel = new EmailChannel();
        SmsChannel smsChannel = new SmsChannel();
        PushChannel pushChannel = new PushChannel();

        System.out.println("Запуск 1: Перенос пары, каналы [Email, SMS]");
        Notification roomChange = new ClassroomChangeNotification("Расписание", "304");
        service.broadcast(users, roomChange, List.of(emailChannel, smsChannel));

        System.out.println("\nЗапуск 2: Срок сдачи, каналы [Email, SMS, Push]");
        Notification deadlineReminder = new DeadlineReminderNotification(
                "Учебный процесс",
                "Лабораторная № 5",
                "13 ноября"
        );
        service.broadcast(users, deadlineReminder, List.of(emailChannel, smsChannel, pushChannel));
    }
}