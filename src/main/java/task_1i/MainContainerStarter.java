package task_1i;

import jade.core.AID;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

import java.util.Scanner;

public class MainContainerStarter {
    public static void main(String[] args) throws Exception {
        Runtime rt = Runtime.instance();
        Profile mainP = new ProfileImpl();
        mainP.setParameter(Profile.GUI, "true");
        mainP.setParameter(Profile.MAIN_PORT, "1099");

        AgentContainer mainC = rt.createMainContainer(mainP);

        new Scanner(System.in).nextLine(); // Нужно нажать ENTER в консоли для создания агентов
        System.out.println("Создание агентов migratingAgent");
        try {
            AID[] migrants = new AID[3];
            for (int i = 0; i < 3; i++) {
                migrants[i] = new AID("migratingAgent" + (i + 1), AID.ISLOCALNAME);
            }

            for (int i = 0; i < 3; i++) {
                AgentController a = mainC.createNewAgent(
                        "migratingAgent" + (i + 1),
                        "task_1i.MigratingAgent",
                        new Object[]{migrants, "RemoteContainer"}
                );
                a.start();
                System.out.println("Агент migratingAgent" + (i + 1) + " запущен.");
            }


        } catch (Exception e) {
            System.err.println("Ошибка при создании агентов: " + e.getMessage());
            e.printStackTrace();
        }


    }
}