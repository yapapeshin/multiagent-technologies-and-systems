package task_1a;

import jade.core.Agent;
import jade.core.AID;

public class CoordinatorAgent extends Agent {
    private static final long serialVersionUID = 1L;
    private AID[] calculators;

    @Override
    protected void setup() {
        System.out.println("Координатор " + getLocalName() + " запущен.");

        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            calculators = new AID[args.length];
            for (int i = 0; i < args.length; i++) {
                calculators[i] = (AID) args[i];
            }
            System.out.println("Координатор получил " + calculators.length + " вычислителей.");
        } else {
            System.out.println("Ошибка: координатор не получил адреса вычислителей!");
        }

        addBehaviour(new CoordinatorBehaviour(this, calculators));
    }

    @Override
    protected void takeDown() {
        System.out.println("Координатор " + getLocalName() + " завершает работу.");
    }
}
