package task_1g;

import jade.core.Agent;
import jade.core.AID;

public class CustomerAgent extends Agent {
    private static final long serialVersionUID = 1L;
    private AID[] coordinators;

    @Override
    protected void setup() {
        System.out.println("Заказчик " + getLocalName() + " запущен.");

        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            coordinators = new AID[args.length];
            for (int i = 0; i < args.length; i++) {
                coordinators[i] = (AID) args[i];
            }
            System.out.println("Заказчик получил " + coordinators.length + " координаторов.");
        }

        addBehaviour(new CustomerBehaviour(this, coordinators));
    }

    @Override
    protected void takeDown() {
        System.out.println("Заказчик " + getLocalName() + " завершает работу.");
    }
}