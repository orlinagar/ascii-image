package ascii_art;

import ascii_output.AsciiOutput;
import image.Image;
import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;
import ascii_output.ConsoleAsciiOutput;
import ascii_output.HtmlAsciiOutput;

import java.io.IOException;
import java.util.ArrayList;
import java.util.TreeSet;

/**
 * The Shell class represents the main interface for interacting with the ASCII art application.
 * It loads an image, processes it into grayscale ASCII characters, and allows the user to interact
 * with the rendering parameters via a shell-style command-line interface.
 * Supported commands include:
 * - Viewing and editing the character set used for rendering
 * - Adjusting the resolution (number of characters per row)
 * - Choosing between console or HTML output
 * - Selecting rounding methods for brightness matching
 * - Rendering the image as ASCII art
 * It integrates components for image processing, ASCII output, and character brightness matching,
 * and supports error handling for invalid commands, formats, and resolution settings.
 */
public class Shell {
    //Run function Constants
    private static final String START_CONSOLE = ">>> ";
    private static final String EXIT = "exit";
    private static final String CHARS = "chars";
    private static final String ADD = "add";
    private static final String REMOVE = "remove";
    private static final String RES = "res";
    private static final String OUTPUT = "output";
    private static final String ROUND = "round";
    private static final String ASCIIART = "asciiArt";


    //handleOutput(args) Constants
    private static final String HTML = "html";
    private static final String CONSOLE = "console";
    private static final String HTML_OUTPUT = "out.html";
    private static final String FONT_NAME = "Courier New";

    // handleAdd(args) Constants
    private static final String ALL = "all";
    private static final String SPACE = "space";
    private static final char SPACE_CHAR = ' ';
    private static final int MIN_ASCII_CHAR = 32;
    private static final int MAX_ASCII_CHAR = 126;

    //Rounding Constants
    private static final String UP = "up";
    private static final String DOWN = "down";
    private static final String ABS = "abs";

    //Resolution Constants
    private static final char[] DEFAULT_CHARSET_VALUES =
            { 'm','o'};
    private static final int DEFAULT_RES = 2;

    //ERROR MESSAGE
    private static final String ERROR_IMAGE = "Error loading image";
    private static final String COMMAND_ERROR = "Did not execute due to incorrect command.";
    private static final String FORMAT_ERROR = "Did not remove due to incorrect format.";
    private static final String ROUNDING_FORMAT_ERROR =
            "Did not change rounding method due to incorrect format.";
    private static final String CHARSET_FORMAT = "Did not execute. Charset is too small.";
    private static final String RESOLUTION_BOUNDERS_ERROR = "Did not " +
            "change resolution due to exceeding boundaries.";
    private static final String RESOLUTION_FORMAT_ERROR =
            "Did not change resolution due to incorrect format.";
    private static final String UNEXPECTED_ERROR = "Unexpected error: ";
    private static final String IMAGE_PATH_ERROR="No image path provided.";
    private static final String FORMAT_OUTPUT_ERROR="Did not change output due to incorrect format.";

    //private fields of Shell
    private String currentOutput = "console";
    private Image image;
    private Image paddedImage;
    private final SubImgCharMatcher matcher;
    private int minRowChars;
    private int maxRowChars;
    private String roundingMethod = "abs";
    private AsciiOutput outputFile;
    private int resolution = DEFAULT_RES;

    //ArrayList<Double> brightnessArr = new ArrayList<>();

    /**
     * Constructs a new Shell instance.
     * Initializes the character matcher with default digits (0–9),
     * and sets the default output to console.
     */
    public Shell() {
        matcher = new SubImgCharMatcher(DEFAULT_CHARSET_VALUES);
        outputFile = new ConsoleAsciiOutput();
    }

