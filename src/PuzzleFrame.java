import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PuzzleFrame extends JFrame {
    int count = 0;
    private static final int GRID_SIZE = 4; // 4x4 puzzle
    private static final int PIECE_SIZE = 190; // Размер каждого куска после масштабирования
    private final List<JLabel> labels = new ArrayList<>();
    private JPanel gridPanel;

    public PuzzleFrame(String imagePath) {
        setTitle("Puzzle Game");
        setSize(800, 800); // Размер окна
        setLayout(new BorderLayout());

        gridPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);
                for (int i = 1; i < GRID_SIZE; i++) {
                    g.drawLine(i * PIECE_SIZE, 0, i * PIECE_SIZE, PIECE_SIZE * GRID_SIZE);
                    g.drawLine(0, i * PIECE_SIZE, PIECE_SIZE * GRID_SIZE, i * PIECE_SIZE);
                }
            }
        };
        gridPanel.setLayout(null);
        gridPanel.setPreferredSize(new Dimension(PIECE_SIZE * GRID_SIZE, PIECE_SIZE * GRID_SIZE));
        add(gridPanel, BorderLayout.CENTER);

        loadImages(imagePath);
        shuffleAndAddPieces();

        setLocationRelativeTo(null);
    }

    private void loadImages(String imagePath) {
        try {
            int startPieceIndex = 0;
            if ("Image2".equals(imagePath)) {
                startPieceIndex = 16;
            }

            for (int i = 0; i < GRID_SIZE * GRID_SIZE; i++) {
                String fileName = "/" + imagePath + "/piece" + (i + startPieceIndex) + ".jpg";
                InputStream inputStream = getClass().getResourceAsStream(fileName);
                if (inputStream != null) {
                    BufferedImage image = ImageIO.read(inputStream);
                    ImageIcon icon = new ImageIcon(image.getScaledInstance(PIECE_SIZE, PIECE_SIZE, Image.SCALE_SMOOTH));
                    JLabel label = new JLabel(icon);
                    label.setName("piece" + i);
                    label.setSize(PIECE_SIZE, PIECE_SIZE); // Фиксируем размер
                    label.putClientProperty("originalImage", image); // Сохраняем оригинальное изображение
                    labels.add(label);
                    inputStream.close();
                } else {
                    System.err.println("Ресурс не найден: " + fileName);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void shuffleAndAddPieces() {
        Collections.shuffle(labels);
        int panelWidth = PIECE_SIZE * GRID_SIZE;
        int panelHeight = PIECE_SIZE * GRID_SIZE;

        int xOffset = (getWidth() - panelWidth) / 2;
        int yOffset = (getHeight() - panelHeight) / 2;

        for (int i = 0; i < labels.size(); i++) {
            JLabel label = labels.get(i);
            int x = (i % GRID_SIZE) * PIECE_SIZE;
            int y = (i / GRID_SIZE) * PIECE_SIZE;
            label.setLocation(x + xOffset, y + yOffset);
            label.addMouseMotionListener(new PuzzleMouseMotionListener());
            label.addMouseListener(new PuzzleMouseListener());
            gridPanel.add(label);
        }
    }

    public boolean isSolved() {
        int panelWidth = PIECE_SIZE * GRID_SIZE;
        int panelHeight = PIECE_SIZE * GRID_SIZE;

        int xOffset = (getWidth() - panelWidth) / 2;
        int yOffset = (getHeight() - panelHeight) / 2;

        for (int i = 0; i < labels.size(); i++) {
            JLabel label = labels.get(i);
            int correctX = (i % GRID_SIZE) * PIECE_SIZE + xOffset;
            int correctY = (i / GRID_SIZE) * PIECE_SIZE + yOffset;
            if (label.getX() != correctX || label.getY() != correctY) {
                return false;
            }
        }
        return true;
    }

    private class PuzzleMouseListener extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            JLabel label = (JLabel) e.getSource();
            label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            label.getParent().setComponentZOrder(label, 0);
            label.getParent().repaint();
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            JLabel label = (JLabel) e.getSource();
            label.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            snapToGrid(label);
            count++;
            System.out.println(count);
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                JLabel label = (JLabel) e.getSource();
                rotatePiece(label);
            }
        }
    }

    private class PuzzleMouseMotionListener extends MouseMotionAdapter {
        @Override
        public void mouseDragged(MouseEvent e) {
            JLabel label = (JLabel) e.getSource();
            Point p = SwingUtilities.convertPoint(label, e.getPoint(), label.getParent());

            int newX = p.x - label.getWidth() / 2;
            int newY = p.y - label.getHeight() / 2;

            // Проверка, чтобы кусок не выходил за границы окна
            if (newX < 0) newX = 0;
            if (newY < 0) newY = 0;
            if (newX + label.getWidth() > gridPanel.getWidth()) newX = gridPanel.getWidth() - label.getWidth();
            if (newY + label.getHeight() > gridPanel.getHeight()) newY = gridPanel.getHeight() - label.getHeight();

            label.setLocation(newX, newY);
        }
    }

    private void snapToGrid(JLabel label) {
        int x = label.getX();
        int y = label.getY();
        int snappedX = Math.round(x / (float) PIECE_SIZE) * PIECE_SIZE;
        int snappedY = Math.round(y / (float) PIECE_SIZE) * PIECE_SIZE;

        // Проверка, чтобы кусок не выравнивался за границами сетки
        if (snappedX < 0) snappedX = 0;
        if (snappedY < 0) snappedY = 0;
        if (snappedX + label.getWidth() > gridPanel.getWidth()) snappedX = gridPanel.getWidth() - label.getWidth();
        if (snappedY + label.getHeight() > gridPanel.getHeight()) snappedY = gridPanel.getHeight() - label.getHeight();

        label.setLocation(snappedX, snappedY);
        if (isSolved()) {
            System.out.println("Пазл решён!");
            JOptionPane.showMessageDialog(this, "Поздравляю, вы собрали пазл!");
        }
        repaint();
    }

    private void rotatePiece(JLabel label) {
        BufferedImage originalImage = (BufferedImage) label.getClientProperty("originalImage");
        if (originalImage == null) {
            return;
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        BufferedImage rotatedImage = new BufferedImage(height, width, originalImage.getType());

        AffineTransform at = new AffineTransform();
        at.translate((height - width) / 2.0, (height - width) / 2.0);
        at.rotate(Math.PI /2, width / 2.0, height / 2.0);

        AffineTransformOp op = new AffineTransformOp(at, AffineTransformOp.TYPE_BILINEAR);
        op.filter(originalImage, rotatedImage);

        label.setIcon(new ImageIcon(rotatedImage.getScaledInstance(PIECE_SIZE, PIECE_SIZE, Image.SCALE_SMOOTH)));
        label.putClientProperty("originalImage", rotatedImage);
    }
}
