package task_1i;

import jade.core.AID;
import jade.core.Agent;
import jade.core.ContainerID;
import jade.core.behaviours.WakerBehaviour;

public class MigratingAgent extends Agent {

    private String targetContainerName;
    private AID[] allMigrants;

    @Override
    protected void setup() {
        Object[] args = getArguments();

        if (args != null && args.length >= 2) {
            allMigrants = (AID[]) args[0];
            targetContainerName = (String) args[1];
        } else {
            targetContainerName = "RemoteContainer";
        }

        System.out.println(getLocalName() + " старт в " + here().getName());

        addBehaviour(new WakerBehaviour(this, 5000) {
            @Override
            protected void onWake() {
                try {
                    ContainerID dest = new ContainerID(targetContainerName, null);
                    doMove(dest);
                } catch (Exception e) {
                    System.err.println(getLocalName() + " ошибка: " + e.getMessage());
                }
            }
        });
    }

    @Override
    protected void beforeMove() {
        System.out.println(getLocalName() + " покидает " + here().getName());
    }

    @Override
    protected void afterMove() {
        System.out.println(getLocalName() + " прибыл в " + here().getName());
    }
}