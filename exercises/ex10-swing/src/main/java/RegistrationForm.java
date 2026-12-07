import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Exercise (Chapter 4: GUIs with Swing) — matching a layout.
 *
 * Press ▶ on {@code main} to open the window. Right now every component is
 * crammed into a single row. Rearrange the components in {@link #buildForm()} —
 * using nested panels and layout managers (see 4.2) — so the window matches the
 * target screenshot in the notes: the two labelled text fields stacked
 * vertically, with the "Submit" and "Cancel" buttons centred in a row beneath
 * them.
 *
 * There is no automated test for this exercise: you check it by running it and
 * comparing with the picture. See "4.5 Testing UI code" for why UI layout is
 * usually verified by eye rather than by a test.
 *
 * Relevant reading: 4.1 Creating and showing a window, 4.2 Java Swing visual
 * components.
 */
public class RegistrationForm {

  /**
   * Builds the form panel. Change the layout here — the components you need are
   * all present, but they are arranged in a single row rather than stacked.
   *
   * @return the form's root panel
   */
  /** The width every field label is given, so the text fields line up with each other. */
  private static final int LABEL_WIDTH = 75;

  /** The width of each text field, in columns. */
  private static final int FIELD_COLUMNS = 12;

  public static JPanel buildForm() {
    // The two labelled fields, stacked vertically: a BoxLayout on the Y axis puts
    // each row below the previous one instead of beside it.
    JPanel fields = new JPanel();
    fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
    fields.add(labelledField("First name:"));
    fields.add(labelledField("Last name:"));

    // The buttons, side by side and centred in their own row.
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttons.add(new JButton("Submit"));
    buttons.add(new JButton("Cancel"));

    // The root panel stacks the fields above the buttons.
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.add(fields);
    panel.add(buttons);
    return panel;
  }

  /**
   * Builds one row of the form: a label on the left and a text field beside it.
   *
   * <p>Every label is given the same width so that the text fields of all rows start
   * at the same place.
   *
   * @param text the label's text
   * @return a panel holding the label and its text field
   */
  private static JPanel labelledField(String text) {
    JLabel label = new JLabel(text);
    label.setPreferredSize(new Dimension(LABEL_WIDTH, label.getPreferredSize().height));

    JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
    row.add(label);
    row.add(new JTextField(FIELD_COLUMNS));
    return row;
  }

  /** Shows the form in a window so you can compare it with the target picture. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          JFrame frame = new JFrame("Registration");
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.setContentPane(buildForm());
          frame.pack();
          frame.setVisible(true);
        });
  }
}
