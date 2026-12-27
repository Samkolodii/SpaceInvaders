import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class SpaceInvaders extends JPanel implements ActionListener, KeyListener{




    class Block {

        int x, y, width, height;
        Image image;
        boolean alive = true, used = false;
        Block(int x, int y, int width, int height, Image image){
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.image = image;
        }
    }


    int tileSize = 32, rows =16, columns = 16, boardWidth = tileSize  * columns, boardHeight = tileSize * rows;

    Image shipImage;
    Image alianImage;
    Image alienCyanImage;
    Image alienMagentaImage;
    Image alienYellowImage;

    ArrayList<Image> alienImageArray;


    int shipWidth = tileSize*2;
    int shipHeight = tileSize;
    int shipX = tileSize * columns/2 - tileSize;
    int shipY= boardHeight - tileSize * 2;
    int shipVelocityX = tileSize;
    Block ship;

    ArrayList<Block> alienArray;
    int alienWidth = tileSize * 2, alienHeight = tileSize, alienX = tileSize, alienY = tileSize;
    int alienRows =2, alienColumns = 3, alientCount =0;
    int alienVelocity = 1;

    ArrayList<Block> bulletArray;
    int bulletWidth = tileSize/8, bulletHeight = tileSize/2;
    int bulletVelocityY = -10;

    Timer gameLoop;
    int score =0;
    boolean gameOver = false;

    SpaceInvaders(){
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        shipImage = new ImageIcon(getClass().getResource("./ship.png")).getImage();


        alianImage = new ImageIcon(getClass().getResource("./alien.png")).getImage();
        alienCyanImage = new ImageIcon(getClass().getResource("./alien-cyan.png")).getImage();
        alienMagentaImage = new ImageIcon(getClass().getResource("./alien-magenta.png")).getImage();
        alienYellowImage = new ImageIcon(getClass().getResource("./alien-yellow.png")).getImage();

        alienImageArray = new ArrayList<Image>();
        alienImageArray.add(alianImage);
        alienImageArray.add(alienCyanImage);
        alienImageArray.add(alienMagentaImage);
        alienImageArray.add(alienYellowImage);

        ship = new Block(shipX, shipY, shipWidth, shipHeight, shipImage);
        alienArray = new ArrayList<Block>();
        bulletArray = new ArrayList<Block>();



        gameLoop = new Timer(1000/60, this);
        createAliens();
        gameLoop.start();


    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g){
        g.drawImage(ship.image, ship.x, ship.y, ship.width, ship.height, null);

        for(int i=0 ; i<alienArray.size();i++){
            Block alien = alienArray.get(i);
            if(alien.alive){
                g.drawImage(alien.image, alien.x, alien.y, alien.width, alien.height,null);
            }
        }


        g.setColor(Color.white);
        for(int i =0; i < bulletArray.size(); i++){
            Block bullet = bulletArray.get(i);
            if(!bullet.used){
                g.drawRect(bullet.x, bullet.y, bulletWidth, bulletHeight);
            }
        }

        g.setColor(Color.green);
        g.setFont(new Font("Arial", Font.PLAIN,32));
        if(gameOver){
            g.drawString("Game Over: " + String.valueOf(score), 10,35);
        }else{
            g.drawString("Score: " + String.valueOf(score),10,35);
        }
    }

    public void move(){
        for(int i =0; i < alienArray.size();i++){
            Block alien = alienArray.get(i);
            if(alien.alive){
                alien.x += alienVelocity;

                if(alien.x + alien.width >= boardWidth || alien.x <=0){
                    alienVelocity *= -1;
                    alien.x += alienVelocity* 2;

                    for(int j = 0; j<alienArray.size();j++){
                        alienArray.get(j).y += alienHeight;
                    }
                }

                if(alien.y >= ship.y){
                    gameOver = true;
                }
            }
        }

        for (int i =0; i < bulletArray.size();i++){
            Block bullet = bulletArray.get(i);
            bullet.y += bulletVelocityY;


            for (int j = 0; j < alienArray.size();j++){
                Block alien = alienArray.get(j);
                if(!bullet.used && alien.alive && detectCollision(bullet, alien)){
                    bullet.used = true;
                    alien.alive = false;
                    alientCount--;
                    score += 100;
                }
            }
        }

        while(bulletArray.size() > 0 && (bulletArray.get(0).used || bulletArray.get(0).y < 0)) {
            bulletArray.remove(0);
        }

        if(alientCount == 0){
            score += alienColumns * alienRows * 100;
            alienColumns = Math.min(alienColumns + 1, columns/2-2);
            alienRows = Math.min(alienRows + 1, rows - 6);
            alienArray.clear();
            bulletArray.clear();
            alienVelocity =1;
            createAliens();

        }
    }

    public void createAliens(){
        Random random = new Random();
        for(int i =0; i < alienRows;i++){
            for(int j=0; j < alienColumns;j++){
                int randomImageIndex = random.nextInt(alienImageArray.size());
                Block alien = new Block(alienX + j*alienWidth, alienY + i*alienHeight, alienWidth
                        , alienHeight,alienImageArray.get(randomImageIndex));
                alienArray.add(alien);
            }
        }
        alientCount = alienArray.size();
    }

    public boolean detectCollision(Block a, Block b){
        return a.x<b.x + b.width &&
               a.x + a.width > b.x &&
               a.y<b.y + b.height &&
               a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(gameOver){
            gameLoop.stop();
        }
        move();
        repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {
        if(gameOver){
            ship.x = shipX;
            alienArray.clear();
            bulletArray.clear();
            score = 0;
            alienVelocity = 1;
            alienColumns=3;
            alienRows = 2;
            gameOver = false;
            createAliens();
            gameLoop.start();
        } else if(e.getKeyCode() == KeyEvent.VK_LEFT && ship.x - shipVelocityX >= 0){
            ship.x -= shipVelocityX;
        }else if(e.getKeyCode() == KeyEvent.VK_RIGHT&& ship.x + ship.width+ 1 <= boardWidth){
            ship.x += shipVelocityX;
        } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            Block bullet = new Block(ship.x + shipWidth *15/32, ship.y, bulletWidth, bulletHeight, null);
            bulletArray.add(bullet);
        } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            System.exit(0);
        }
    }
}
