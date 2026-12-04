package task_1b;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

public class Main {
    public static void main(String[] args) {
        Runtime runtime = Runtime.instance();
        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.GUI, "true");

        AgentContainer mainContainer = runtime.createMainContainer(profile);

        try {
            AgentController calc1 = mainContainer.createNewAgent(
                    "calculator1",
                    "task_1b.CalculatorAgent",
                    new Object[0]
            );
            calc1.start();

            AgentController calc2 = mainContainer.createNewAgent(
                    "calculator2",
                    "task_1b.CalculatorAgent",
                    new Object[0]
            );
            calc2.start();

            AgentController calc3 = mainContainer.createNewAgent(
                    "calculator3",
                    "task_1b.CalculatorAgent",
                    new Object[0]
            );
            calc3.start();

            Thread.sleep(1000);

            AgentController coordinator = mainContainer.createNewAgent(
                    "coordinator",
                    "task_1b.CoordinatorAgent",
                    new Object[0]
            );
            coordinator.start();

            System.out.println("Все агенты запущены.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}