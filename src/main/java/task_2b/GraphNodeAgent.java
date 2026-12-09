package task_2b;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class GraphNodeAgent extends Agent {

    private List<String> neighbors = new ArrayList<>();

    @Override
    protected void setup() {
        // Читаем аргументы — имена соседей
        Object[] args = getArguments();
        if (args != null) {
            for (Object arg : args) {
                neighbors.add(arg.toString());
            }
        }
        System.out.println("[" + getLocalName() + "] Запущен. Соседи: " + neighbors);

        // Поведение для обработки входящих REQUEST
        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive(MessageTemplate.MatchPerformative(ACLMessage.REQUEST));
                if (msg != null) {
                    handleRequest(msg);
                } else {
                    block();
                }
            }
        });
    }

    private void handleRequest(ACLMessage msg) {
        String content = msg.getContent();
        if (content == null) return;

        String target;
        String pathSoFar;

        // Различаем внешний запрос и внутренний поиск
        if (content.startsWith("SEARCH:")) {
            // Формат: SEARCH:цель:путь
            String[] parts = content.split(":", 3);
            target = parts[1];
            pathSoFar = parts[2];
        } else {
            // Внешний запрос — только имя цели
            target = content;
            pathSoFar = getLocalName();
        }

        String myName = getLocalName();

        // Базовый случай: мы нашли цель
        if (myName.equals(target)) {
            ACLMessage reply = msg.createReply();
            reply.setPerformative(ACLMessage.CONFIRM);
            reply.setContent(pathSoFar);
            send(reply);
            return;
        }

        // Рекурсивный поиск: опрашиваем соседей
        List<String> visitedNodes = Arrays.asList(pathSoFar.split("\n"));

        for (String neighborName : neighbors) {
            if (visitedNodes.contains(neighborName)) {
                continue;
            }

            AID neighborAID = new AID(neighborName, AID.ISLOCALNAME);

            ACLMessage searchMsg = new ACLMessage(ACLMessage.REQUEST);
            searchMsg.addReceiver(neighborAID);
            searchMsg.setContent("SEARCH:" + target + ":" + pathSoFar + "\n" + neighborName);

            String convId = UUID.randomUUID().toString();
            searchMsg.setConversationId(convId);
            send(searchMsg);

            // Ждём ответа от соседа (таймаут 2 секунды)
            MessageTemplate mt = MessageTemplate.MatchConversationId(convId);
            ACLMessage reply = blockingReceive(mt, 2000);

            if (reply != null && reply.getPerformative() == ACLMessage.CONFIRM) {
                // Нашли путь — пробрасываем CONFIRM дальше
                ACLMessage confirmReply = msg.createReply();
                confirmReply.setPerformative(ACLMessage.CONFIRM);
                confirmReply.setContent(reply.getContent());
                send(confirmReply);
                return;
            }
        }

        // Путь не найден
        ACLMessage disconfirmReply = msg.createReply();
        disconfirmReply.setPerformative(ACLMessage.DISCONFIRM);
        send(disconfirmReply);
    }

    @Override
    protected void takeDown() {
        System.out.println("[" + getLocalName() + "] Завершает работу.");
    }
}