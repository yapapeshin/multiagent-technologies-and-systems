package task_1d;

import jade.core.AID;
import jade.core.Agent;

public class CustomerAgent extends Agent {
    @Override
    protected void setup() {
        Object[] a = getArguments();
        AID[] coords = new AID[a.length];
        for (int i = 0; i < a.length; i++) coords[i] = (AID) a[i];
        addBehaviour(new CustomerBehaviour(this, coords));
    }
}