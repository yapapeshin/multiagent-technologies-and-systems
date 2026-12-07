package task_1g;

import jade.core.Agent;

public class CalculatorAgent extends Agent {
    private static final long serialVersionUID = 1L;

    @Override
    protected void setup() {
        System.out.println("Вычислитель " + getLocalName() + " запущен.");
        addBehaviour(new CalculatorBehaviour(this));
    }

    @Override
    protected void takeDown() {
        System.out.println("Вычислитель " + getLocalName() + " завершает работу.");
    }
}