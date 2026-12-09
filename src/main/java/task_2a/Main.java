package task_2a;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.ControllerException;

public class Main {

    public static void main(String[] args) {
        try {
            Runtime runtime = Runtime.instance();

            Profile profile = new ProfileImpl();
            profile.setParameter(Profile.MAIN_HOST, "localhost");
            profile.setParameter(Profile.GUI, "true");

            AgentContainer mainContainer = runtime.createMainContainer(profile);
            System.out.println("Главный контейнер запущен с GUI");

            // Создаём граф: A — B — C — D, и B — E
            createAgent(mainContainer, "A", new String[]{"B"});
            createAgent(mainContainer, "B", new String[]{"A", "C", "E"});
            createAgent(mainContainer, "C", new String[]{"B", "D"});
            createAgent(mainContainer, "D", new String[]{"C"});
            createAgent(mainContainer, "E", new String[]{"B"});

            // Запускаем проверку: ищем путь от A до D
            AgentController initiator = mainContainer.createNewAgent(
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