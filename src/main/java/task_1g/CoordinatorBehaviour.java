package task_1g;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.FSMBehaviour;
import jade.core.behaviours.SimpleBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.HashMap;
import java.util.Map;

public class CoordinatorBehaviour extends FSMBehaviour {
    private Agent myAgent;
    private AID[] calculators;

    private ACLMessage originalRequest = null;
    private Map<String, Long> partialSums = new HashMap<>();
    private int expectedResponses = 0;

    public CoordinatorBehaviour(Agent a, AID[] calculators) {
        super(a);
        this.myAgent = a;
        this.calculators = calculators;

        SimpleBehaviour idleState = new SimpleBehaviour(myAgent) {
            private boolean finished = false;

            @Override
            public void action() {
                ACLMessage msg = myAgent.receive();

                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.REQUEST &&
                            "sum".equals(msg.getLanguage())) {
                        originalRequest = msg;
                        System.out.println("Координатор " + myAgent.getLocalName() +
                                ": получил запрос, перехожу в режим ОБРАБОТКИ");
                        finished = true;
                    } else {
                        block();
                    }
                } else {
                    block();
                }
            }

            @Override
            public boolean done() {
                return finished;
            }

            @Override
            public int onEnd() {
                finished = false;
                return 0;
            }
        };

        SimpleBehaviour processingState = new SimpleBehaviour(myAgent) {
            private boolean finished = false;
            private int step = 0;

            @Override
            public void action() {
                ACLMessage msg = myAgent.receive();

                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.REQUEST &&
                            "sum".equals(msg.getLanguage())) {
                        ACLMessage refuse = msg.createReply();
                        refuse.setPerformative(ACLMessage.REFUSE);
                        refuse.setContent("Координатор занят");
                        myAgent.send(refuse);

                        System.out.println("Координатор " + myAgent.getLocalName() +
                                ": отправлен REFUSE");
                        return;
                    }

                    if (msg.getPerformative() == ACLMessage.CONFIRM) {
                        String replyWith = msg.getInReplyTo();
                        long partialSum = Long.parseLong(msg.getContent());

                        partialSums.put(replyWith, partialSum);
                        System.out.println("Координатор " + myAgent.getLocalName() +
                                ": получил ответ " + partialSum + " от " +
                                msg.getSender().getLocalName());

                        if (partialSums.size() == expectedResponses) {
                            long totalSum = 0;
                            for (long sum : partialSums.values()) {
                                totalSum += sum;
                            }

                            System.out.println("Координатор " + myAgent.getLocalName() +
                                    ": ИТОГОВАЯ СУММА = " + totalSum);

                            ACLMessage reply = originalRequest.createReply();
                            reply.setPerformative(ACLMessage.CONFIRM);
                            reply.setContent(String.valueOf(totalSum));
                            myAgent.send(reply);

                            finished = true;
                        }
                        return;
                    }
                }

                if (step == 0) {
                    if (originalRequest == null) {
                        finished = true;
                        return;
                    }

                    String content = originalRequest.getContent();
                    String[] parts = content.split(",");
                    int a = Integer.parseInt(parts[0].trim());
                    int b = Integer.parseInt(parts[1].trim());

                    int range = b - a + 1;
                    int partSize = range / calculators.length;
                    int remainder = range % calculators.length;

                    int start = a;
                    expectedResponses = calculators.length;

                    for (int i = 0; i < calculators.length; i++) {
                        int end = start + partSize - 1;
                        if (i < remainder) {
                            end++;
                        }

                        ACLMessage task = new ACLMessage(ACLMessage.REQUEST);
                        task.addReceiver(calculators[i]);
                        task.setLanguage("sum");
                        task.setContent(start + "," + end);
                        task.setConversationId("sum_calc_" + System.currentTimeMillis());
                        task.setReplyWith("task_" + i);

                        myAgent.send(task);
                        System.out.println("Координатор " + myAgent.getLocalName() +
                                ": отправил задачу вычислителю " +
                                calculators[i].getLocalName() + " (от " + start + " до " + end + ")");

                        start = end + 1;
                    }

                    step = 1;
                    return;
                }

                block();
            }

            @Override
            public boolean done() {
                return finished;
            }

            @Override
            public int onEnd() {
                step = 0;
                finished = false;
                originalRequest = null;
                partialSums.clear();
                expectedResponses = 0;
                return 0;
            }
        };

        registerFirstState(idleState, "idle");
        registerState(processingState, "processing");

        registerTransition("idle", "processing", 0);
        registerTransition("processing", "idle", 0);
    }
}