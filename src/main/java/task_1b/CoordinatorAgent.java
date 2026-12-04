package task_1b;

import jade.core.Agent;
import jade.core.AID;

public class CoordinatorAgent extends Agent {
    private static final long serialVersionUID = 1L;

    @Override
    protected void setup() {
        System.out.println("Координатор " + getLocalName() + " запущен.");
        System.out.println("Координатор будет искать вычислителей через DF.");

        addBehaviour(new CoordinatorBehaviour(this));
    }

    @Override
    protected void takeDown() {
        System.out.println("Координатор " + getLocalName() + " завершает работу.");
    }
}