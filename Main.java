public class Main {

    public static void main(String[] args) {

        System.out.println("=== Application Startup ===");

        ApplicationConfigurationManager moduleAConfig = ApplicationConfigurationManager.getInstance();

        System.out.println("[Module A] Application name: "
            + moduleAConfig.getValue("app.name"));
        System.out.println("[Module A] Environment: "
            + moduleAConfig.getValue("app.environment"));

        ApplicationConfigurationManager moduleBConfig =
            ApplicationConfigurationManager.getInstance();

        System.out.println("[Module B] Max DB connections: "
            + moduleBConfig.getValue("db.max.connections"));

        System.out.println();
        System.out.println("=== Singleton Identity Check ===");
        System.out.println("moduleAConfig == moduleBConfig -> "
            + (moduleAConfig == moduleBConfig));
        System.out.println("moduleAConfig.hashCode() = " + moduleAConfig.hashCode());
        System.out.println("moduleBConfig.hashCode() = " + moduleBConfig.hashCode());

        System.out.println();
        System.out.println("=== Runtime Configuration Update (via Module B) ===");
        moduleBConfig.setValue("retry.max.attempts", "5");

        System.out.println("[Module A] Retry attempts after update: "
            + moduleAConfig.getValue("retry.max.attempts"));

        System.out.println();
        System.out.println("=== Configuration Reload ===");
        moduleAConfig.reload();
        System.out.println("Reload count: " + moduleAConfig.getReloadCount());
        System.out.println("[Module B] Retry attempts after reload: "
            + moduleBConfig.getValue("retry.max.attempts"));

        System.out.println();
        System.out.println("=== Concurrent Access Demonstration ===");

        Runnable workerTask = () -> {
            ApplicationConfigurationManager config =
                ApplicationConfigurationManager.getInstance();

            System.out.println(Thread.currentThread().getName()
                + " obtained instance with hashCode "
                + config.hashCode());
        };

        Thread workerOne = new Thread(workerTask, "Worker-1");
        Thread workerTwo = new Thread(workerTask, "Worker-2");
        Thread workerThree = new Thread(workerTask, "Worker-3");

        workerOne.start();
        workerTwo.start();
        workerThree.start();

        try {
            workerOne.join();
            workerTwo.join();
            workerThree.join();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted while waiting for workers.");
        }

        System.out.println();
        System.out.println("=== Application Shutdown ===");
    }
}