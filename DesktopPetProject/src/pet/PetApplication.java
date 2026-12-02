package pet;

import javax.swing.SwingUtilities;

public class PetApplication {
    public static PetController createPet() {
        if (!SwingUtilities.isEventDispatchThread()) { //현재 코드를 실행하고 있는 스레드가 EDT인지 확인
            throw new IllegalStateException("Create the pet on the Swing EDT.");
        } 
        
        PetModel model = new PetModel();
        PetView view = new PetView();
        PetController controller = new PetController(model, view);
        view.setVisible(true);
        return controller;
    }

    public static void main(String[] args) {
        //실행
        SwingUtilities.invokeLater(() -> createPet());
    }
}
