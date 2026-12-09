package task_2b;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

public class InitiatorAgent extends Agent {

    @Override
    protected void setup() {
        Object[] args = getArguments();
        if (args == null || args.length < 2) {
            System.out.println("Initiator: нужны 2 аргумента (от, до)");
            doDelete();
            return;
        }

        final String from = args[0].toString();
        final String to = args[1].toString();

        System.out.println("Initiator: запрашиваю маршрут от " + from + " до " + to);

        final ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
        request.addReceiver(new AID(from, AID.ISLOCALNAME));
        request.setContent(to);
        request.setConversationId("route-query-" + System.currentTimeMillis());
        send(request);

        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {
                MessageTemplate mt = MessageTemplate.MatchConversationId(request.getConversationId());
                ACLMessage reply = blockingReceive(mt, 10000);

                if (reply != null) {
                    if (reply.getPerformative() == ACLMessage.CONFIRM) {
                        System.out.println("=== МАРШРУТ НАЙДЕН ===");
                        System.out.println(reply.getContent());
                        System.out.println("======================");
                    } else if (reply.getPerformative() == ACLMessage.DISCONFIRM) {
                        System.out.println("Маршрут не найден.");
                    }
                } else {
                    System.out.println("Таймаут: ответ не получен.");
                }

                doDelete();
            }
        });
    }
}