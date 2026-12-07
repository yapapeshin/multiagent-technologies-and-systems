package task_1v;

import jade.core.Agent;
import jade.core.behaviours.FSMBehaviour;
import jade.core.behaviours.SimpleBehaviour;
import jade.lang.acl.ACLMessage;

public class CalculatorBehaviour extends FSMBehaviour {
    private Agent myAgent;

    private int storedA = 0;
    private int storedB = 0;
    private ACLMessage storedMsg = null;

    public CalculatorBehaviour(Agent a) {
        super(a);
        this.myAgent = a;

        // Состояние 1: ОЖИДАНИЕ ЗАПРОСА
        SimpleBehaviour waitingState = new SimpleBehaviour(myAgent) {
            private boolean finished = false;

            @Override
            public void action() {
                ACLMessage msg = myAgent.receive();

                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.REQUEST &&
                            "sum".equals(msg.getLanguage())) {
                        String[] parts = msg.getContent().split(",");
                        storedA = Integer.parseInt(parts[0].trim());
                        storedB = Integer.parseInt(parts[1].trim());
                        storedMsg = msg;

                        System.out.println("Вычислитель " + myAgent.getLocalName() +
                                ": получил запрос (от " + storedA + " до " + storedB +
                                "), перехожу в режим ВЫЧИСЛЕНИЯ");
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
                // СБРОС finished для следующего цикла
                finished = false;
                return 0;
            }
        };

        // Состояние 2: ВЫЧИСЛЕНИЕ
        SimpleBehaviour computingState = new SimpleBehaviour(myAgent) {
            private boolean finished = false;
            private int step = 0;
            private long result = 0;

            @Override
            public void action() {
                ACLMessage msg = myAgent.receive();
                if (msg != null && msg.getPerformative() == ACLMessage.REQUEST) {
                    ACLMessage refuse = msg.createReply();
                    refuse.setPerformative(ACLMessage.REFUSE);
                    refuse.setContent("Агент занят вычислением");
                    myAgent.send(refuse);

                    System.out.println("Вычислитель " + myAgent.getLocalName() +
                            ": отправлен REFUSE (занят вычислением)");
                    return;
                }

                if (step == 0) {
                    System.out.println("Вычислитель " + myAgent.getLocalName() +
                            ": начинаю вычисление суммы от " + storedA + " до " + storedB);

                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    for (int i = storedA; i <= storedB; i++) {
                        result += i;
                    }

                    System.out.println("Вычислитель " + myAgent.getLocalName() +
                            ": вычисление завершено, сумма = " + result);
                    step = 1;
                }

                if (step == 1) {
                    ACLMessage reply = storedMsg.createReply();
                    reply.setPerformative(ACLMessage.CONFIRM);
                    reply.setContent(String.valueOf(result));
                    myAgent.send(reply);

                    System.out.println("Вычислитель " + myAgent.getLocalName() +
                            ": отправлен CONFIRM с результатом " + result);
                    finished = true;
                }
            }

            @Override
            public boolean done() {
                return finished;
            }

            @Override
            public int onEnd() {
                step = 0;
                finished = false;
                result = 0;
                return 0;
            }
        };

        registerFirstState(waitingState, "waiting");
        registerState(computingState, "computing");

        registerTransition("waiting", "computing", 0);
        registerTransition("computing", "waiting", 0);
    }
}