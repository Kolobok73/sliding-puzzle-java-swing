import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Выбор изображения
            String imagePath = selectImage();
            if (imagePath != null) {
                PuzzleFrame frame = new PuzzleFrame(imagePath);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setVisible(true);
            }
        });
    }

    private static String selectImage() {
        String[] options = {"Image1", "Image2"};
        int choice = JOptionPane.showOptionDialog(null, "Выберите изображение", "Выбор изображения", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            return "Image1";
        } else if (choice == 1) {
            return "Image2";
        }
        return null;
    }
}

