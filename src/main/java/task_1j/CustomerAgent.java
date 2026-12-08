package task_1j;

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
    @Override
    protected void setup() {
        System.out.println("Заказчик " + getLocalName() + " запущен, ищу координатора в DF...");

        addBehaviour(new TickerBehaviour(this, 2000) {
            @Override
            protected void onTick() {
                DFAgentDescription template = new DFAgentDescription();
                ServiceDescription sd = new ServiceDescription();
                sd.setType("sum-coordinator");
                template.addServices(sd);

                try {
                    DFAgentDescription[] result = DFService.search(myAgent, template);
                    if (result.length > 0) {
                        AID coordinator = result[0].getName();
                        System.out.println("Заказчик: нашёл координатора " + coordinator.getLocalName());
                        stop(); // Останавливаем поиск
                        startAuction(coordinator);
                    }
                } catch (FIPAException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void startAuction(AID coordinator) {
        ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
        cfp.addReceiver(coordinator);
        int a = 1, b = 1000;
        cfp.setContent(a + "," + b);
        cfp.setLanguage("sum");

        System.out.println("Заказчик: объявляю аукцион для (" + a + "," + b + ")");

        addBehaviour(new ContractNetInitiator(this, cfp) {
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
                System.out.println("Заказчик: получил результат: " + inform.getContent());
                System.out.println("Завершаю работу.");
                myAgent.doDelete();
            }
        });
    }
}