package image;

import java.awt.*;
import java.util.ArrayList;

/**
 * ImageProcessor class
 * This class handles various image processing tasks, including padding the image to a power-of-2 size,
 * splitting it into sub-images, and converting it to grayscale. These operations facilitate
 * ASCII art generation by ensuring uniform image structure and brightness calculations.
 */
public class ImageProcessor {
    // Constants for color and calculations
    private static final int WHITE_COLOR=255;
    private static final double RED_COLOR_RANGE=0.2126;
    private static final double GREEN_COLOR_RANGE=0.7152;
    private static final double BLUE_COLOR_RANGE=0.0722;
    private static final double MA_COLOR_RANGE=255.0;

    private static final int BASE=2;

    private final Image image; // Original image
    private int numColumnsNewImg; // Width of the padded image
    private int numRowsNewImg; // Height of the padded image

    /**
     * Constructs an ImageProcessor for a given image.
     *
     * @param image The image to be processed.
     */
    public ImageProcessor(Image image) {
        this.image = image;
    }

    /**
     * Creates a padded image with dimensions rounded up to the nearest power of 2.
     * If the image is already power-of-2 in dimensions, it is returned unchanged.
     *
     * @return A new padded Image.
     */
    public Image createPaddedImage() {
        int originalColumns = image.getWidth();
        int originalRows = image.getHeight();
        this.numColumnsNewImg = power2(originalColumns);
        this.numRowsNewImg = power2(originalRows);
        if (numRowsNewImg == originalRows && numColumnsNewImg == originalRows) {
            return image;
        }
        int xOffset = (numColumnsNewImg - originalColumns) / 2;
        int yOffset = ((numRowsNewImg - originalRows) / 2)+1;
        Color white = new Color(WHITE_COLOR , WHITE_COLOR , WHITE_COLOR );
        Color[][] newPaddedColorArr = new Color[numRowsNewImg][numColumnsNewImg];
        for (int row = 0; row < numRowsNewImg; row++) {
            for (int column = 0; column < numColumnsNewImg; column++) {
                if (row >= yOffset && row < yOffset + originalRows &&
                        column >= xOffset && column < xOffset + originalColumns) {
                    // Now this is guaranteed to be within bounds
                    newPaddedColorArr[row][column] = image.getPixel( row - yOffset,column - xOffset);
                } else {
                    newPaddedColorArr[row][column] = white;
                }
            }
        }

        Image newPadded = new Image(newPaddedColorArr,numColumnsNewImg,numRowsNewImg);
        return newPadded;
    }

    /**
     * Finds the nearest power of 2 greater than or equal to the given value.
     *
     * @param value The value to round up.
     * @return The nearest power of 2.
     */
    private int power2(int value) {
        int base = BASE;

        while (base < value) {
            base *= BASE;

        }
        return base;
    }
    /**
     * Splits an image into smaller sub-images based on the specified number of blocks.
     *
     * @param splitImage The image to split.
     * @param numOfBlocks The number of blocks to divide the image into.
     * @return A list of sub-images.
     */
    public ArrayList<Image> splitToSubImages(Image splitImage,int numOfBlocks){
        int paddedColumn=splitImage.getWidth();
        int paddedRows=splitImage.getHeight();
        int blockColumn= paddedColumn/numOfBlocks;
        int blockRows=paddedRows/numOfBlocks;
        ArrayList<Image> subImages = new ArrayList<>();


        for (int row = 0; row < numOfBlocks; row++){
            for (int col=0;col<numOfBlocks;col++){
                Color[][] subBlock = new Color[blockRows][blockColumn];
                for (int i = 0; i < blockRows; i++) {
                    for (int j = 0; j < blockColumn; j++) {
                        int x = row * blockRows + i;
                        int y = col * blockColumn + j;
                        subBlock[i][j] = splitImage.getPixel(x, y);
                    }
                }
                subImages.add(new Image(subBlock,blockColumn,blockRows));
            }

        }
        return subImages;
    }
    /**
     * Converts the image to grayscale and calculates the average brightness.
     * The brightness value is normalized between 0 and 1.
     *
     * @return The normalized average grayscale brightness of the image.
     */
    public double changeColorToGrey(){
        int height = image.getHeight();
        int width = image.getWidth();
        double allGray = 0.0;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                Color pixel = image.getPixel(row,col);
                double gray = pixel.getRed() * RED_COLOR_RANGE + pixel.getGreen() * GREEN_COLOR_RANGE
                        + pixel.getBlue() * BLUE_COLOR_RANGE;
                allGray += gray;
            }
        }
        double avgGray = allGray / (height * width);
        return avgGray / MA_COLOR_RANGE;
    }

}
