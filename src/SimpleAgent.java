import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;

import java.time.LocalDate;

public class SimpleAgent extends Agent {
    @Override
    protected void setup() {
        System.out.println("Hello! Agent " + getLocalName() + " is ready.");
        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {
                System.out.println("This is an action... from " + getName() +" with behaviour: " + getBehaviourName());
            }
        });
        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {
                ACLMessage message = new ACLMessage(ACLMessage.INFORM);
                message.addReceiver(new AID("MySecondAgent", AID.ISLOCALNAME));
                message.setContent("Hello Simple Agent");
                send(message);
            }
        });
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage message = receive();
                if (message == null){
                    System.out.println("Agent: "+getLocalName() + "Message non reçu");
                    block(5000);
                }else {
                    System.out.println("Message de l'agent "+ message.getSender().getLocalName() + "reçu.");
                    System.out.println("Message: "+ message.getContent());
                }
            }
        });
    }

    @Override
    protected void takeDown() {
        super.takeDown();
        System.out.println("This is the end... :(");
    }
}
