package task_1i;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;

public class RemoteContainerStarter {
    public static void main(String[] args) throws Exception {

        Runtime rt = Runtime.instance();
        Profile remoteP = new ProfileImpl();
        remoteP.setParameter(Profile.MAIN, "false");
        remoteP.setParameter(Profile.MAIN_HOST, "localhost");
        remoteP.setParameter(Profile.MAIN_PORT, "1099");
        remoteP.setParameter(Profile.CONTAINER_NAME, "RemoteContainer");

        AgentContainer remoteC = rt.createAgentContainer(remoteP);
        System.out.println("RemoteContainer успешно присоединился к платформе!");
    }
}