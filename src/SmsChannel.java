public class SmsChannel implements NotificationChannel {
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
