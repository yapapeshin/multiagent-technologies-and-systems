package task_1d;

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

    public CoordinatorBehaviour(Agent a, AID[] calcs, MessageTemplate mt) {
        super(a, mt);
        this.calculators = calcs;
    }

    protected ACLMessage handleCfp(ACLMessage cfp) {
        System.out.println("Координатор " + myAgent.getLocalName() + ": CFP " + cfp.getContent());
        ACLMessage p = cfp.createReply();
        p.setPerformative(ACLMessage.PROPOSE);
        p.setContent("Готов выполнить с " + calculators.length + " вычислителями");
        return p;
    }

    protected void handleRejectProposal(ACLMessage cfp, ACLMessage propose, ACLMessage reject) {
        System.out.println("Координатор " + myAgent.getLocalName() + ": REJECT_PROPOSAL");
    }

    protected ACLMessage handleAcceptProposal(ACLMessage cfp, ACLMessage propose, ACLMessage accept) {
        String[] p = cfp.getContent().split(",");
        int a = Integer.parseInt(p[0].trim()), b = Integer.parseInt(p[1].trim());
        System.out.println("Координатор " + myAgent.getLocalName() + ": ACCEPT_PROPOSAL [" + a + ".." + b + "]");

        int n = calculators.length, range = b - a + 1, part = range / n, rem = range % n;
        assignment.clear();
        String conv = "calc_" + myAgent.getLocalName() + "_" + System.currentTimeMillis();
        int start = a;
        for (int i = 0; i < n; i++) {
            int end = start + part - 1;
            if (i < rem) end++;
            assignment.put(calculators[i], new int[]{start, end});
            ACLMessage r = new ACLMessage(ACLMessage.REQUEST);
            r.addReceiver(calculators[i]);
            r.setLanguage("sum");
            r.setConversationId(conv);
            r.setContent(start + "," + end);
            myAgent.send(r);
            start = end + 1;
        }

        myAgent.addBehaviour(new Collector(myAgent, calculators, assignment, accept));
        return null; // INFORM отправим сами после сбора
    }

    private static class Collector extends CyclicBehaviour {
        private final AID[] calcs;
        private final Hashtable<AID, int[]> assignment;
        private final ACLMessage accept;
        private final MessageTemplate mt = MessageTemplate.and(
                MessageTemplate.MatchPerformative(ACLMessage.CONFIRM),
                MessageTemplate.MatchLanguage("sum"));
        private final Hashtable<AID, Boolean> replied = new Hashtable<>();
        private long total = 0;
        private int answered = 0;

        Collector(Agent a, AID[] calcs, Hashtable<AID, int[]> assignment, ACLMessage accept) {
            super(a); this.calcs = calcs; this.assignment = assignment; this.accept = accept;
        }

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