public class EmailChannel implements NotificationChannel {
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
