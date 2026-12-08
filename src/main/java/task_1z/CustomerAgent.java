package task_1z;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;
import jade.proto.ContractNetInitiator;

import java.util.Enumeration;
import java.util.Vector;

public class CustomerAgent extends Agent {
    private int tasksDone = 0;
    private final int MAX_TASKS = 3;

    @Override
    protected void setup() {
        System.out.println("Заказчик запущен.");

        addBehaviour(new TickerBehaviour(this, 3000) {
            @Override
            protected void onTick() {
                if (tasksDone >= MAX_TASKS) {
                    System.out.println("Заказчик: все " + MAX_TASKS + " задачи выполнены. Завершаю работу.");
                    stop();
                    doDelete();
                    return;
                }

                // Ищем координатора в DF
                DFAgentDescription template = new DFAgentDescription();
                ServiceDescription sd = new ServiceDescription();
                sd.setType("sum-coordinator");
                template.addServices(sd);

                AID coordinator = null;
                try {
                    DFAgentDescription[] result = DFService.search(myAgent, template);
                    if (result.length > 0) {
                        coordinator = result[0].getName();
                    }
                } catch (FIPAException e) {
                    e.printStackTrace();
                }

                if (coordinator == null) {
                    System.out.println("Заказчик: координатор не найден. Жду перевыборов...");
                    return;
                }

                System.out.println("Заказчик: нашёл координатора " + coordinator.getLocalName());

                // Отправляем задачу
                ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
                cfp.addReceiver(coordinator);
                int a = tasksDone * 100 + 1;
                int b = a + 100;
                cfp.setContent(a + "," + b);
                cfp.setLanguage("sum");

                final int taskId = tasksDone + 1;
                addBehaviour(new ContractNetInitiator(myAgent, cfp) {
                    @Override
                    protected void handleAllResponses(Vector responses, Vector acceptances) {
                        Enumeration e = responses.elements();
                        while (e.hasMoreElements()) {
                            ACLMessage response = (ACLMessage) e.nextElement();
                            if (response.getPerformative() == ACLMessage.PROPOSE) {
                                ACLMessage reply = response.createReply();
                                reply.setPerformative(ACLMessage.ACCEPT_PROPOSAL);
                                reply.setContent(response.getContent());
                                acceptances.addElement(reply);
                            }
                        }
                    }

                    @Override
                    protected void handleInform(ACLMessage inform) {
                        System.out.println("Заказчик: результат задачи " + taskId + " = " + inform.getContent());
                        tasksDone++;
                    }

                    @Override
                    protected void handleFailure(ACLMessage failure) {
                        System.out.println("Заказчик: координатор не ответил (убит).");
                    }
                });
            }
        });
    }
}