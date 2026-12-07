package task_1d;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;
import jade.proto.ContractNetInitiator;
import java.util.Enumeration;
import java.util.Vector;

public class CustomerBehaviour extends TickerBehaviour {
    private final AID[] coordinators;
    private int req = 0, done = 0;
    private boolean busy = false;
    private static final int MAX = 3;

    public CustomerBehaviour(Agent a, AID[] coords) { super(a, 1000); this.coordinators = coords; }

    protected void onTick() {
        if (busy || req >= MAX) return;
        busy = true;
        System.out.println("\n=== АУКЦИОН #" + (req + 1) + " ===");

        ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
        for (AID c : coordinators) cfp.addReceiver(c);
        int a = req * 100 + 1, b = a + 1000;
        cfp.setContent(a + "," + b);
        cfp.setLanguage("sum");
        cfp.setConversationId("auction_" + req);
        System.out.println("Заказчик: объявляю (" + a + "," + b + ")");

        myAgent.addBehaviour(new ContractNetInitiator(myAgent, cfp) {
            protected void handleAllResponses(Vector responses, Vector acceptances) {
                AID best = null; ACLMessage bestP = null;
                Enumeration e = responses.elements();
                while (e.hasMoreElements()) {
                    ACLMessage r = (ACLMessage) e.nextElement();
                    if (r.getPerformative() == ACLMessage.PROPOSE && best == null) {
                        best = r.getSender(); bestP = r;
                    }
                }
                if (best != null) System.out.println("Заказчик: выбран " + best.getLocalName());
                e = responses.elements();
                while (e.hasMoreElements()) {
                    ACLMessage r = (ACLMessage) e.nextElement();
                    if (r.getPerformative() != ACLMessage.PROPOSE) continue;
                    ACLMessage reply = r.createReply();
                    if (r.getSender().equals(best)) {
                        reply.setPerformative(ACLMessage.ACCEPT_PROPOSAL);
                        reply.setContent(r.getContent());
                    } else reply.setPerformative(ACLMessage.REJECT_PROPOSAL);
                    acceptances.addElement(reply);
                }
            }
            protected void handleInform(ACLMessage inform) {
                System.out.println("Заказчик: результат от " + inform.getSender().getLocalName() +
                        ": " + inform.getContent());
                finish();
            }
            protected void handleFailure(ACLMessage failure) {
                System.out.println("Заказчик: FAILURE от " + failure.getSender().getLocalName());
                finish();
            }
            private void finish() {
                busy = false; done++; req++;
                if (done >= MAX) {
                    System.out.println("\n=== ВСЕ АУКЦИОНЫ ЗАВЕРШЕНЫ ===");
                    myAgent.doDelete();
                }
            }
        });
    }
}