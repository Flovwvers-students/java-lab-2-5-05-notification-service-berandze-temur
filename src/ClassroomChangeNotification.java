public class ClassroomChangeNotification extends Notification {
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
