/**
 * A rectangle with a width and a height.
 *
 * <p>A rectangle can report its area, be scaled by a factor, and be compared with
 * another rectangle by area.
 */
public class Rectangle {

  private double width;
  private double height;

  /**
   * Creates a rectangle with the given dimensions.
   *
   * @param width the rectangle's width
   * @param height the rectangle's height
   */
  public Rectangle(double width, double height) {
    this.width = width;
    this.height = height;
  }

  /**
   * Returns the area of this rectangle.
   *
   * @return the product of this rectangle's width and height
   */
  public double area() {
    return width * height;
  }

  /**
   * Scales this rectangle, multiplying both its width and its height by the given
   * factor.
   *
   * @param factor the value to multiply both dimensions by
   */
  public void scale(double factor) {
    width = width * factor;
    height = height * factor;
  }

  /**
   * Returns whether this rectangle has a larger area than another rectangle.
   *
   * @param other the rectangle to compare this one with
   * @return true if and only if this rectangle's area is greater than other's area
   */
  public boolean isLargerThan(Rectangle other) {
    return area() > other.area();
  }
}
