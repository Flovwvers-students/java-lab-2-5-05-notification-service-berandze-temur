import java.util.List;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        NotificationService notificationService = new NotificationService();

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

        List<NotificationChannel> scheduleChannels = List.of(emailChannel, smsChannel);
        List<NotificationChannel> allChannels = List.of(emailChannel, smsChannel, pushChannel);

        Notification roomChangeNotification = new ClassroomChangeNotification("Расписание", "304");
        Notification deadlineReminderNotification = new DeadlineReminderNotification(
                "Учебный процесс",
                "Лабораторная № 5",
                "13 ноября"
        );

        System.out.println("Запуск 1: Перенос пары, каналы [Email, SMS]");
        notificationService.broadcast(users, roomChangeNotification, scheduleChannels);

        System.out.println("\nЗапуск 2: Срок сдачи, каналы [Email, SMS, Push]");
        notificationService.broadcast(users, deadlineReminderNotification, allChannels);
    }
}
