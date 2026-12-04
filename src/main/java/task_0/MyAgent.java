package task_0;

import jade.core.Agent;
import jade.core.behaviours.SimpleBehaviour;
import jade.lang.acl.ACLMessage;
import jade.util.Logger;

public class MyAgent extends Agent {
    private static final long serialVersionUID = 1L;

    @Override
    protected void setup() {
        System.out.println("Агент " + getLocalName() + " запущен!");
        addBehaviour(new MyBehaviour(this));
    }

    private class MyBehaviour extends SimpleBehaviour {
        private Logger logger = Logger.getMyLogger(getClass().getName());
        private boolean finished = false;

        public MyBehaviour(Agent a) {
            super(a);
        }

        @Override
        public void action() {
            logger.log(Logger.INFO, "Работает агент: " + myAgent.getLocalName());

            ACLMessage msg = myAgent.receive();
            if (msg != null) {
                logger.log(Logger.INFO, "=== Получено сообщение ===");
                logger.log(Logger.INFO, "Коммуникативный акт: " + msg.getPerformative());
                logger.log(Logger.INFO, "Отправитель: " + msg.getSender().getName());
                logger.log(Logger.INFO, "Содержимое: " + msg.getContent());
            } else {
                block();
            }
        }

        @Override
        public boolean done() {
            return finished;
        }
    }

    @Override
    protected void takeDown() {
        System.out.println("Агент " + getLocalName() + " завершает работу.");
    }
}
