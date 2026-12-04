package task_0;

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
            AgentController agent = mainContainer.createNewAgent(
                    "myAgentFromMain",
                    "task_0.MyAgent",
                    new Object[0]
            );
            agent.start();
            System.out.println("Агент myAgentFromMain запущен из Main.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}