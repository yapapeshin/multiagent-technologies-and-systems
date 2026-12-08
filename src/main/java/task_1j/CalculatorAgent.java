package task_1j;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

public class CalculatorAgent extends Agent {
    private AID[] allCalculators;
    private boolean isCoordinator = false;

    @Override
    protected void setup() {
        System.out.println("Вычислитель " + getLocalName() + " запущен.");

        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            allCalculators = (AID[]) args[0];
        }

        addBehaviour(new LeaderElectionBehaviour(this, allCalculators));

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                MessageTemplate mt = MessageTemplate.and(
                        MessageTemplate.MatchPerformative(ACLMessage.REQUEST),
                        MessageTemplate.MatchLanguage("sum-part")
                );
                ACLMessage msg = myAgent.receive(mt);
                if (msg == null) { block(); return; }

                String[] parts = msg.getContent().split(",");
                int a = Integer.parseInt(parts[0].trim());
                int b = Integer.parseInt(parts[1].trim());
                long sum = 0;
                for (int i = a; i <= b; i++) sum += i;

                System.out.println(myAgent.getLocalName() + ": вычислил [" + a + ".." + b + "] = " + sum);

                ACLMessage reply = msg.createReply();
                reply.setPerformative(ACLMessage.CONFIRM);
                reply.setLanguage("sum-part");
                reply.setContent(String.valueOf(sum));
                myAgent.send(reply);
            }
        });
    }

    public void becomeCoordinator() {
        this.isCoordinator = true;

        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("sum-coordinator");
        sd.setName("CoordinatorService");
        dfd.addServices(sd);
        try {
            DFService.register(this, dfd);
            System.out.println(getLocalName() + " зарегистрирован в DF как sum-coordinator.");
        } catch (FIPAException e) {
            e.printStackTrace();
        }

        MessageTemplate mt = MessageTemplate.and(
                MessageTemplate.MatchPerformative(ACLMessage.CFP),
                MessageTemplate.MatchLanguage("sum")
        );
        addBehaviour(new CoordinatorBehaviour(this, allCalculators, mt));
    }

    @Override
    protected void takeDown() {
        if (isCoordinator) {
            try { DFService.deregister(this); } catch (FIPAException e) { e.printStackTrace(); }
        }
    }
}