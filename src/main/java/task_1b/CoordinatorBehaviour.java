package task_1b;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.SimpleBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CoordinatorBehaviour extends SimpleBehaviour {
    private Agent myAgent;
    private boolean finished = false;

    private List<AID> calculators = new ArrayList<>();

    private Map<String, Long> partialSums = new HashMap<>();
    private int expectedResponses = 0;
    private ACLMessage originalRequest = null;

    public CoordinatorBehaviour(Agent a) {
        super(a);
        this.myAgent = a;

        // Добавляем периодическое обновление списка вычислителей (каждые 10 секунд)
        myAgent.addBehaviour(new TickerBehaviour(myAgent, 10000) {
            @Override
            protected void onTick() {
                updateCalculatorsList();
            }
        });

        updateCalculatorsList();
    }

    private void updateCalculatorsList() {
        try {
            DFAgentDescription template = new DFAgentDescription();
            ServiceDescription sd = new ServiceDescription();
            sd.setType("sum");
            template.addServices(sd);

            DFAgentDescription[] results = DFService.search(myAgent, template);

            List<AID> newCalculators = new ArrayList<>();
            for (DFAgentDescription dfd : results) {
                newCalculators.add(dfd.getName());
            }

            if (!newCalculators.equals(calculators)) {
                calculators = newCalculators;
                System.out.println("Координатор: обновлён список вычислителей. Найдено: " + calculators.size());
                for (AID calc : calculators) {
                    System.out.println("  - " + calc.getLocalName());
                }
            } else {
                System.out.println("Координатор: список вычислителей не изменился. Найдено: " + calculators.size());
            }
        } catch (FIPAException e) {
            System.out.println("Координатор: ошибка поиска в DF: " + e.getMessage());
        }
    }

    @Override
    public void action() {
        ACLMessage msg = myAgent.receive();

        if (msg != null) {
            if (msg.getPerformative() == ACLMessage.REQUEST &&
                    "sum".equals(msg.getLanguage()) &&
                    originalRequest == null) {

                if (calculators.isEmpty()) {
                    System.out.println("Координатор: нет доступных вычислителей!");
                    return;
                }

                String content = msg.getContent();
                String[] parts = content.split(",");
                int a = Integer.parseInt(parts[0].trim());
                int b = Integer.parseInt(parts[1].trim());

                System.out.println("Координатор: получил запрос суммы от " + a + " до " + b);

                originalRequest = msg;

                int range = b - a + 1;
                int partSize = range / calculators.size();
                int remainder = range % calculators.size();

                int start = a;
                expectedResponses = calculators.size();

                for (int i = 0; i < calculators.size(); i++) {
                    int end = start + partSize - 1;
                    if (i < remainder) {
                        end++;
                    }

                    ACLMessage task = new ACLMessage(ACLMessage.REQUEST);
                    task.addReceiver(calculators.get(i));
                    task.setLanguage("sum");
                    task.setContent(start + "," + end);
                    task.setConversationId("sum_calc_" + System.currentTimeMillis());
                    task.setReplyWith("task_" + i);

                    myAgent.send(task);
                    System.out.println("Координатор: отправил задачу вычислителю " +
                            calculators.get(i).getLocalName() + " (от " + start + " до " + end + ")");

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

                    System.out.println("Координатор: ИТОГОВАЯ СУММА = " + totalSum);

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