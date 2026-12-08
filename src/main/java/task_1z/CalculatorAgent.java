package task_1z;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import jade.proto.ContractNetResponder;

import java.util.ArrayList;
import java.util.List;

public class CalculatorAgent extends Agent {
    private AID[] allCalculators;
    private boolean isCoordinator = false;

    @Override
    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            allCalculators = (AID[]) args[0];
        }

        addBehaviour(new LeaderElectionBehaviour(this, allCalculators));

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                MessageTemplate mtPing = MessageTemplate.MatchLanguage("ping");
                ACLMessage pingMsg = myAgent.receive(mtPing);
                if (pingMsg != null) {
                    ACLMessage pong = pingMsg.createReply();
                    pong.setPerformative(ACLMessage.INFORM);
                    pong.setLanguage("pong");
                    myAgent.send(pong);
                    return;
                }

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

        addBehaviour(new TickerBehaviour(this, 3000) {
            @Override
            protected void onTick() {
                if (!isCoordinator) {
                    DFAgentDescription template = new DFAgentDescription();
                    ServiceDescription sd = new ServiceDescription();
                    sd.setType("sum-coordinator");
                    template.addServices(sd);
                    try {
                        DFAgentDescription[] result = DFService.search(myAgent, template);
                        if (result.length == 0) {
                            System.out.println(myAgent.getLocalName() + ": Координатор пропал! Запускаю перевыборы...");
                            addBehaviour(new LeaderElectionBehaviour(myAgent, allCalculators));
                        }
                    } catch (FIPAException e) {
                        e.printStackTrace();
                    }
                }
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
            System.out.println(getLocalName() + " зарегистрирован в DF.");
        } catch (FIPAException e) {
            e.printStackTrace();
        }

        MessageTemplate mt = MessageTemplate.and(
                MessageTemplate.MatchPerformative(ACLMessage.CFP),
                MessageTemplate.MatchLanguage("sum")
        );

        addBehaviour(new ContractNetResponder(this, mt) {
            @Override
            protected ACLMessage handleCfp(ACLMessage cfp) {
                System.out.println(myAgent.getLocalName() + " (Координатор): получил CFP " + cfp.getContent());
                ACLMessage propose = cfp.createReply();
                propose.setPerformative(ACLMessage.PROPOSE);
                propose.setContent("Готов выполнить");
                return propose;
            }

            @Override
            protected void handleRejectProposal(ACLMessage cfp, ACLMessage propose, ACLMessage reject) {
            }

            @Override
            protected ACLMessage handleAcceptProposal(ACLMessage cfp, ACLMessage propose, ACLMessage accept) {
                System.out.println(myAgent.getLocalName() + ": ACCEPT_PROPOSAL, распределяю.");
                String[] parts = cfp.getContent().split(",");
                int a = Integer.parseInt(parts[0].trim());
                int b = Integer.parseInt(parts[1].trim());

                List<AID> active = new ArrayList<>();
                active.add(myAgent.getAID());
                for (AID aid : allCalculators) {
                    if (!aid.equals(myAgent.getAID())) {
                        ACLMessage ping = new ACLMessage(ACLMessage.REQUEST);
                        ping.addReceiver(aid);
                        ping.setLanguage("ping");
                        myAgent.send(ping);
                    }
                }
                long startTime = System.currentTimeMillis();
                MessageTemplate mtPong = MessageTemplate.MatchLanguage("pong");
                while (System.currentTimeMillis() - startTime < 1000) {
                    ACLMessage pong = myAgent.blockingReceive(mtPong, 100);
                    if (pong != null) active.add(pong.getSender());
                }

                // Распределяем задачу между живыми
                int n = active.size();
                int range = b - a + 1;
                int part = range / n;
                int rem = range % n;
                int start = a;

                long total = 0;
                int expectedReplies = 0;

                for (int i = 0; i < n; i++) {
                    int end = start + part - 1;
                    if (i < rem) end++;

                    if (active.get(i).equals(myAgent.getAID())) {
                        long mySum = 0;
                        for (int j = start; j <= end; j++) mySum += j;
                        total += mySum;
                        System.out.println(myAgent.getLocalName() + " (Координатор): локально вычислил [" + start + ".." + end + "] = " + mySum);
                    } else {
                        ACLMessage req = new ACLMessage(ACLMessage.REQUEST);
                        req.addReceiver(active.get(i));
                        req.setLanguage("sum-part");
                        req.setContent(start + "," + end);
                        myAgent.send(req);
                        expectedReplies++;
                    }
                    start = end + 1;
                }

                int received = 0;
                MessageTemplate confirmMt = MessageTemplate.and(
                        MessageTemplate.MatchPerformative(ACLMessage.CONFIRM),
                        MessageTemplate.MatchLanguage("sum-part")
                );

                while (received < expectedReplies) {
                    ACLMessage confirm = myAgent.blockingReceive(confirmMt, 2000);
                    if (confirm != null) {
                        total += Long.parseLong(confirm.getContent());
                        received++;
                    } else {
                        break;
                    }
                }

                System.out.println(myAgent.getLocalName() + ": итог = " + total);

                ACLMessage reply = accept.createReply();
                reply.setPerformative(ACLMessage.INFORM);
                reply.setContent(String.valueOf(total));
                myAgent.send(reply); // Отправляем

                System.out.println(myAgent.getLocalName() + ": АКТИВИРОВАН KILL-SWITCH!");
                killCoordinator();

                return null;
            }
        });
    }

    private void killCoordinator() {
        this.isCoordinator = false;
        try {
            DFService.deregister(this);
            System.out.println(getLocalName() + ": дерегистрация из DF выполнена.");
        } catch (FIPAException e) {
            e.printStackTrace();
        }

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println(getLocalName() + ": агент физически уничтожен (doDelete).");
        doDelete();
    }
}