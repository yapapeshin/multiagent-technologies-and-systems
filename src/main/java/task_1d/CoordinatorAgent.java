package task_1d;

import jade.core.AID;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

public class CoordinatorAgent extends Agent {
    private AID[] calculators;

    @Override
    protected void setup() {
        Object[] a = getArguments();
        calculators = new AID[a.length];
        for (int i = 0; i < a.length; i++) calculators[i] = (AID) a[i];
        MessageTemplate mt = MessageTemplate.and(
                MessageTemplate.MatchPerformative(ACLMessage.CFP),
                MessageTemplate.MatchLanguage("sum"));
        addBehaviour(new CoordinatorBehaviour(this, calculators, mt));
    }
}