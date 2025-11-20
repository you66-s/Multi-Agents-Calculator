import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class SecondAgent extends Agent {
    @Override
    protected void setup(){
        super.setup();
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage message = receive();
                if (message == null){
                    System.out.println("message non reçu");
                    block(5000);
                }else{
                    System.out.println("message from agent: "+ message.getSender().getName());
                    System.out.println("message: " + message.getContent().toLowerCase());
                    ACLMessage reply = message.createReply();
                    reply.setContent("Message bien reçu. Merci");
                    send(reply);
                }
            }
        });
    }
}
