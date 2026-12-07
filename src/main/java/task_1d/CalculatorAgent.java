package task_1d;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

public class CalculatorAgent extends Agent {
    @Override
    protected void setup() {
        MessageTemplate mt = MessageTemplate.and(
                MessageTemplate.MatchPerformative(ACLMessage.REQUEST),
                MessageTemplate.MatchLanguage("sum"));
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage m = myAgent.receive(mt);
                if (m == null) { block(); return; }
                String[] p = m.getContent().split(",");
                int a = Integer.parseInt(p[0].trim()), b = Integer.parseInt(p[1].trim());
                long s = 0;
                for (int i = a; i <= b; i++) s += i;
                System.out.println("Вычислитель " + myAgent.getLocalName() + ": [" + a + ".." + b + "] = " + s);
                ACLMessage r = m.createReply();
                r.setPerformative(ACLMessage.CONFIRM);
                r.setLanguage("sum");
                r.setContent(String.valueOf(s));
                myAgent.send(r);
            }
        });
    }
}