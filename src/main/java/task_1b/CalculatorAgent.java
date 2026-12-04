package task_1b;

import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

public class CalculatorAgent extends Agent {
    private static final long serialVersionUID = 1L;

    @Override
    protected void setup() {
        System.out.println("Вычислитель " + getLocalName() + " запущен.");

        try {
            DFAgentDescription dfd = new DFAgentDescription();
            dfd.setName(getAID());

            ServiceDescription sd = new ServiceDescription();
            sd.setType("sum");  // Тип сервиса
            sd.setName("sum-service");  // Имя сервиса
            dfd.addServices(sd);

            DFService.register(this, dfd);
            System.out.println("Вычислитель " + getLocalName() + " зарегистрирован в DF.");
        } catch (FIPAException e) {
            e.printStackTrace();
        }

        addBehaviour(new CalculatorBehaviour(this));
    }

    @Override
    protected void takeDown() {
        try {
            DFService.deregister(this);
            System.out.println("Вычислитель " + getLocalName() + " удалён из DF.");
        } catch (FIPAException e) {
            e.printStackTrace();
        }
        System.out.println("Вычислитель " + getLocalName() + " завершает работу.");
    }
}