    /**
     * Runs the main ASCII art Shell loop.
     * Loads and pads the image, processes brightness data,
     * and repeatedly waits for user input to execute commands.
     *
     * @param fileName The path to the image file to be loaded.
     * @throws IOException If an error occurs when asking for user input.
     */
    public void run(String fileName) throws IOException {
        //Try to load the picture and if we got an error in the loadImage function we will catch it here.
        try {
            loadImage(fileName);
        } catch (ImageLoadException e) {
            System.err.println(e.getMessage());
            return;
        }

        // Step 1: Pad the image so that its width and height are powers of 2
        // This ensures proper subdivision into uniform blocks.
        ImageProcessor processor = new ImageProcessor(image);
        Image paddedImg = processor.createPaddedImage();
        paddedImage = paddedImg;

        // Step 2: Set min and max number of characters per row based on image ratio
        int imgWidth = paddedImg.getWidth();
        int imgHeight = paddedImg.getHeight();
        minRowChars = Math.max(1 , imgWidth / imgHeight);
        maxRowChars = imgWidth;

        // Step 3: Precompute brightness values for all blocks (used for initial state)
        ArrayList<Image> blocks = processor.splitToSubImages(paddedImg , resolution);
        ArrayList<Double> brightnessArr = new ArrayList<>();
        for (Image block : blocks) {
            ImageProcessor blockProcessor = new ImageProcessor(block);
            double brightness = blockProcessor.changeColorToGrey(); // grayscale calculation
            brightnessArr.add(brightness);
        }
        // Step 4: Launch the user input command loop
        executeShellLoop();
    }

    /*
        This function load the image from the file path that the user chose to.
     */
    private void loadImage(String filepath) throws ImageLoadException {
        try {
            this.image = new Image(filepath);
        } catch (Exception e) {
            throw new ImageLoadException(ERROR_IMAGE + filepath);
        }
    }

    /*
     * Executes the interactive shell loop where the user types commands.
     * Handles command parsing, argument extraction, and error feedback.
     */
    private void executeShellLoop() {
        while (true) {
            System.out.print(START_CONSOLE);
            String user = KeyboardInput.readLine();
            if (user.equals(EXIT))
                break;
            if (user.isEmpty())
                continue;
            // Parse command and argument
            String[] parts = user.split(" " , 2);
            String command = parts[0];
            String args = parts.length > 1 ? parts[1] : "";
            args = args.split(" ")[0]; // Only use the first word of arguments
            try {
                switch (command) {
                    case CHARS -> printCharset();
                    case ADD -> handleAdd(args);
                    case REMOVE -> handleRemove(args);
                    case RES -> handleRes(args);
                    case OUTPUT -> handleOutput(args);
                    case ROUND -> handleRound(args);
                    case ASCIIART -> handleAsciiArt();
                    default -> throw new CommandException(COMMAND_ERROR);
                }
            } catch (CommandException | InvalidFormatException | ResolutionException e) {
                System.out.println(e.getMessage());

            } catch (Exception e) {
                System.out.println(UNEXPECTED_ERROR + e.getMessage());
            }
        }
    }

    /*
     * Prints the current character set used for rendering ASCII art.
     * If the set is empty, nothing is printed.
     */
    private void printCharset() {
        TreeSet<Character> chars = matcher.getAllChars();
        if (chars.isEmpty())
            return;
        for (char c : chars) {
            System.out.print(c + " ");
        }
        System.out.println();
    }

    /*
     * Adds characters to the rendering charset.
     * Accepts:
     * - A single character (e.g. 'a')
     * - A character range (e.g. 'a-z')
     * - The keyword "all" to add all printable ASCII chars
     * - The keyword "space" to add a space character
     */
    private void handleAdd(String args) throws InvalidFormatException {
        if (args.length() == 1) {
            matcher.addChar(args.charAt(0));
        } else if (args.equals(ALL)) {
            for (char c = MIN_ASCII_CHAR; c <= MAX_ASCII_CHAR; c++) {
                matcher.addChar(c);
            }
        } else if (args.equals(SPACE)) {
            matcher.addChar(SPACE_CHAR);
        } else if (args.indexOf('-') == 1 && args.length() >= 3) {
            char start = (char) Math.min(args.charAt(0) , args.charAt(2));
            char end = (char) Math.max(args.charAt(0) , args.charAt(2));
            while (start <= end) {
                matcher.addChar(start);
                start++;
            }
        } else {
            throw new InvalidFormatException(FORMAT_ERROR);
        }
    }

