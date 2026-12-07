package task_1d;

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
            for (int i = 1; i <= 3; i++)
                c.createNewAgent("calculator" + i, "task_1d.CalculatorAgent", new Object[0]).start();
            Thread.sleep(1000);

            AID[] calcs = new AID[3];
            for (int i = 0; i < 3; i++) calcs[i] = new AID("calculator" + (i + 1), AID.ISLOCALNAME);

            c.createNewAgent("coordinator1", "task_1d.CoordinatorAgent", calcs).start();
            c.createNewAgent("coordinator2", "task_1d.CoordinatorAgent", calcs).start();
            Thread.sleep(1000);

            AID[] coords = { new AID("coordinator1", AID.ISLOCALNAME),
                    new AID("coordinator2", AID.ISLOCALNAME) };
            c.createNewAgent("customer", "task_1d.CustomerAgent", coords).start();
        } catch (Exception e) { e.printStackTrace(); }
    }
}