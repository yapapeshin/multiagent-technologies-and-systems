package task_1g;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class CustomerBehaviour extends CyclicBehaviour {
    private Agent myAgent;
    private AID[] coordinators;
    private int requestCounter = 0;
    private int iterationCounter = 0;

    public CustomerBehaviour(Agent a, AID[] coordinators) {
        super(a);
        this.myAgent = a;
        this.coordinators = coordinators;
    }

    @Override
    public void action() {
        ACLMessage response = myAgent.receive();
        if (response != null) {
            if (response.getPerformative() == ACLMessage.CONFIRM) {
                System.out.println("[" + System.currentTimeMillis() + "] Заказчик: получил результат " +
                        response.getContent() + " от координатора " + response.getSender().getLocalName());
            } else if (response.getPerformative() == ACLMessage.REFUSE) {
                System.out.println("[" + System.currentTimeMillis() + "] Заказчик: получил REFUSE от координатора " +
                        response.getSender().getLocalName());
            }
        }

        // Отправляем запросы каждые 0.5 секунды
        if (iterationCounter % 50 == 0) {
            int coordinatorIndex = requestCounter % coordinators.length;
            AID targetCoordinator = coordinators[coordinatorIndex];

            int a = (requestCounter * 100) + 1;
            int b = a + 1000;

            ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
            request.addReceiver(targetCoordinator);
            request.setLanguage("sum");
            request.setContent(a + "," + b);
            request.setConversationId("customer_request_" + requestCounter);

            myAgent.send(request);

            System.out.println("[" + System.currentTimeMillis() + "] Заказчик: отправил запрос #" +
                    requestCounter + " (" + a + "," + b + ") координатору " + targetCoordinator.getLocalName());

            requestCounter++;
        }

        iterationCounter++;

        // Блокируем на 10мс
        block(10);
    }
}