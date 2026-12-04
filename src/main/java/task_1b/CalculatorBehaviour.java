package task_1b;

import jade.core.Agent;
import jade.core.behaviours.SimpleBehaviour;
import jade.lang.acl.ACLMessage;

public class CalculatorBehaviour extends SimpleBehaviour {
    private Agent myAgent;
    private boolean finished = false;

    public CalculatorBehaviour(Agent a) {
        super(a);
        this.myAgent = a;
    }

    @Override
    public void action() {
        ACLMessage msg = myAgent.receive();

        if (msg != null) {
            System.out.println("Вычислитель " + myAgent.getLocalName() +
                    " получил сообщение: " + msg.getContent() +
                    " от " + msg.getSender().getName());

            if (msg.getPerformative() == ACLMessage.REQUEST &&
                    "sum".equals(msg.getLanguage())) {

                String content = msg.getContent();
                String[] parts = content.split(",");
                int a = Integer.parseInt(parts[0].trim());
                int b = Integer.parseInt(parts[1].trim());

                long sum = 0;
                for (int i = a; i <= b; i++) {
                    sum += i;
                }

                System.out.println("Вычислитель " + myAgent.getLocalName() +
                        ": сумма от " + a + " до " + b + " = " + sum);

                ACLMessage reply = msg.createReply();
                reply.setPerformative(ACLMessage.CONFIRM);
                reply.setContent(String.valueOf(sum));
                myAgent.send(reply);
            }
        } else {
            block();
        }
    }

    @Override
    public boolean done() {
        return finished;
    }
}