package task_2c;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.ControllerException;

public class SecondaryContainer {

    public static void main(String[] args) throws Exception {
        Runtime runtime = Runtime.instance();

        Profile profile = new ProfileImpl(false);
        profile.setParameter(Profile.MAIN_HOST, "localhost");
        profile.setParameter(Profile.MAIN_PORT, "1099");

        AgentContainer secondaryContainer = runtime.createAgentContainer(profile);
        System.out.println("Вторичный контейнер подключён к главному");

        // ЦИКЛИЧНЫЙ ГРАФ:
        //   A
        //  / \
        // B - C
        // |   |
        // D - E
        createAgent(secondaryContainer, "A", new String[]{"B", "C"});
        createAgent(secondaryContainer, "B", new String[]{"A", "C", "D"});
        createAgent(secondaryContainer, "C", new String[]{"A", "B", "E"});
        createAgent(secondaryContainer, "D", new String[]{"B", "E"});
        createAgent(secondaryContainer, "E", new String[]{"C", "D"});

        // ТЕСТ 1: Поиск пути через цикл (A -> E)
        AgentController test1 = secondaryContainer.createNewAgent("Test1", InitiatorAgent.class.getName(), new Object[]{"A", "E"});
        test1.start();

        // ТЕСТ 2: Обратный путь через цикл (D -> A)
        Thread.sleep(1500);
        AgentController test2 = secondaryContainer.createNewAgent("Test2", InitiatorAgent.class.getName(), new Object[]{"D", "A"});
        test2.start();

        // ТЕСТ 3: Несуществующий узел (проверка DISCONFIRM)
        Thread.sleep(1500);
        AgentController test3 = secondaryContainer.createNewAgent("Test3", InitiatorAgent.class.getName(), new Object[]{"A", "Z"});
        test3.start();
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