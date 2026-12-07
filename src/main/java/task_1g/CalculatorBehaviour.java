package task_1g;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class CalculatorBehaviour extends CyclicBehaviour {
    private Agent myAgent;

    public CalculatorBehaviour(Agent a) {
        super(a);
        this.myAgent = a;
    }

    @Override
    public void action() {
        ACLMessage msg = myAgent.receive();

        if (msg != null) {
            if (msg.getPerformative() == ACLMessage.REQUEST &&
                    "sum".equals(msg.getLanguage())) {

                String content = msg.getContent();
                String[] parts = content.split(",");
                int a = Integer.parseInt(parts[0].trim());
                int b = Integer.parseInt(parts[1].trim());

                System.out.println("Вычислитель " + myAgent.getLocalName() +
                        ": получил запрос (от " + a + " до " + b +
                        "), запускаю вычисление в отдельном потоке");

                // Запускаем вычисление в отдельном потоке
                Thread computeThread = new Thread(() -> {
                    try {
                        Thread.sleep(5000);

                        long sum = 0;
                        for (int i = a; i <= b; i++) {
                            sum += i;
                        }

                        System.out.println("Вычислитель " + myAgent.getLocalName() +
                                ": вычисление завершено, сумма = " + sum);

                        // Отправляем ответ
                        ACLMessage reply = msg.createReply();
                        reply.setPerformative(ACLMessage.CONFIRM);
                        reply.setContent(String.valueOf(sum));
                        myAgent.send(reply);

                        System.out.println("Вычислитель " + myAgent.getLocalName() +
                                ": отправлен CONFIRM с результатом " + sum);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                });

                computeThread.start();
            }
        } else {
            block();
        }
    }
}