package task_1j;

import jade.core.AID;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

public class Main {
    public static void main(String[] args) {
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl();
        p.setParameter(Profile.GUI, "true");
        AgentContainer c = rt.createMainContainer(p);

        try {
            AID[] calculators = new AID[3];
            for (int i = 0; i < 3; i++) {
                calculators[i] = new AID("calculator" + (i + 1), AID.ISLOCALNAME);
            }

            for (int i = 0; i < 3; i++) {
                c.createNewAgent("calculator" + (i + 1), "task_1j.CalculatorAgent", new Object[]{calculators}).start();
            }

            Thread.sleep(1000);
            c.createNewAgent("customer", "task_1j.CustomerAgent", new Object[0]).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}