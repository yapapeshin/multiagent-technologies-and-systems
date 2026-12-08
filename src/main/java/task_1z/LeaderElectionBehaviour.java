package task_1z;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LeaderElectionBehaviour extends OneShotBehaviour {
    private final AID[] allCalculators;

    public LeaderElectionBehaviour(Agent a, AID[] allCalculators) {
        super(a);
        this.allCalculators = allCalculators;
    }

    @Override
    public void action() {
        try {
            Thread.sleep(new Random().nextInt(1000));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType("sum-coordinator");
        template.addServices(sd);
        try {
            DFAgentDescription[] result = DFService.search(myAgent, template);
            if (result.length > 0) {
                return;
            }
        } catch (FIPAException e) {
            e.printStackTrace();
        }

        List<AID> alive = new ArrayList<>();
        alive.add(myAgent.getAID());

        for (AID aid : allCalculators) {
            if (!aid.equals(myAgent.getAID())) {
                ACLMessage ping = new ACLMessage(ACLMessage.REQUEST);
                ping.addReceiver(aid);
                ping.setLanguage("ping");
                myAgent.send(ping);
            }
        }

        long startTime = System.currentTimeMillis();
        MessageTemplate mt = MessageTemplate.MatchLanguage("pong");
        while (System.currentTimeMillis() - startTime < 1000) {
            ACLMessage pong = myAgent.blockingReceive(mt, 100);
            if (pong != null) {
                alive.add(pong.getSender());
            }
        }

        AID winner = null;
        for (AID aid : alive) {
            if (winner == null || aid.getLocalName().compareTo(winner.getLocalName()) > 0) {
                winner = aid;
            }
        }

        if (winner != null && myAgent.getAID().equals(winner)) {
            try {
                DFAgentDescription[] result = DFService.search(myAgent, template);
                if (result.length > 0) {
                    return;
                }
            } catch (FIPAException e) { e.printStackTrace(); }

            System.out.println(myAgent.getLocalName() + ": Я ВЫБРАН КООРДИНАТОРОМ!");
            ((CalculatorAgent) myAgent).becomeCoordinator();
        }
    }
}