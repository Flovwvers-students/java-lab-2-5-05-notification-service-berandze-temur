public class PushChannel implements NotificationChannel {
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