    /*
     * Removes characters from the rendering charset.
     * Accepts the same syntax as handleAdd().
     */
    private void handleRemove(String args) throws InvalidFormatException {
        if (args.length() == 1) {
            matcher.removeChar(args.charAt(0));
        } else if (args.equals(ALL)) {
            for (char c = MIN_ASCII_CHAR; c <= MAX_ASCII_CHAR; c++) {
                matcher.removeChar(c);
            }
        } else if (args.equals(SPACE)) {
            matcher.removeChar(SPACE_CHAR);
        } else if (args.indexOf('-') == 1 && args.length() >= 3) {
            char start = (char) Math.min(args.charAt(0) , args.charAt(2));
            char end = (char) Math.max(args.charAt(0) , args.charAt(2));
            while (start <= end) {
                matcher.removeChar(start);
                start++;
            }
        } else {
            throw new InvalidFormatException(FORMAT_ERROR);
        }
    }

    /*
     * Adjusts the resolution (number of character blocks) used in ASCII rendering.
     * Can increase ('up') or decrease ('down') the resolution within limits.
     */
    private void handleRes(String args) throws ResolutionException {
        args = args.trim();
        // Change resolution up or down within allowed boundaries
        if (args.isEmpty()) {
            System.out.println("Resolution set to " + resolution + ".");}
        else if (args.equals(UP)) {
            if (resolution * 2 <= maxRowChars) {
                resolution *= 2;
                System.out.println("Resolution set to " + resolution + ".");
            } else {
                throw new ResolutionException(RESOLUTION_BOUNDERS_ERROR);
            }
        } else if (args.equals(DOWN)) {
            if (resolution / 2 >= minRowChars) {
                resolution /= 2;
                System.out.println("Resolution set to " + resolution + ".");
            } else {
                throw new ResolutionException(RESOLUTION_BOUNDERS_ERROR);
            }
        } else {
            throw new ResolutionException(RESOLUTION_FORMAT_ERROR);
        }
        // Recalculate brightness values after resolution change
        ImageProcessor processor = new ImageProcessor(paddedImage);
        ArrayList<Image> blocks = processor.splitToSubImages(paddedImage , resolution);

        ArrayList<Double> brightnessArr = new ArrayList<>();
        for (Image block : blocks) {
            ImageProcessor newBlock = new ImageProcessor(block);
            double brightness = newBlock.changeColorToGrey();
            brightnessArr.add(brightness);
        }
    }

    /*
        This function handle the output file that the user chose to. If the output file is not Console or
        Html then the function throws a format exception.
     */
    private void handleOutput(String args) throws InvalidFormatException {
        if (args.equals(HTML)) {
            currentOutput = args;
            outputFile = new HtmlAsciiOutput(HTML_OUTPUT , FONT_NAME);
        } else if (args.equals(CONSOLE)) {
            currentOutput = args;
            outputFile = new ConsoleAsciiOutput();
        } else {
            throw new InvalidFormatException(FORMAT_OUTPUT_ERROR);
        }
    }

    /*
    This function is handling the rounding method that the user chose. based on his choice we will set the
    roundingMethod.
     */
    private void handleRound(String command) throws InvalidFormatException {
        command = command.trim().toLowerCase();
        String[] tokens = command.split("\\s+");

        // Validate and apply rounding method
        switch (tokens[0]) {
            case UP -> roundingMethod = UP;
            case DOWN -> roundingMethod = DOWN;
            case ABS -> roundingMethod = ABS;
            default -> throw new InvalidFormatException(ROUNDING_FORMAT_ERROR);
        }
    }

    /*
        creating the asciiArt algorithm object and run it based in the user parameters.
     */
    private void handleAsciiArt() throws InvalidFormatException {
        // Require at least two characters in charset for proper rendering
        if (matcher.getAllChars().size() < 2) {
            throw new InvalidFormatException(CHARSET_FORMAT);
        }
        // Run ASCII art algorithm and output result
        AsciiArtAlgorithm asciiArtAlgorithm =
                new AsciiArtAlgorithm(image , matcher , resolution , roundingMethod);
        char[][] asciiArtRun = asciiArtAlgorithm.run();
        outputFile.out(asciiArtRun);
    }

    /**
     * This is the main function in here we are creating the Shell object which is responsible for the whole
     * program.
     * @param args the user argument from the terminal.
     */
    public static void main(String[] args) {
        //If there is no argument inside args then we can execute the program.
        if (args.length == 0) {
            System.out.println(IMAGE_PATH_ERROR);
            return;
        }
        //Creating a Shell object.
        Shell shell = new Shell();
        try {
            shell.run(args[0]);
        } catch (IOException e) {
            return;
        }
    }
}
