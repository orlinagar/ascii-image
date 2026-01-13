package ascii_art;

import image.Image;
import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;

import java.util.ArrayList;
import java.util.TreeMap;

/**
 * AsciiArtAlgorithm class
 * <p>
 * This class is responsible for generating a 2D character array representation
 * (ASCII art) of a given image, based on brightness calculations of image blocks.
 * The image is first padded to power-of-2 dimensions, split into blocks, each block's
 * brightness is calculated, and then mapped to the closest matching character from the charset.
 * <p>
 * Supported rounding methods:
 * - "up"   : rounds brightness upward to the next closest character
 * - "down" : rounds brightness downward to the previous closest character
 * - any other string (default): uses the closest character to the brightness
 */
public class AsciiArtAlgorithm {
    //Constant String for the rounding method.
    private static final String UP = "up";
    private static final String DOWN = "down";

    private final Image image;
    private final SubImgCharMatcher matcher;
    private final int numOfBlocks;
    private final String roundingMethod;
    private final TreeMap<Integer, Double> blockBrightnessCach;


    /**
     * Class constructor
     *
     * @param image  Image to process
     * @param matcher  Character matcher based on brightness
     * @param numOfBlocks  Number of blocks for subdivision
     * @param roundingMethod  Method for brightness rounding
     */
    public AsciiArtAlgorithm(Image image , SubImgCharMatcher matcher , int numOfBlocks ,
                             String roundingMethod) {
        this.image = image;
        this.matcher = matcher;
        this.numOfBlocks = numOfBlocks;
        this.roundingMethod = roundingMethod;
        blockBrightnessCach = new TreeMap<>();
    }

    /**
     * Executes the ASCII art creation process
     *
     * @return A 2D array of characters representing the image
     */

    public char[][] run() {
        ImageProcessor imageProcessor = new ImageProcessor(image);
        Image paddedImage = imageProcessor.createPaddedImage();

        ArrayList<Image> blocks = imageProcessor.splitToSubImages(paddedImage , numOfBlocks);

        char[][] result = new char[numOfBlocks][numOfBlocks];
        int index = 0;

        // Iterate over the blocks to calculate brightness and assign character
        for (int i = 0; i < numOfBlocks; i++) {
            for (int j = 0; j < numOfBlocks; j++) {
                double brightness;

                // Use cache to speed up processing. If the index is already in the tree map then we wont
                //calculate the brightness again.
                if (blockBrightnessCach.containsKey(index)) {
                    brightness = blockBrightnessCach.get(index);
                } else {
                    Image block = blocks.get(index);
                    ImageProcessor blockProcessor = new ImageProcessor(block);
                    brightness = blockProcessor.changeColorToGrey();
                    blockBrightnessCach.put(index , brightness);
                }

                result[i][j] = chooseChar(brightness);
                index++;
            }
        }
        return result;

    }

    /*
        Selects an appropriate character based on block brightness and the rounding Method
    */
    private char chooseChar(double brightness) {
        return switch (roundingMethod) {
            case UP -> matcher.getCharUp(brightness);
            case DOWN -> matcher.getCharDown(brightness);
            default -> matcher.getCharByImageBrightness(brightness);
        };
    }
}

