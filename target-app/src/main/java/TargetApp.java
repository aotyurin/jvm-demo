public class TargetApp {
    public static void main(String[] args) {
        MessageService messageService = new MessageService();

        while (true) {
            System.out.println(messageService.getMessage());
            try {
                Thread.sleep(5000);
            } catch (InterruptedException _) {
            }
        }
    }
}
