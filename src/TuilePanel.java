import javax.swing.*;
import java.awt.*;
import javax.swing.Timer;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;


public class TuilePanel extends JPanel {
    private final Tuile tuile;
    private Image imageFond;
    private Image imageArtefact;
    private boolean joueurPresent = false;
    private Image imageHeliport;

    public TuilePanel(Tuile tuile) {
        this.tuile = tuile;
        setPreferredSize(new Dimension(64, 64));
        chargerImages();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (joueurPresent) {
                    setBorder(BorderFactory.createLineBorder(Color.RED, 3));
                } else {
                    setBorder(null);
                }
            }
        });

    }

    private void chargerImages() {
        String cheminImage = "/images/" + tuile.getNom().replace(" ", "_").toLowerCase() + ".png";
        try {
            imageFond = new ImageIcon(getClass().getResource(cheminImage)).getImage();
        } catch (Exception e) {
            System.err.println("Image non trouvée pour " + tuile.getNom());
        }

        if (tuile.estHeliport()) {
            try {
                Image imgHeliport = new ImageIcon(getClass().getResource("/images/héliport.png")).getImage();
                imageHeliport = imgHeliport.getScaledInstance(27, 27, Image.SCALE_SMOOTH);
            } catch (Exception e) {
                System.err.println("Image heliport non trouvée !");
            }
        }

        if (tuile.contientArtefact()) {
            String cheminArtefact = null;
            switch (tuile.getTypeArtefact()) {
                case FEU: cheminArtefact = "/images/feu.png"; break;
                case TERRE: cheminArtefact = "/images/terre.png"; break;
                case AIR: cheminArtefact = "/images/air.png"; break;
                case EAU: cheminArtefact = "/images/eau.png"; break;
            }
            if (cheminArtefact != null) {
                Image img = new ImageIcon(getClass().getResource(cheminArtefact)).getImage();
                imageArtefact = img.getScaledInstance(27, 27, Image.SCALE_SMOOTH);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (imageFond != null) {
            g.drawImage(imageFond, 0, 0, getWidth(), getHeight(), this);
        }

        if (tuile.estSubmergee()) {
            g.setColor(new Color(0, 0, 255, 100));
            g.fillRect(0, 0, getWidth(), getHeight());
        } else if (tuile.estInondee()) {
            g.setColor(new Color(0, 255, 255, 100));
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        if (imageArtefact != null) {
            g.drawImage(imageArtefact, getWidth() - 28, getHeight() - 28, this);
        }

        if (imageHeliport != null) {
            g.drawImage(imageHeliport, getWidth() -28, getHeight() - 28, this);
        }

        if (imageArtefact != null) {
            g.drawImage(imageArtefact, getWidth() - 28, getHeight() - 28, this);
        }
    }

    public void setJoueurPresent(boolean present) {
        this.joueurPresent = present;
    }

}
