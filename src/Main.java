// Introduction to Graphics
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;

public class DrawingFrame extends JFrame {
    DrawingPanel panel;

    public DrawingFrame() {
        panel = (new DrawingPanel());
        add(panel);
    }
}


void main() {

    DrawingFrame frame = new DrawingFrame();

    frame.setTitle("Demo");
    frame.setSize(700,700);
    frame.setLocationRelativeTo(null);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setVisible(true);

}

class DrawingPanel extends JPanel {

    Point mousePt;

    int[] trafficLightFlag = {0,2};
    int trafficUpdate = 0;

    ArrayList<car> liveCars = new ArrayList<>();

    public DrawingPanel() {

        // I want to create timers that update the two traffic lights
        Timer testTimer = new Timer();
        TimerTask traffic = new trafficLightUpdate();

        testTimer.schedule(traffic, 0, 10);

        addMouseListener(new mouseDetect() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int pressed = e.getButton();

                liveCars.add(new car(pressed));

                // 1 and 3 -> two states of entity "car", one for up, one for down
            }

            @Override
            public void mousePressed(MouseEvent e) {
                mousePt = e.getPoint();
            }
        });

        addMouseWheelListener(new wheelDetect() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {}
        });

        addMouseMotionListener(new moveDetect() {
            @Override
            public void mouseDragged(MouseEvent e) {}
        });

    }

    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D graphics = (Graphics2D) g;

        graphics.setStroke(new BasicStroke(30));
        graphics.setColor(Color.LIGHT_GRAY);

        graphics.drawLine(0,350,800,350);
        graphics.drawLine(350,0,350,700);

        graphics.setStroke(new BasicStroke(1));
        graphics.setColor(Color.BLACK);

        drawTrafficLight(graphics,315 ,220, trafficLightFlag, 10, 0);
        drawTrafficLight(graphics,375 ,220, trafficLightFlag, 10, 0);
        drawTrafficLight(graphics,315 ,450, trafficLightFlag, 10, 0);
        drawTrafficLight(graphics,375 ,450, trafficLightFlag, 10, 0);

        drawTrafficLight(graphics,240 ,295, trafficLightFlag, 10, 1);
        drawTrafficLight(graphics,240 ,375, trafficLightFlag, 10, 1);
        drawTrafficLight(graphics,450 ,295, trafficLightFlag, 10, 1);
        drawTrafficLight(graphics,450 ,375, trafficLightFlag, 10, 1);

        // Pick Random Car Colours? Cute but not important
        graphics.setColor(Color.RED);

        for (car liveCar: liveCars){
            graphics.fillRect(liveCar.coords[0],liveCar.coords[1],40 - liveCar.id*10,liveCar.id*10);
        }
    }

    void drawTrafficLight(Graphics2D g, int x, int y, int[] trafficLightFlag, int scale, int id){

        g.setColor(Color.BLACK);
        g.fillRect(x,y, scale,scale*3);

        g.setColor(Color.GRAY);
        if (trafficLightFlag[id] < 2){
            g.setColor(Color.RED);
        }

        g.fillOval(x + (scale/10), y + (scale/10), (int)(scale*0.8), (int)(scale*0.8));


        g.setColor(Color.GRAY);
        if (trafficLightFlag[id]%2 == 1){
            g.setColor(Color.YELLOW);
        }

        g.fillOval(x + (scale/10), y + scale, (int)(scale*0.8), (int)(scale*0.8));

        g.setColor(Color.GRAY);
        if (trafficLightFlag[id] == 2){
            g.setColor(Color.GREEN);
        }

        g.fillOval(x + (scale/10), y + 19*(scale/10), (int)(scale*0.8), (int)(scale*0.8));

    }

    public static class car{

        int id;

        boolean move;

        int[] coords = new int[2];

        car(int id){
            this.id = id;

            if (id == 1){
                coords[0] = 10;
                coords[1] = 350;
            } else if (id == 3) {
                coords[0] = 350;
                coords[1] = 10;
            }
        }

    }

    public class trafficLightUpdate extends TimerTask {

        trafficLightUpdate(){

        }

        public void run() {

            car liveCar;

            for (int pos = 0; pos < liveCars.toArray().length; pos++) {


                liveCar = liveCars.get(pos);
                liveCar.move = true;

                if (liveCar.id == 1){
                    if (trafficLightFlag[1] < 2){
                        if(liveCar.coords[0] >= 270 && liveCar.coords[0] <= 300){
                            liveCar.move = false;
                            break;
                        }

                        for (car collisionCheck : liveCars) {
                            if (collisionCheck.coords[0] - (liveCar.coords[0] + 30) < 10 && collisionCheck.coords[0] - (liveCar.coords[0] + 30) > 0){
                                liveCar.move = false;
                                break;
                            }

                        }
                    }
                    if (liveCar.move) {
                        liveCar.coords[0] += 1;
                    }
                    // logic for a car going left to right
                }
                else if (liveCar.id == 3){

                    if (trafficLightFlag[0] < 2){
                        if(liveCar.coords[1] >= 270 && liveCar.coords[1] <= 300){
                            liveCar.move = false;
                            break;
                        }

                        for (car collisionCheck : liveCars) {
                            if (collisionCheck.coords[1] - (liveCar.coords[1] + 30) < 10 && collisionCheck.coords[1] - (liveCar.coords[1] + 30) > 0){
                                liveCar.move = false;
                                break;
                            }
                        }
                    }
                    if (liveCar.move) {
                        liveCar.coords[1] += 1;
                    }
                    // logic for a car going top to bottom
                }

                if (liveCar.coords[0] > 800 || liveCar.coords[1] > 800){
                    liveCars.remove(pos);
                    pos -= 1;

                    System.out.println(liveCars.toArray().length);
                }
            }

            trafficUpdate += 1;

            if (trafficUpdate == 499) {
                for (int i = 0; i < 2; i++) {
                    trafficLightFlag[i] += 1;
                    trafficLightFlag[i] %= 4;
                }
                trafficUpdate = 0;
            }

            repaint();
        }
    }
}

public class mouseDetect implements MouseListener{

    @Override
    public void mouseClicked(MouseEvent e) { }

    @Override
    public void mouseEntered(MouseEvent e) { }

    @Override
    public void mouseExited(MouseEvent e) { }

    @Override
    public void mousePressed(MouseEvent e) { }

    @Override
    public void mouseReleased(MouseEvent e) { }

}

public class wheelDetect implements MouseWheelListener{

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) { }
}

public class moveDetect implements MouseMotionListener{

    @Override
    public void mouseDragged(MouseEvent mouseEvent) { }

    @Override
    public void mouseMoved(MouseEvent mouseEvent) { }
}

