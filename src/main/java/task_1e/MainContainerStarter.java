package task_1e;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;

public class MainContainerStarter {
    public static void main(String[] args) {
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl();
        p.setParameter(Profile.GUI, "true");
        p.setParameter(Profile.MAIN_PORT, "1099");

        AgentContainer main = rt.createMainContainer(p);
        System.out.println("Главный контейнер запущен. Ожидание подключения вспомогательного...");
    }
}