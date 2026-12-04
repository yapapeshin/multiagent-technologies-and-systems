package task_1a;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.SimpleBehaviour;
import jade.lang.acl.ACLMessage;
import java.util.HashMap;
import java.util.Map;

public class CoordinatorBehaviour extends SimpleBehaviour {
    private Agent myAgent;
    private AID[] calculators;
    private boolean finished = false;

    private Map<String, Long> partialSums = new HashMap<>();
    private int expectedResponses = 0;
    private ACLMessage originalRequest = null;

    public CoordinatorBehaviour(Agent a, AID[] calculators) {
        super(a);
        this.myAgent = a;
        this.calculators = calculators;
    }

    @Override
    public void action() {
        ACLMessage msg = myAgent.receive();

        if (msg != null) {
            if (msg.getPerformative() == ACLMessage.REQUEST &&
                    "sum".equals(msg.getLanguage()) &&
                    originalRequest == null) {

                String content = msg.getContent();
                String[] parts = content.split(",");
                int a = Integer.parseInt(parts[0].trim());
                int b = Integer.parseInt(parts[1].trim());

                System.out.println("Координатор: получил запрос суммы от " + a + " до " + b);

                originalRequest = msg;

                int range = b - a + 1;
                int partSize = range / calculators.length;
                int remainder = range % calculators.length;

                int start = a;
                expectedResponses = calculators.length;

                for (int i = 0; i < calculators.length; i++) {
                    int end = start + partSize - 1;
                    if (i < remainder) {
                        end++; // Распределяем остаток
                    }

                    ACLMessage task = new ACLMessage(ACLMessage.REQUEST);
                    task.addReceiver(calculators[i]);
                    task.setLanguage("sum");
                    task.setContent(start + "," + end);
                    task.setConversationId("sum_calc_" + System.currentTimeMillis());
                    task.setReplyWith("task_" + i);

                    myAgent.send(task);
                    System.out.println("Координатор: отправил задачу вычислителю " +
                            calculators[i].getLocalName() + " (от " + start + " до " + end + ")");

                    start = end + 1;
                }

            }

            else if (msg.getPerformative() == ACLMessage.CONFIRM &&
                    originalRequest != null) {

                String replyWith = msg.getInReplyTo();
                long partialSum = Long.parseLong(msg.getContent());

                partialSums.put(replyWith, partialSum);
                System.out.println("Координатор: получил ответ " + partialSum + " от " +
                        msg.getSender().getLocalName());

                if (partialSums.size() == expectedResponses) {
                    long totalSum = 0;
                    for (long sum : partialSums.values()) {
                        totalSum += sum;
                    }

                    System.out.println("Координатор: итоговая сумма = " + totalSum);

                    ACLMessage reply = originalRequest.createReply();
                    reply.setPerformative(ACLMessage.CONFIRM);
                    reply.setContent(String.valueOf(totalSum));
                    myAgent.send(reply);

                    partialSums.clear();
                    originalRequest = null;
                    expectedResponses = 0;
                }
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