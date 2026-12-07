package task_1g;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.core.AID;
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
                    "calculator1", "task_1g.CalculatorAgent", new Object[0]);
            calc1.start();

            AgentController calc2 = mainContainer.createNewAgent(
                    "calculator2", "task_1g.CalculatorAgent", new Object[0]);
            calc2.start();

            AgentController calc3 = mainContainer.createNewAgent(
                    "calculator3", "task_1g.CalculatorAgent", new Object[0]);
            calc3.start();

            Thread.sleep(1000);

            // Адреса вычислителей
            AID[] calculators = new AID[3];
            calculators[0] = new AID("calculator1", AID.ISLOCALNAME);
            calculators[1] = new AID("calculator2", AID.ISLOCALNAME);
            calculators[2] = new AID("calculator3", AID.ISLOCALNAME);

            AgentController coord1 = mainContainer.createNewAgent(
                    "coordinator1", "task_1g.CoordinatorAgent", calculators);
            coord1.start();

            AgentController coord2 = mainContainer.createNewAgent(
                    "coordinator2", "task_1g.CoordinatorAgent", calculators);
            coord2.start();

            Thread.sleep(1000);

            // Адреса координаторов для заказчика
            AID[] coordinators = new AID[2];
            coordinators[0] = new AID("coordinator1", AID.ISLOCALNAME);
            coordinators[1] = new AID("coordinator2", AID.ISLOCALNAME);

            AgentController customer = mainContainer.createNewAgent(
                    "customer", "task_1g.CustomerAgent", coordinators);
            customer.start();

            System.out.println("Все агенты запущены.");
            System.out.println("Заказчик автоматически отправит запросы координаторам.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
