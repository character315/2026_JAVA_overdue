package Music;

import javazoom.jl.player.Player;
import java.io.FileInputStream;

public class Music {

    private Player player;

    public void playmusic(String music) {

        new Thread(() -> {
            try {
                FileInputStream file =
                    new FileInputStream(music);

                player = new Player(file);
                player.play();

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    public void stopMusic() {
        if (player != null) {
            player.close();
        }
    }
}
