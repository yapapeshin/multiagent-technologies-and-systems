package task_1j;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import jade.proto.ContractNetResponder;
import java.util.Hashtable;

public class CoordinatorBehaviour extends ContractNetResponder {
    private final AID[] calculators;
    private final Hashtable<AID, int[]> assignment = new Hashtable<>();

    public CoordinatorBehaviour(Agent a, AID[] calculators, MessageTemplate mt) {
        super(a, mt);
        this.calculators = calculators;
    }

    @Override
    protected ACLMessage handleCfp(ACLMessage cfp) {
        System.out.println("Координатор " + myAgent.getLocalName() + ": получил CFP " + cfp.getContent());
        ACLMessage propose = cfp.createReply();
        propose.setPerformative(ACLMessage.PROPOSE);
        propose.setContent("Готов выполнить");
        return propose;
    }

    @Override
    protected void handleRejectProposal(ACLMessage cfp, ACLMessage propose, ACLMessage reject) {
        System.out.println("Координатор " + myAgent.getLocalName() + ": REJECT_PROPOSAL от заказчика.");
    }

    @Override
    protected ACLMessage handleAcceptProposal(ACLMessage cfp, ACLMessage propose, ACLMessage accept) {
        String[] parts = cfp.getContent().split(",");
        int a = Integer.parseInt(parts[0].trim());
        int b = Integer.parseInt(parts[1].trim());

        System.out.println("Координатор " + myAgent.getLocalName() + ": ACCEPT_PROPOSAL, распределяю работу.");

        int n = calculators.length, range = b - a + 1, part = range / n, rem = range % n;
        assignment.clear();
        int start = a;
        for (int i = 0; i < n; i++) {
            int end = start + part - 1;
            if (i < rem) end++;
            assignment.put(calculators[i], new int[]{start, end});

            ACLMessage req = new ACLMessage(ACLMessage.REQUEST);
            req.addReceiver(calculators[i]);
            req.setLanguage("sum-part");
            req.setContent(start + "," + end);
            myAgent.send(req);

            start = end + 1;
        }

        myAgent.addBehaviour(new Collector(myAgent, calculators, assignment, accept));
        return null;
    }

    private static class Collector extends CyclicBehaviour {
        private final AID[] calcs;
        private final Hashtable<AID, int[]> assignment;
        private final ACLMessage accept;
        private final Hashtable<AID, Boolean> replied = new Hashtable<>();
        private long total = 0;
        private int answered = 0;
        private final MessageTemplate mt = MessageTemplate.and(
                MessageTemplate.MatchPerformative(ACLMessage.CONFIRM),
                MessageTemplate.MatchLanguage("sum-part")
        );

        Collector(Agent a, AID[] calcs, Hashtable<AID, int[]> assignment, ACLMessage accept) {
            super(a); this.calcs = calcs; this.assignment = assignment; this.accept = accept;
        }

        @Override
        public void action() {
            ACLMessage m = myAgent.receive(mt);
            if (m == null) { block(); return; }
            if (replied.containsKey(m.getSender())) return;
            replied.put(m.getSender(), Boolean.TRUE);

            int[] r = assignment.get(m.getSender());
            long s = Long.parseLong(m.getContent());
            System.out.println("Координатор " + myAgent.getLocalName() + ": от " +
                    m.getSender().getLocalName() + " [" + r[0] + ".." + r[1] + "] = " + s);

            total += s; answered++;
            if (answered == calcs.length) {
                System.out.println("Координатор " + myAgent.getLocalName() + ": итог = " + total);
                ACLMessage reply = accept.createReply();
                reply.setPerformative(ACLMessage.INFORM);
                reply.setContent(String.valueOf(total));
                myAgent.send(reply);
                assignment.clear();
                myAgent.removeBehaviour(this);
            }
        }
    }
}