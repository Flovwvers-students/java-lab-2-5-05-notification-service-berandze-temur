import java.util.List;

public class NotificationService {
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
                } catch (NotificationDeliveryException deliveryException) {
                    String errorLog = user.getName()
                            + ", "
                            + channel.id()
                            + " — Ошибка доставки: "
                            + deliveryException.getMessage()
                            + ".";
                    System.out.println(errorLog);
                }
            }
        }
    }
}
