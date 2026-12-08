package task_1j;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;

public class LeaderElectionBehaviour extends OneShotBehaviour {
    private final AID[] allCalculators;

    public LeaderElectionBehaviour(Agent a, AID[] allCalculators) {
        super(a);
        this.allCalculators = allCalculators;
    }

    @Override
    public void action() {
        System.out.println(myAgent.getLocalName() + " участвует в выборах координатора...");

        // Алгоритм: координатором становится агент с лексикографически максимальным именем.
        AID winner = null;
        for (AID aid : allCalculators) {
            if (winner == null || aid.getLocalName().compareTo(winner.getLocalName()) > 0) {
                winner = aid;
            }
        }

        if (myAgent.getAID().equals(winner)) {
            System.out.println(myAgent.getLocalName() + ": Я ВЫБРАН КООРДИНАТОРОМ!");
            ((CalculatorAgent) myAgent).becomeCoordinator();
        } else {
            System.out.println(myAgent.getLocalName() + ": я обычный вычислитель.");
        }
    }
}