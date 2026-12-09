package task_2b;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.ControllerException;

public class SecondaryContainer {

    public static void main(String[] args) {
        try {
            Runtime runtime = Runtime.instance();

            Profile profile = new ProfileImpl(false);
            profile.setParameter(Profile.MAIN_HOST, "localhost");
            profile.setParameter(Profile.MAIN_PORT, "1099");

            AgentContainer secondaryContainer = runtime.createAgentContainer(profile);
            System.out.println("Вторичный контейнер подключён к главному");

            createAgent(secondaryContainer, "A", new String[]{"B"});
            createAgent(secondaryContainer, "B", new String[]{"A", "C", "E"});
            createAgent(secondaryContainer, "C", new String[]{"B", "D"});
            createAgent(secondaryContainer, "D", new String[]{"C"});
            createAgent(secondaryContainer, "E", new String[]{"B"});

            AgentController initiator = secondaryContainer.createNewAgent(
                    "Initiator",
                    InitiatorAgent.class.getName(),
                    new Object[]{"A", "D"}
            );
            initiator.start();
            System.out.println("Initiator запущен");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void createAgent(AgentContainer container, String name, String[] neighbors) {
        try {
            AgentController agent = container.createNewAgent(
                    name,
                    GraphNodeAgent.class.getName(),
                    neighbors
            );
            agent.start();
            System.out.println("Агент " + name + " создан с соседями: " + String.join(", ", neighbors));
        } catch (ControllerException e) {
            e.printStackTrace();
        }
    }
}