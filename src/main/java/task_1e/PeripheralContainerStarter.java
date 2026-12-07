package task_1e;

import jade.core.AID;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

public class PeripheralContainerStarter {
    public static void main(String[] args) {
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl("127.0.0.1", 1099, null, false);

        AgentContainer container = rt.createAgentContainer(p);

        try {
            for (int i = 1; i <= 3; i++) {
                AgentController calc = container.createNewAgent(
                        "calculator" + i, "task_1d.CalculatorAgent", new Object[0]);
                calc.start();
            }

            Thread.sleep(1000);

            AID[] calculators = new AID[3];
            for (int i = 0; i < 3; i++) {
                calculators[i] = new AID("calculator" + (i + 1), AID.ISLOCALNAME);
            }

            AgentController coord1 = container.createNewAgent(
                    "coordinator1", "task_1d.CoordinatorAgent", calculators);
            coord1.start();

            AgentController coord2 = container.createNewAgent(
                    "coordinator2", "task_1d.CoordinatorAgent", calculators);
            coord2.start();

            Thread.sleep(1000);

            AID[] coordinators = {
                    new AID("coordinator1", AID.ISLOCALNAME),
                    new AID("coordinator2", AID.ISLOCALNAME)
            };

            AgentController customer = container.createNewAgent(
                    "customer", "task_1d.CustomerAgent", coordinators);
            customer.start();

            System.out.println("Все агенты созданы во вспомогательном контейнере.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}