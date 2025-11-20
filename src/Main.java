import jade.core.Runtime;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

public class Main {
    public static void main(String[] args) {

        try {
            Runtime rt = Runtime.instance();
            Profile p = new ProfileImpl();
            p.setParameter(Profile.GUI, "true");
            AgentContainer container = rt.createMainContainer(p);
            AgentController user = container.createNewAgent(
                    "AgentUser",
                    "AgentUser",
                    null
            );
            AgentController calc = container.createNewAgent(
                    "AgentCalcule",
                    "AgentCalcule",
                    null
            );
            user.start();
            calc.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}