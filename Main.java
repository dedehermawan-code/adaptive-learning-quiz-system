public class Main {
    public static void main(String[] args) {
        ControllerKuis controller = null;

        try {
            controller = new ControllerKuis();
            controller.mulai();

        } catch (Exception e) {
            System.err.println("\nError: " + e.getMessage());
            e.printStackTrace();

        } finally {
            if (controller != null) {
                controller.cleanup();
            }
        }
    }
}